# UD3 · E5 – Editor de fotografías

**Módulo:** 0489 · Programación multimedia y dispositivos móviles (PMDM) · DAM 2.º  
**Proyecto de partida:** P5_Imagenes  
**Entrega:** 18/12/2026

## Funcionalidades implementadas

### Nivel 1 · 5 puntos
- Selector de fotografías del sistema mediante Android Photo Picker.
- Carga reducida con `BitmapFactory.Options.inSampleSize`.
- Se consulta primero el tamaño original (`inJustDecodeBounds`) y después se decodifica una versión cuyo lado mayor queda por debajo de 1080 píxeles.
- El valor de `inSampleSize` y las dimensiones resultantes se muestran en Logcat con la etiqueta `P5`.
- Interruptor de blanco y negro mediante `ColorMatrix.setSaturation(0f)`.

### Nivel 2 · 3 puntos
- SeekBar de brillo (de -100 a +100).
- SeekBar de contraste (de 0 % a 200 %, siendo 100 % el valor normal).
- Botón para rotar la fotografía 90 grados.
- Botón para restablecer la edición.

### Reto · 2 puntos
- Comparación de JPEG, PNG y WebP.
- Se registran tamaño en KB y tiempo de compresión en ms para cada formato.
- Se guarda la imagen editada en la galería, dentro de `Pictures/UD3`, mediante `MediaStore`.

## Tabla de comparación

Al pulsar **Comparar formatos y guardar en galería**, la aplicación genera la comparativa con la imagen que esté editada en ese momento. Los valores dependen de la fotografía y del dispositivo; no se rellenan con cifras inventadas.

| Formato | Calidad usada | Características |
|---|---:|---|
| JPEG | 80 | Compresión con pérdida; adecuado para fotografías. |
| PNG | 100 (ignorada por PNG) | Compresión sin pérdida; admite transparencia. |
| WebP | 80 | Puede comprimir con pérdida y suele ofrecer buen tamaño para imágenes web. |

**¿Qué formato usaría?** Para una galería de fotografías elegiría JPEG o WebP por su menor tamaño habitual. Para un icono que necesite transparencia elegiría PNG o WebP sin pérdida.

## Conceptos que debo saber explicar

- **`inJustDecodeBounds`:** permite conocer ancho, alto y tipo de imagen sin cargar todos sus píxeles en memoria.
- **`inSampleSize`:** reduce la resolución durante la decodificación. Un valor 2 reduce aproximadamente a la mitad el ancho y el alto; un valor 4 los reduce aproximadamente a una cuarta parte.
- **`ColorMatrix`:** matriz que transforma los componentes de color de cada píxel. Poner la saturación a cero elimina el color.
- **`SeekBar`:** control deslizante que permite cambiar el brillo y el contraste.
- **`Matrix.postRotate(90)`:** aplica una rotación de 90 grados.
- **`Bitmap.compress`:** codifica el bitmap en JPEG, PNG o WebP. El tiempo se mide con `SystemClock.elapsedRealtime()` y el tamaño se obtiene con `File.length()`.
- **`MediaStore`:** permite guardar la fotografía en la galería pública del dispositivo. En Android 10 o superior se indica la carpeta con `RELATIVE_PATH` y se publica el archivo al terminar (`IS_PENDING = 0`).

## Pruebas que debo realizar en el emulador

1. Abrir la aplicación y comprobar que aparece la imagen de ejemplo.
2. Pulsar **Elegir fotografía** y seleccionar una imagen de la galería.
3. Revisar en Logcat (filtro `P5`) el tamaño original, `inSampleSize` y el tamaño cargado.
4. Activar y desactivar blanco y negro.
5. Mover los controles de brillo y contraste.
6. Girar la imagen y restablecerla.
7. Pulsar **Comparar formatos y guardar en galería**.
8. Comprobar la tabla de tamaños y tiempos en pantalla y que la fotografía aparece en `Pictures/UD3`.

## Capturas pendientes para la entrega

Añadir aquí capturas reales del emulador: pantalla inicial, imagen seleccionada, filtro aplicado, controles de brillo/contraste y resultado de exportación. No se incluyen capturas simuladas.

## Fuentes oficiales

- [Android Developers · Cargar mapas de bits grandes de forma eficiente](https://developer.android.com/topic/performance/graphics/load-bitmap)
- [Android Developers · Selector de fotos (Photo Picker)](https://developer.android.com/training/data-storage/shared/photopicker)
- [Android Developers · ColorMatrix](https://developer.android.com/reference/android/graphics/ColorMatrix)
- [Android Developers · Bitmap.CompressFormat](https://developer.android.com/reference/android/graphics/Bitmap.CompressFormat)
- [Android Developers · MediaStore](https://developer.android.com/reference/android/provider/MediaStore)
