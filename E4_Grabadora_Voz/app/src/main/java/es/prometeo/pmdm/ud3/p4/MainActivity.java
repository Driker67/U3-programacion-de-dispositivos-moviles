package es.prometeo.pmdm.ud3.p4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Environment;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import es.prometeo.pmdm.ud3.p4.databinding.ActivityMainBinding;

/** E4: Grabadora de notas de voz MPEG-4/AAC. */
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private MediaRecorder recorder;
    private MediaPlayer player;
    private File archivoActual;
    private boolean grabando = false;
    private long inicioMs;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable actualizar = new Runnable() {
        @Override public void run() {
            if (!grabando || recorder == null) return;
            long segundos = (System.currentTimeMillis() - inicioMs) / 1000;
            binding.txtCronometro.setText(String.format(Locale.getDefault(), "%02d:%02d", segundos / 60, segundos % 60));
            try {
                int amplitud = recorder.getMaxAmplitude();
                binding.barraNivel.setProgress(Math.min(100, amplitud * 100 / 32767));
            } catch (IllegalStateException ignored) { }
            handler.postDelayed(this, 100);
        }
    };

    private final ActivityResultLauncher<String> pedirPermiso = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) iniciarGrabacion();
                else {
                    binding.txtEstado.setText("Permiso denegado. Activa el micrófono en Ajustes para grabar.");
                    Toast.makeText(this, "Se necesita permiso de micrófono", Toast.LENGTH_LONG).show();
                }
            });

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnGrabar.setOnClickListener(v -> {
            if (grabando) detenerGrabacion();
            else if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) iniciarGrabacion();
            else pedirPermiso.launch(Manifest.permission.RECORD_AUDIO);
        });
        binding.btnEscuchar.setOnClickListener(v -> escucharUltima());
        binding.btnEscuchar.setEnabled(false);
        binding.txtEstado.setText("Pulsa GRABAR para crear una nota de voz.");
    }

    private void iniciarGrabacion() {
        try {
            File carpeta = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
            if (carpeta == null) throw new IOException("No se encuentra el almacenamiento de la aplicación");
            if (!carpeta.exists() && !carpeta.mkdirs()) throw new IOException("No se pudo crear la carpeta");
            String fecha = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            archivoActual = new File(carpeta, "nota_" + fecha + ".m4a");
            recorder = Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(this) : new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioEncodingBitRate(128000);
            recorder.setAudioSamplingRate(44100);
            recorder.setOutputFile(archivoActual.getAbsolutePath());
            recorder.prepare();
            recorder.start();
            grabando = true;
            inicioMs = System.currentTimeMillis();
            binding.btnGrabar.setText("DETENER");
            binding.btnEscuchar.setEnabled(false);
            binding.txtEstado.setText("Grabando: " + archivoActual.getName());
            handler.post(actualizar);
        } catch (Exception e) {
            liberarGrabadora();
            binding.txtEstado.setText("No se pudo iniciar la grabación: " + e.getMessage());
            Toast.makeText(this, "Error al grabar audio", Toast.LENGTH_LONG).show();
        }
    }

    private void detenerGrabacion() {
        if (!grabando) return;
        handler.removeCallbacks(actualizar);
        grabando = false;
        try {
            recorder.stop();
            long bytes = archivoActual.length();
            if ((System.currentTimeMillis() - inicioMs) < 1000 || bytes == 0) {
                archivoActual.delete();
                binding.txtEstado.setText("Grabación inferior a 1 segundo descartada.");
                binding.btnEscuchar.setEnabled(false);
            } else {
                long kb = Math.max(1, (bytes + 1023) / 1024);
                binding.txtEstado.setText("Guardada: " + archivoActual.getName() + " · " + kb + " KB\nRuta: " + archivoActual.getAbsolutePath());
                binding.btnEscuchar.setEnabled(true);
            }
        } catch (RuntimeException e) {
            if (archivoActual != null) archivoActual.delete();
            binding.txtEstado.setText("La grabación no se pudo guardar correctamente.");
        } finally {
            liberarGrabadora();
            binding.btnGrabar.setText("GRABAR");
            binding.barraNivel.setProgress(0);
        }
    }

    private void escucharUltima() {
        if (archivoActual == null || !archivoActual.exists()) return;
        liberarReproductor();
        try {
            player = new MediaPlayer();
            player.setDataSource(archivoActual.getAbsolutePath());
            player.setOnCompletionListener(mp -> { liberarReproductor(); binding.txtEstado.setText("Reproducción terminada."); });
            player.prepare();
            player.start();
            binding.txtEstado.setText("Reproduciendo " + archivoActual.getName());
        } catch (IOException e) {
            liberarReproductor();
            binding.txtEstado.setText("No se pudo reproducir la nota.");
        }
    }

    private void liberarGrabadora() {
        if (recorder != null) { try { recorder.reset(); } catch (Exception ignored) { } recorder.release(); recorder = null; }
    }
    private void liberarReproductor() {
        if (player != null) { try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) { } player.release(); player = null; }
    }
    @Override protected void onStop() {
        super.onStop();
        if (grabando) detenerGrabacion();
        liberarReproductor();
    }
    @Override protected void onDestroy() {
        handler.removeCallbacks(actualizar);
        liberarGrabadora(); liberarReproductor();
        super.onDestroy();
    }
}
