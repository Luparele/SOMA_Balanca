package com.example.yodabia

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.yodabia.domain.model.AppThemeMode
import com.example.yodabia.theme.YodaBiaTheme
import com.example.yodabia.ui.YodaBiaViewModel
import com.example.yodabia.ui.components.GlassBackground
import com.example.yodabia.ui.screens.HistoryScreen
import com.example.yodabia.ui.screens.MeasurementScreen
import com.example.yodabia.ui.screens.ProfileEditScreen
import com.example.yodabia.ui.screens.ProfileScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YodaBiaRoot()
        }
    }
}

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

@Composable
fun YodaBiaRoot(
    viewModel: YodaBiaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (state.themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    YodaBiaTheme(darkTheme = isDark) {
        GlassBackground(modifier = Modifier.fillMaxSize()) {
            YodaBiaApp(
                viewModel = viewModel,
                isDark = isDark
            )
        }
    }
}

@Composable
private fun YodaBiaApp(
    viewModel: YodaBiaViewModel,
    isDark: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var isEditingProfile by rememberSaveable { mutableStateOf(false) }

    val blePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        viewModel.onPermissionsResult(allGranted)
    }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = viewModel.exportCsv()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val tabs = listOf(
        NavTab("Medição", Icons.Outlined.MonitorWeight),
        NavTab("Histórico", Icons.AutoMirrored.Outlined.ShowChart),
        NavTab("Perfil", Icons.Outlined.Person)
    )

    val navBarBg = if (isDark) Color(0xCC0D1428) else Color(0xCCFFFFFF)
    val navBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.8f)

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(
                containerColor = navBarBg,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.border(width = 0.5.dp, color = navBorder)
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            if (index != 2) {
                                isEditingProfile = false
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> MeasurementScreen(
                state = state,
                onRequestBlePermissions = { permissionLauncher.launch(blePermissions) },
                onStartScan = { viewModel.startBleScan() },
                onSaveReading = { viewModel.saveCurrentReading() },
                onLoadDemoData = { viewModel.loadDemoMeasurements() },
                modifier = Modifier.padding(innerPadding)
            )
            1 -> HistoryScreen(
                state = state,
                onSelectPeriod = viewModel::setPeriodFilter,
                onSelectMetric = viewModel::setChartMetric,
                onDeleteMeasurement = viewModel::deleteMeasurement,
                onExportCsv = { csvExportLauncher.launch("soma_historico.csv") },
                onExportJson = { jsonExportLauncher.launch("soma_backup.json") },
                modifier = Modifier.padding(innerPadding)
            )
            2 -> if (isEditingProfile) {
                ProfileEditScreen(
                    state = state,
                    onSaveProfile = viewModel::updateProfile,
                    onBack = { isEditingProfile = false },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                ProfileScreen(
                    state = state,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onOpenEditProfile = { isEditingProfile = true },
                    onLoadDemoData = { viewModel.loadDemoMeasurements() },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
