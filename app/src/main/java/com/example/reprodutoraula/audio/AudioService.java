package com.example.reprodutoraula.audio;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;


import static com.example.reprodutoraula.audio.AudioContract.*;

public class AudioService extends Service {

    private static final int NOTIFICATION_ID = 1;

    private MediaPlayer mediaPlayer;
    private String tituloAula;

    private AudioNotificationManager notificationManager;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable atualizador = new Runnable() {

        @Override
        public void run() {

            if (isReproduzindo()) {

                enviarProgresso();

                handler.postDelayed(this, 1000);
            }
        }
    };

    // Ciclo de vida do serviço

    @Override
    public void onCreate() {
        super.onCreate();
        notificationManager = new AudioNotificationManager(this);
        notificationManager.criarCanalNotificacao();
    }

    @Override
    public int onStartCommand(
            Intent intent,
            int flags,
            int startId
    ) {

        if (intent == null) {

            encerrarReproducao();

            return START_NOT_STICKY;
        }

        String action = intent.getAction();

        if (ACTION_PLAY.equals(action)) {

            int audioId = intent.getIntExtra(
                    EXTRA_AUDIO_ID, 0
            );

            String titulo = intent.getStringExtra(
                    EXTRA_TITULO
            );

            reproduzir(audioId, titulo);

        } else if (ACTION_STOP.equals(action)) {

            encerrarReproducao();

        } else if (ACTION_GET_ESTADO.equals(action)) {

            enviarProgresso();

            if (mediaPlayer == null) {
                stopSelf();
            }

        } else if (mediaPlayer == null) {

            stopSelf();
        }

        return START_NOT_STICKY;
    }

    // Gerenciamento da reprodução

    private void reproduzir(int audioId, String titulo) {

        if (mediaPlayer != null) {
            return;
        }

        if (audioId == 0 || titulo == null) {
            encerrarReproducao();
            return;
        }

        tituloAula = titulo;

        startForeground(
                NOTIFICATION_ID,
                notificationManager.criarNotificacao(titulo)
        );

        mediaPlayer = MediaPlayer.create(this, audioId);

        if (mediaPlayer == null) {
            encerrarReproducao();
            return;
        }

        mediaPlayer.setOnCompletionListener(
                mp -> encerrarReproducao()
        );

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            encerrarReproducao();
            return true;
        });

        mediaPlayer.start();
        iniciarAtualizador();
    }

    private void encerrarReproducao() {
        liberarReprodutor();
        enviarProgresso();
        stopSelf();
    }
    private boolean isReproduzindo() {
        return mediaPlayer != null
                && mediaPlayer.isPlaying();
    }
    private void liberarReprodutor() {

        pararAtualizador();

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        tituloAula = null;

        stopForeground(STOP_FOREGROUND_REMOVE);
    }


    // Gerenciamento das atualizações periódicas

    private void iniciarAtualizador() {
        handler.removeCallbacks(atualizador);
        handler.post(atualizador);
    }

    private void pararAtualizador() {
        handler.removeCallbacks(atualizador);
    }

    // Comunicação com a MainActivity
    private void enviarProgresso() {
        int posicao = 0;
        int duracao = 0;

        if (mediaPlayer != null) {
            posicao = mediaPlayer.getCurrentPosition();
            duracao = mediaPlayer.getDuration();
        }

        Intent intent = new Intent(ACTION_PROGRESSO);

        intent.setPackage(getPackageName());

        intent.putExtra(EXTRA_TITULO, tituloAula);
        intent.putExtra(EXTRA_POSICAO, posicao);
        intent.putExtra(EXTRA_DURACAO, duracao);

        intent.putExtra(
                EXTRA_REPRODUZINDO,
                isReproduzindo()
        );

        sendBroadcast(intent);
    }

    // Encerramento do serviço

    @Override
    public void onDestroy() {

        liberarReprodutor();

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {

        return null;
    }
}