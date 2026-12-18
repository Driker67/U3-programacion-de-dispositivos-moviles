package es.prometeo.pmdm.ud3.p5;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

import es.prometeo.pmdm.ud3.p5.databinding.ActivityMainBinding;

/** Editor P5: selector, carga reducida, filtros, ajustes, rotación y exportación. */
public class MainActivity extends AppCompatActivity {
    private static final String TAG = "P5";
    private ActivityMainBinding binding;
    private Bitmap original;
    private Bitmap actual;
    private boolean escalaGrises = false;
    private int brillo = 0;       // -100 a 100
    private int contraste = 100;  // 0 a 200; 100 es normal
    private int rotacion = 0;

    private final ActivityResultLauncher<PickVisualMediaRequest> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) cargarDesdeUri(uri);
            });

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inScaled = false;
        mostrarNueva(BitmapFactory.decodeResource(getResources(), R.drawable.paisaje, opciones));

        binding.btnElegir.setOnClickListener(v -> elegirFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));
        binding.btnOriginal.setOnClickListener(v -> {
            escalaGrises = false; brillo = 0; contraste = 100; rotacion = 0;
            binding.seekBrillo.setProgress(100);
            binding.seekContraste.setProgress(100);
            actualizarImagen();
        });
        binding.btnGris.setOnClickListener(v -> { escalaGrises = !escalaGrises; actualizarImagen(); });
        binding.btnRotar.setOnClickListener(v -> { rotacion = (rotacion + 90) % 360; actualizarImagen(); });
        binding.seekBrillo.setMax(200);
        binding.seekBrillo.setProgress(100);
        binding.seekContraste.setMax(200);
        binding.seekContraste.setProgress(100);
        binding.seekBrillo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { brillo = p - 100; binding.txtBrillo.setText("Brillo: " + brillo); actualizarImagen(); }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        binding.seekContraste.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { contraste = p; binding.txtContraste.setText("Contraste: " + p + "%"); actualizarImagen(); }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        binding.btnExportar.setOnClickListener(v -> compararFormatosYGuardar());
    }

    private void cargarDesdeUri(Uri uri) {
        BitmapFactory.Options medidas = new BitmapFactory.Options();
        medidas.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, medidas);
        } catch (IOException e) { mostrarError("No se pudo leer la fotografía"); return; }
        Log.d(TAG, "Tamaño original: " + medidas.outWidth + "x" + medidas.outHeight);
        BitmapFactory.Options decode = new BitmapFactory.Options();
        decode.inSampleSize = calcularMuestreo(medidas.outWidth, medidas.outHeight, 1080);
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(in, null, decode);
            if (bmp != null) {
                Log.d(TAG, "inSampleSize=" + decode.inSampleSize + "; resultado=" + bmp.getWidth() + "x" + bmp.getHeight());
                mostrarNueva(bmp);
            } else mostrarError("Formato de imagen no compatible");
        } catch (IOException e) { mostrarError("No se pudo cargar la fotografía"); }
    }

    /** Calcula una potencia de dos para que el lado mayor quede estrictamente por debajo de 1080 px. */
    static int calcularMuestreo(int ancho, int alto, int limite) {
        int muestra = 1;
        while (Math.max(ancho, alto) / muestra >= limite) muestra *= 2;
        return muestra;
    }

    private void mostrarNueva(Bitmap bmp) {
        if (original != null && !original.isRecycled()) original.recycle();
        original = bmp;
        escalaGrises = false; brillo = 0; contraste = 100; rotacion = 0;
        if (binding.seekBrillo != null) { binding.seekBrillo.setProgress(100); binding.seekContraste.setProgress(100); }
        actualizarImagen();
    }

    private void actualizarImagen() {
        if (original == null) return;
        Bitmap procesada = Bitmap.createBitmap(original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(procesada);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        ColorMatrix matriz = new ColorMatrix();
        if (escalaGrises) matriz.setSaturation(0f);
        float c = contraste / 100f;
        float desplazamiento = 128f * (1f - c) + brillo;
        ColorMatrix ajustes = new ColorMatrix(new float[]{
                c,0,0,0,desplazamiento, 0,c,0,0,desplazamiento,
                0,0,c,0,desplazamiento, 0,0,0,1,0});
        matriz.postConcat(ajustes);
        paint.setColorFilter(new ColorMatrixColorFilter(matriz));
        canvas.drawBitmap(original, 0, 0, paint);
        if (rotacion != 0) {
            Matrix m = new Matrix(); m.postRotate(rotacion);
            Bitmap girada = Bitmap.createBitmap(procesada, 0, 0, procesada.getWidth(), procesada.getHeight(), m, true);
            procesada.recycle(); procesada = girada;
        }
        if (actual != null && actual != original && !actual.isRecycled()) actual.recycle();
        actual = procesada;
        binding.img.setImageBitmap(actual);
        binding.txtInfo.setText(String.format(Locale.getDefault(), "%d x %d px · %d KB en memoria",
                actual.getWidth(), actual.getHeight(), actual.getByteCount() / 1024));
        binding.txtBrillo.setText("Brillo: " + brillo);
        binding.txtContraste.setText("Contraste: " + contraste + "%");
    }

    private void compararFormatosYGuardar() {
        if (actual == null) return;
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= 30 ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap.CompressFormat[] formatos = {Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG, webp};
        String[] nombres = {"JPEG", "PNG", "WebP"};
        int[] calidades = {80, 100, 80};
        File carpeta = new File(getCacheDir(), "UD3");
        if (!carpeta.exists()) carpeta.mkdirs();
        StringBuilder resultado = new StringBuilder("Comparativa de exportación\n");
        for (int i = 0; i < formatos.length; i++) {
            File archivo = new File(carpeta, "comparativa." + nombres[i].toLowerCase(Locale.ROOT));
            long inicio = SystemClock.elapsedRealtime();
            try (FileOutputStream out = new FileOutputStream(archivo)) {
                actual.compress(formatos[i], calidades[i], out); out.flush();
                long ms = SystemClock.elapsedRealtime() - inicio;
                resultado.append(String.format(Locale.getDefault(), "%s: %d KB · %d ms\n", nombres[i], archivo.length()/1024, ms));
                Log.d(TAG, nombres[i] + ": " + archivo.length()/1024 + " KB, " + ms + " ms");
            } catch (IOException e) { resultado.append(nombres[i]).append(": error\n"); }
        }
        try {
            guardarEnGaleria(actual);
            resultado.append("\nImagen guardada en Pictures/UD3");
            Toast.makeText(this, "Imagen guardada en la galería", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            resultado.append("\nNo se pudo guardar en galería: ").append(e.getMessage());
            Toast.makeText(this, "Error al guardar la imagen", Toast.LENGTH_LONG).show();
        }
        binding.txtInfo.setText(resultado.toString());
    }

    private void guardarEnGaleria(Bitmap bitmap) throws IOException {
        String nombre = "UD3_" + System.currentTimeMillis() + ".jpg";
        ContentValues valores = new ContentValues();
        valores.put(MediaStore.Images.Media.DISPLAY_NAME, nombre);
        valores.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT >= 29) {
            valores.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/UD3");
            valores.put(MediaStore.Images.Media.IS_PENDING, 1);
        }
        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
        if (uri == null) throw new IOException("No se pudo crear el archivo en la galería");
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null || !bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)) throw new IOException("Falló la compresión JPEG");
        } catch (IOException e) { getContentResolver().delete(uri, null, null); throw e; }
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues publicar = new ContentValues(); publicar.put(MediaStore.Images.Media.IS_PENDING, 0);
            getContentResolver().update(uri, publicar, null, null);
        }
    }

    private void mostrarError(String mensaje) { Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show(); }
    @Override protected void onDestroy() {
        super.onDestroy();
        if (actual != null && actual != original && !actual.isRecycled()) actual.recycle();
        if (original != null && !original.isRecycled()) original.recycle();
    }
}
