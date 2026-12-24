# Limpieza (Android)

App de limpieza: borrar fotos por fecha en bloque y revisar apps sin uso, con apps protegidas que nunca se marcan solas. Tema claro/oscuro automático según el teléfono.

## Cómo obtener el APK

1. Crea un repositorio vacío en GitHub (por ejemplo `limpieza-android`).
2. Descomprime este archivo y sube todo su contenido al repositorio (incluida la carpeta `.github`).
3. Ve a la pestaña **Actions** del repositorio. El flujo "Compilar APK" corre solo al subir el código.
4. Cuando termine, abre la ejecución y descarga el archivo **limpieza-debug-apk** en la sección Artifacts.
5. Descomprímelo, pasa el `app-debug.apk` a tu teléfono e instálalo. Tendrás que permitir instalar apps desde fuentes desconocidas.

## Estado

- Las pantallas (Inicio, Fotos por fecha, Apps) funcionan con datos de ejemplo.
- Pendiente: leer las fotos reales con `MediaStore`, borrarlas con `MediaStore.createDeleteRequest`, y listar y desinstalar apps reales.
- Nombre de paquete de ejemplo: `com.ejemplo.limpieza`. Cámbialo en `app/build.gradle.kts` y en la carpeta `java/` si quieres otro.

## Notas

- Un APK de depuración se instala directamente, pero no sirve para Google Play. Para publicar necesitas una clave de firma y una cuenta de Play Console.
- Google Play restringe `QUERY_ALL_PACKAGES`, el permiso para listar todas las apps. Hay que revisarlo antes de publicar.
