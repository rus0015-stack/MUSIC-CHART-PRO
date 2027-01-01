# MUSIC-CHART-PRO

Proyecto inicial Android para compilar desde GitHub Actions, sin instalar Android Studio en tu PC.

## Crear el repositorio
1. En GitHub, crea un repositorio nuevo llamado `MUSIC-CHART-PRO`.
2. Selecciona **Public** o **Private** según prefieras.
3. No agregues README, .gitignore ni licencia (este paquete ya incluye README).
4. Descarga y descomprime este ZIP.
5. En el repositorio, selecciona **Add file > Upload files**.
6. Arrastra el CONTENIDO de esta carpeta, incluyendo `.github`, `app`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` y `README.md`.
7. Confirma con **Commit changes** en la rama `main`.

## Compilar y descargar el APK
1. Abre la pestaña **Actions**.
2. Selecciona **Build Android APK**.
3. Abre la ejecución más reciente y espera a que termine en verde.
4. En **Artifacts**, descarga `Music-Chart-Pro-debug-apk`.
5. Extrae ese ZIP para obtener `app-debug.apk`.
6. Pasa el APK a tu Android e instálalo. Es posible que Android solicite permitir instalaciones desde esa fuente.

## Tecnología
- Kotlin + Jetpack Compose.
- Android mínimo API 26 (Android 8.0).
- JDK 17 y Gradle 8.9 en GitHub Actions.
- El workflow se ejecuta al hacer push a `main` o manualmente.

## Estado actual
Esta es una base inicial de interfaz y compilación. El editor avanzado de cuatro acordes por compás, biblioteca persistente, motor de partituras, transposición completa, exportación PDF/PNG y modo en vivo todavía requieren desarrollo y pruebas.
