# Plan de Implementación Actualizado de la App Eurojackpot

Una aplicación completa de Eurojackpot en Jetpack Compose y Material 3 con seguridad por PIN, generador interactivo, historial de sorteos y gestión de apuestas guardadas.

## Revisión del Usuario Requerida

> [!IMPORTANT]
> Nuevas características solicitadas:
> 1. **Pantalla de Bloqueo por PIN**: Pantalla de seguridad al iniciar la app solicitando un PIN (con opción de configurar/validar PIN).
> 2. **Pestañas Visibles**: Navegación clara por pestañas en la interfaz principal.
> 3. **Generador Vacío hasta Generar**: Pantalla de generador que comienza vacía y muestra las combinaciones al pulsar el botón de generar.
> 4. **Histórico (3 y 6 meses)**: Pestaña o sección de histórico de sorteos pasados (últimos 3 y 6 meses simulados/guardados).
> 5. **Mis Apuestas (Guardar y Borrar)**: Capacidad de guardar combinaciones generadas y eliminarlas individualmente.
> 6. **Logo / Presentación**: Pantalla de presentación y diseño visual pulido con icono/logo.

## Cambios Propuestos

### Capa de Datos y Modelos
- [NEW] [EurojackpotBet.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/data/EurojackpotBet.kt)
  - Modelo para apuestas guardadas y sorteos históricos.
- [NEW] [SecurityPrefs.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/data/SecurityPrefs.kt)
  - Gestión del PIN de seguridad para abrir la app.

### Capa de ViewModel y Lógica
- [NEW] [EurojackpotViewModel.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/ui/viewmodel/EurojackpotViewModel.kt)
  - Estado del PIN, autenticación, generación de combinaciones vacía hasta pulso, historial de 3 y 6 meses, y guardado/borrado de apuestas.

### Capa UI (Jetpack Compose y Material 3)
- [NEW] [PinLockScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/ui/screens/PinLockScreen.kt)
  - Pantalla de bloqueo por PIN al abrir la app.
- [NEW] [NumberBall.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/ui/components/NumberBall.kt)
  - Componente visual de bolas (números principales azules y euro dorados).
- [NEW] [GeneratorScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/ui/screens/GeneratorScreen.kt)
  - Generador que inicia vacío y genera mediante botón.
- [NEW] [HistoryScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/ui/screens/HistoryScreen.kt)
  - Histórico de sorteos (filtros de 3 y 6 meses).
- [NEW] [SavedBetsScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/ui/screens/SavedBetsScreen.kt)
  - Apuestas guardadas con opción de borrar.
- [MODIFY] [MainActivity.kt](file:///C:/Users/usuario/AndroidStudioProjects/Eurojacpot/app/src/main/java/com/example/eurojacpot/MainActivity.kt)
  - Orquestador de autenticación por PIN y pestañas visibles.

## Plan de Verificación

### Pruebas Automatizadas
- Pruebas unitarias de validación de PIN y generación de combinaciones.

### Verificación Manual
- Probar desbloqueo con PIN al abrir la app.
- Verificar que el generador inicia vacío y muestra combinaciones al pulsar el botón.
- Comprobar pestañas de Generador, Histórico (3 y 6 meses) y Mis Apuestas con guardado y borrado.
