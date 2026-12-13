package com.example.reprodutoraula.audio;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.reprodutoraula.MainActivity;
import com.example.reprodutoraula.R;

public class AudioNotificationManager {

    private static final String CHANNEL_ID = "audio_channel";

    private final Context context;

    public AudioNotificationManager(Context context) {

        this.context = context.getApplicationContext();
    }

    public void criarCanalNotificacao() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Reprodução de áudio",
                            NotificationManager.IMPORTANCE_LOW
                    );

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    private PendingIntent criarPendingIntent() {

        Intent intent = new Intent(
                context,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        return PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );
    }

    public Notification criarNotificacao(String titulo) {

        return new NotificationCompat.Builder(
                context,
                CHANNEL_ID
        )
                .setSmallIcon(R.drawable.ic_play)
                .setContentTitle(titulo)
                .setContentText("Aula em reprodução")
                .setContentIntent(criarPendingIntent())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }
}