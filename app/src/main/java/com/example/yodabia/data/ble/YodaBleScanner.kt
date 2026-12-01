package com.example.yodabia.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface BleScanEvent {
    data object Scanning : BleScanEvent
    data object BluetoothDisabled : BleScanEvent
    data object MissingPermission : BleScanEvent
    data class Error(val message: String) : BleScanEvent
    data class RawPacket(val packet: YodaRawPacket) : BleScanEvent
    data class StabilizedReading(val packet: YodaRawPacket) : BleScanEvent
}

@Singleton
class YodaBleScanner @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val TARGET_DEVICE_NAME = "Yoda0"
    }

    fun hasBlePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.checkSelfPermission(android.Manifest.permission.BLUETOOTH_SCAN) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED &&
                context.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun scanMeasurements(): Flow<BleScanEvent> = callbackFlow {
        if (!hasBlePermissions()) {
            trySend(BleScanEvent.MissingPermission)
            close()
            return@callbackFlow
        }

        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter? = bluetoothManager?.adapter
        if (adapter == null || !adapter.isEnabled) {
            trySend(BleScanEvent.BluetoothDisabled)
            close()
            return@callbackFlow
        }

        val scanner = adapter.bluetoothLeScanner
        if (scanner == null) {
            trySend(BleScanEvent.Error("Scanner BLE indisponível neste dispositivo"))
            close()
            return@callbackFlow
        }

        val stabilizer = YodaReadingStabilizer()

        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val deviceName = result.scanRecord?.deviceName ?: result.device?.name
                if (deviceName != TARGET_DEVICE_NAME) return

                val mfgData = result.scanRecord?.manufacturerSpecificData ?: return
                for (i in 0 until mfgData.size()) {
                    val companyId = mfgData.keyAt(i)
                    val payload = mfgData.valueAt(i) ?: continue
                    val fullBytes = reconstructYodaBytes(companyId, payload) ?: continue
                    val packet = YodaPayloadParser.parse(fullBytes) ?: continue

                    trySend(BleScanEvent.RawPacket(packet))
                    val stabilized = stabilizer.onPacket(packet)
                    if (stabilized != null) {
                        trySend(BleScanEvent.StabilizedReading(stabilized))
                    }
                    break
                }
            }

            override fun onScanFailed(errorCode: Int) {
                trySend(BleScanEvent.Error("Falha no scan BLE (código $errorCode)"))
            }
        }

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        trySend(BleScanEvent.Scanning)
        scanner.startScan(null, settings, callback)

        awaitClose {
            runCatching { scanner.stopScan(callback) }
        }
    }

    /**
     * Android's ScanRecord splits the first 2 bytes of Manufacturer Specific Data (0xFF)
     * into the SparseArray key (little-endian companyId). If 0xC0 is the first byte of
     * the companyId, we prepend those 2 bytes back so the 0xC0.. payload matches the spec.
     */
    internal fun reconstructYodaBytes(companyId: Int, payload: ByteArray): ByteArray? {
        if (payload.isNotEmpty() && payload[0] == 0xC0.toByte()) {
            return payload
        }
        val lowByte = (companyId and 0xFF).toByte()
        val highByte = ((companyId shr 8) and 0xFF).toByte()
        if (lowByte == 0xC0.toByte()) {
            return byteArrayOf(lowByte, highByte) + payload
        }
        return null
    }
}
