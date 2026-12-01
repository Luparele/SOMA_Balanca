# Soma — Balança de Bioimpedância (BLE)

Aplicativo Android nativo desenvolvido em **Kotlin** e **Jetpack Compose (Material 3)** com visual **Material Glass (Glassmorphism)**, 100% offline (*local-first*), sem anúncios, sem rastreamento e sem dependência de servidores externos.

## Funcionalidades

* **Leitura Passiva via BLE (`Yoda0`)**: Decodificação em tempo real dos pacotes *Manufacturer Specific Data* (`0xC0`), com estabilização de 3 pacotes consecutivos e deduplicação automática de 60 segundos.
* **Motor BIA Calibrado**: Cálculo de 14 indicadores corporais (IMC, Gordura Corporal %, Massa Gorda, Músculo Esquelético %, Massa Muscular Total, Água Corporal %, Gordura Visceral, Massa Óssea, TMB, Proteína %, Índice de Obesidade, Idade Metabólica e Massa Livre de Gordura) com limiares dinâmicos por altura.
* **Histórico & Evolução**: Gráficos interativos em `Canvas`, filtros por período (`7 dias`, `30 dias`, `90 dias`, `Tudo`) e métrica, exclusão por deslize (*swipe*) e exportação offline para **CSV** e **JSON**.
* **Perfil & Aparência**: Tela de apresentação de perfil com alternância de tema (**Claro**, **Escuro** e **Sistema**), edição biométrica e diagnóstico BLE em tempo real.

---

## Histórico de Builds (APKs para a Comunidade)

| Versão | Data | Tipo | Download | Notas |
| :--- | :--- | :--- | :--- | :--- |
| `v1.0.0` | 2026-12-01 | Debug APK | [soma-v1.0.0-debug.apk](builds/soma-v1.0.0-debug.apk) | Primeiro release: Core BLE (`Yoda0`), Engine BIA, Room + DataStore, UI Material Glass, tema Claro/Escuro, novo ícone e nome **Soma**. |
