package com.CS360Project2;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public final class NotificationHelper {

    public static final String CHANNEL_ID = "low_inventory_channel";

    private NotificationHelper() {}

    public static void createChannels(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_low_inventory_name),
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(context.getString(R.string.channel_low_inventory_desc));
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    public static void showLowStock(Context context, Product product) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(context.getString(R.string.low_stock_title))
                .setContentText(context.getString(
                        R.string.low_stock_text, product.getName(), product.getQuantity()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        // One notification per product: a repeat alert replaces the old one instead of stacking
        NotificationManagerCompat.from(context).notify(product.getId().hashCode(), notification);
    }
}