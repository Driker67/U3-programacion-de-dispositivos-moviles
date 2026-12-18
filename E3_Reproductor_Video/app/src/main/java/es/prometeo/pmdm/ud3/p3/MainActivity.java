package es.prometeo.pmdm.ud3.p3;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.Arrays;

import es.prometeo.pmdm.ud3.p3.databinding.ActivityMainBinding;
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P3";
    // Vídeo de prueba que usa la app de demostración oficial de Media3
    private static final String URL_RED = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4";

    private ActivityMainBinding binding;
    private ExoPlayer player;

    // Lo que hay que recordar para continuar donde se quedó
    private int indice = 0;
    private long posicion = 0L;
    private boolean reproducirAlVolver = true;

    private final Player.Listener escucha = new Player.Listener() {
        @Override
        public void onPlaybackStateChanged(int playbackState) {
            String nombre;
            switch (playbackState) {
                case Player.STATE_IDLE: nombre = "IDLE (sin preparar)"; break;
                case Player.STATE_BUFFERING: nombre = "BUFFERING (cargando)"; break;
                case Player.STATE_READY: nombre = "READY (listo)"; break;
                case Player.STATE_ENDED: nombre = "ENDED (terminado)"; break;
                default: nombre = "?";
            }
            binding.txtEstado.setText(getString(R.string.estado, nombre));
            Log.d(TAG, "Estado › " + nombre);
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            Log.d(TAG, "¿Reproduciendo? " + isPlaying);
        }

        @Override
        public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
            binding.txtTitulo.setText(mediaItem != null ? mediaItem.mediaMetadata.title : "");
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException error) {
            // Sin red, URL mal escrita, formato no admitido…: el código dice qué ha pasado
            binding.txtEstado.setText(getString(R.string.error, error.getErrorCodeName()));
            Log.e(TAG, "Error de reproducción: " + error.getErrorCodeName(), error);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnLocal.setOnClickListener(v -> { if (player != null) player.seekTo(0, 0L); });
        binding.btnRed.setOnClickListener(v -> { if (player != null) player.seekTo(1, 0L); });
    }

    @Override
    protected void onStart() {
        super.onStart();
        iniciarReproductor();
    }

    @Override
    protected void onStop() {
        super.onStop();
        liberarReproductor();
    }

    private void iniciarReproductor() {
        MediaItem local = new MediaItem.Builder()
                .setUri("android.resource://" + getPackageName() + "/" + R.raw.video_prueba)
                .setMediaMetadata(new MediaMetadata.Builder().setTitle("Vídeo local · res/raw (MP4 H.264 + AAC)").build())
                .build();
        MediaItem red = new MediaItem.Builder()
                .setUri(URL_RED)
                .setMediaMetadata(new MediaMetadata.Builder().setTitle("Vídeo en red · progresivo por HTTPS").build())
                .build();

        player = new ExoPlayer.Builder(this).build();
        binding.playerView.setPlayer(player);           // la vista muestra el vídeo y los controles
        player.addListener(escucha);
        player.setMediaItems(Arrays.asList(local, red), indice, posicion);
        player.setPlayWhenReady(reproducirAlVolver);
        player.prepare();                               // IDLE › BUFFERING › READY
    }

    private void liberarReproductor() {
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
            player.removeListener(escucha);
            player.release();                           // libera decodificadores: ¡imprescindible!
            player = null;
        }
        binding.playerView.setPlayer(null);
    }
}
