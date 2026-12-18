# E4 · Grabadora de notas de voz (PMDM · UD3)

Proyecto Android Studio en Java. Sustituye la demo de cámara del proyecto inicial por una grabadora de notas de voz conforme al enunciado E4.

## Funcionalidades

### Nivel 1
- Solicita `RECORD_AUDIO` al pulsar **GRABAR** (no al abrir la aplicación).
- Si se deniega el permiso, muestra una explicación y la aplicación continúa abierta.
- Permite iniciar y detener una grabación.

### Nivel 2
- Guarda las notas como `nota_AAAAMMDD_HHMMSS.m4a`.
- Configura el contenedor MPEG-4 y el códec de audio AAC.
- Muestra el nombre y tamaño aproximado en KB.
- Permite escuchar la última nota grabada.

### Reto
- Muestra un cronómetro.
- Actualiza el medidor de nivel de audio cada 100 ms.
- Descarta grabaciones inferiores a un segundo.
- Detiene la grabación al pasar la aplicación a segundo plano (`onStop`).

## Ruta del archivo

Las notas se guardan en el almacenamiento específico de la aplicación, dentro de `Music`, mediante `getExternalFilesDir(Environment.DIRECTORY_MUSIC)`. No requiere permiso de almacenamiento. Para localizar el archivo en Android Studio, abre **View > Tool Windows > Device Explorer** y navega a:

`/sdcard/Android/data/es.prometeo.pmdm.ud3.p4/files/Music/`

La ruta exacta puede variar según el dispositivo/emulador.

## Prueba recomendada

1. Ejecuta la aplicación.
2. Pulsa **GRABAR** y concede el permiso del micrófono.
3. Habla durante al menos 2–3 segundos.
4. Pulsa **DETENER**.
5. Comprueba el nombre `.m4a`, el tamaño en KB y pulsa **ESCUCHAR ÚLTIMA NOTA**.
6. Comprueba el archivo desde Device Explorer.

## Conceptos para explicar

- `RECORD_AUDIO`: permiso peligroso que debe solicitarse en tiempo de ejecución.
- `MediaRecorder`: captura el micrófono y codifica el audio.
- `MPEG_4` + `AAC`: contenedor y códec usados para crear el archivo `.m4a`.
- `getMaxAmplitude()`: obtiene una muestra de amplitud para representar visualmente el nivel de entrada.
- `onStop()`: se usa para detener y guardar la grabación cuando la actividad deja de estar visible.

## Evidencia para la entrega

Añade una captura de la aplicación con una nota grabada, su nombre y tamaño visibles. Añade también una captura del archivo `.m4a` en Device Explorer para documentar la ruta solicitada.
