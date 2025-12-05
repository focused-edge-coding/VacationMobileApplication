package com.example.fcolle1d308.UI;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

import com.example.fcolle1d308.R;

public class MyReceiver extends BroadcastReceiver {
    String channel_id = "test";
    static int notificationID;

    @Override
    public void onReceive(Context context, Intent intent) {
        String msg = intent.getStringExtra("key");
        String title = intent.getStringExtra("title");
        if (title == null){
            title = "Vacation Alert";
        }

        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();

        createNotificationChannel(context, channel_id);
        Notification n = new NotificationCompat.Builder(context, channel_id).setSmallIcon(R.drawable.ic_launcher_foreground).setContentText(msg).setContentTitle(title).setAutoCancel(true).build();

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(notificationID++, n);
    }

    public void createNotificationChannel(Context context, String CHANNEL_ID) {
        CharSequence name = "projectChannel";
        String description = "D308projectChannel";
        int importance = NotificationManager.IMPORTANCE_DEFAULT;
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
        channel.setDescription(description);
        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(channel);
    }
}
