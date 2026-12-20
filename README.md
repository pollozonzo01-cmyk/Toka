# Un toque (Android / Kotlin)

App mínima para solicitar la acción del sistema `GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN` mediante un AccessibilityService, un mosaico de Ajustes rápidos y un botón flotante movible.

## Abrir y compilar

1. Descarga e instala Android Studio (incluye el SDK y Gradle). GitHub Desktop sirve para clonar/publicar el repositorio, pero no compila APK por sí solo.
2. En Android Studio selecciona **Open** y abre la carpeta `SplitTap` (la carpeta que contiene `settings.gradle.kts`). Acepta la sincronización de Gradle e instala el SDK de Android 35 si lo solicita.
3. Conecta un teléfono Android o crea un emulador y pulsa **Run**. Para generar APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**. Android Studio mostrará el APK en el enlace de resultado.
4. En la app toca **Configurar servicio de Accesibilidad**, encuentra **SplitTap: dividir pantalla** y habilítalo. Android mostrará su advertencia estándar de accesibilidad.
5. El mosaico se agrega desde **Ajustes rápidos > Editar**. Para el flotante, habilita el switch y concede permiso de “mostrar sobre otras apps”. Se puede mover arrastrándolo.

## Compatibilidad y límites

- Requiere Android 7.0 (API 24) o posterior. `GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN` solo funciona si el fabricante/versión de Android admite pantalla dividida; puede devolver `false` en equipos o contextos incompatibles.
- La aplicación no fuerza la elección de dos apps. Primero abre la app que quieres colocar y luego toca el mosaico/botón; el comportamiento final depende del sistema.
- El mosaico y el botón flotante necesitan que el servicio de accesibilidad esté habilitado.
- El botón flotante es un servicio normal, no permanente: algunos fabricantes pueden detenerlo por gestión de batería.
- El proyecto no incluye Gradle Wrapper porque no hay wrapper/Android SDK en este entorno. Android Studio puede importar el proyecto y gestionar su Gradle. Usa JDK 17.
