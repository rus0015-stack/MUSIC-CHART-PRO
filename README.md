# MUSIC CHART PRO

Proyecto Android nativo inicial para Android 8.0 (API 26) o superior.

## Compilar desde GitHub (sin Android Studio)

El workflow `.github/workflows/android-apk.yml` compila el proyecto automáticamente al subir cambios a `main` o `master`, y también permite ejecutarlo manualmente desde la pestaña **Actions**.

Cuando termine correctamente:
1. Abre **Actions**.
2. Entra en la ejecución más reciente de **Build Android APK**.
3. En **Artifacts**, descarga `MUSIC-CHART-PRO-debug-APK`.
4. Descomprime el ZIP descargado para obtener `app-debug.apk`.

Este es un APK de depuración para pruebas. Antes de distribuirlo públicamente prepararemos una compilación firmada.
