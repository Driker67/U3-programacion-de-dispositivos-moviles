package es.prometeo.pmdm.ud3.p1;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import es.prometeo.pmdm.ud3.p1.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P1";

    private ActivityMainBinding binding;

    // ---- SoundPool (efectos) ----
    private SoundPool soundPool;
    private int idBeep, idBoing, idTambor;
    private int efectosListos = 0;

    // ---- MediaPlayer (música) ----
    private MediaPlayer musica;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1) SoundPool: se describe QUÉ tipo de sonido es (juego, efecto) con AudioAttributes
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)                 // hasta 4 efectos sonando a la vez
                .setAudioAttributes(atributos)
                .build();

        // La carga es asíncrona: hay que esperar a que termine antes de reproducir
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            Log.d(TAG, "Efecto " + sampleId + " cargado (status=" + status + ")");
            if (status == 0) efectosListos++;
            binding.txtEfectos.setText(getString(R.string.efectos_listos, efectosListos));
        });
        idBeep = soundPool.load(this, R.raw.efecto_beep, 1);
        idBoing = soundPool.load(this, R.raw.efecto_boing, 1);
        idTambor = soundPool.load(this, R.raw.efecto_tambor, 1);

        // play(id, volIzq, volDer, prioridad, repeticiones, velocidad)
        binding.btnBeep.setOnClickListener(v -> soundPool.play(idBeep, 1f, 1f, 1, 0, 1f));
        binding.btnBoing.setOnClickListener(v -> soundPool.play(idBoing, 1f, 1f, 1, 0, 1f));
        binding.btnTambor.setOnClickListener(v -> soundPool.play(idTambor, 1f, 1f, 1, 0, 1f));

        // 2) MediaPlayer: create() ya devuelve el reproductor PREPARADO
        binding.btnPlay.setOnClickListener(v -> {
            if (musica == null) {
                musica = MediaPlayer.create(this, R.raw.pista1);
                musica.setOnCompletionListener(mp -> {
                    Log.d(TAG, "Pista terminada");
                    mostrarMusica("terminada");
                    liberarMusica();
                });
            }
            musica.start();
            mostrarMusica("sonando");
        });
        binding.btnPause.setOnClickListener(v -> {
            if (musica != null && musica.isPlaying()) {
                musica.pause();
                mostrarMusica("en pausa");
            }
        });
        binding.btnStop.setOnClickListener(v -> {
            // Tras stop() habría que volver a preparar: es más sencillo liberar y crear de nuevo
            liberarMusica();
            mostrarMusica("parada");
        });
    }

    private void mostrarMusica(String estado) {
        binding.txtMusica.setText(getString(R.string.musica_estado, estado));
        Log.d(TAG, "Música › " + estado);
    }

    private void liberarMusica() {
        if (musica != null) {
            musica.release();     // libera el decodificador y la memoria nativa
            musica = null;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Si la app deja de verse, la música no debe seguir sonando
        if (musica != null && musica.isPlaying()) {
            musica.pause();
            mostrarMusica("en pausa");
        }
    }

    @Override
    protected void onDestroy() {
        liberarMusica();
        soundPool.release();
        super.onDestroy();
    }
}
