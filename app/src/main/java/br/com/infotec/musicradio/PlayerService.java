package br.com.infotec.musicradio;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;

public class PlayerService extends Service {

    private MediaPlayer player;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        NotificationChannel channel =
            new NotificationChannel(
                "infotec_player",
                "Infotec Music",
                NotificationManager.IMPORTANCE_LOW
            );

        getSystemService(NotificationManager.class)
            .createNotificationChannel(channel);
    }

    @Override
    public int onStartCommand(Intent intent,
                              int flags, int startId) {

        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if ("STOP".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        String url = intent.getStringExtra("url");
        String title = intent.getStringExtra("title");

        if (url == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        Intent stop = new Intent(this, PlayerService.class);
        stop.setAction("STOP");

        PendingIntent stopAction = PendingIntent.getService(
            this, 1, stop, PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification =
            new Notification.Builder(this, "infotec_player")
                .setContentTitle("Infotec Music Rádio Pro")
                .setContentText(title)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .addAction(android.R.drawable.ic_media_pause,
                    "Parar", stopAction)
                .setOngoing(true)
                .build();

        startForeground(1, notification);

        releasePlayer();

        try {
            player = new MediaPlayer();

            player.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            );

            player.setWakeMode(this,
                PowerManager.PARTIAL_WAKE_LOCK);

            player.setDataSource(this, Uri.parse(url));

            player.setOnPreparedListener(mp -> mp.start());

            player.setOnCompletionListener(mp -> stopSelf());

            player.setOnErrorListener((mp, what, extra) -> {
                stopSelf();
                return true;
            });

            player.prepareAsync();

        } catch (Exception e) {
            stopSelf();
        }

        return START_NOT_STICKY;
    }

    private void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    public void onDestroy() {
        releasePlayer();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
