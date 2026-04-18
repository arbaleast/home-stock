package com.homestock.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.homestock.R;
import com.homestock.data.model.ExpiryAlert;
import com.homestock.data.model.ForecastItem;
import dagger.hilt.android.qualifiers.ApplicationContext;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0011\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\u0005\u001a\u00020\u0006J\u0006\u0010\u0007\u001a\u00020\u0006J\b\u0010\b\u001a\u00020\u0006H\u0002J\u0014\u0010\t\u001a\u00020\u00062\f\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bJ\u0014\u0010\r\u001a\u00020\u00062\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/homestock/notification/NotificationHelper;", "", "ctx", "Landroid/content/Context;", "(Landroid/content/Context;)V", "cancelConsumptionNotification", "", "cancelNotification", "createChannels", "showConsumptionNotification", "forecasts", "", "Lcom/homestock/data/model/ForecastItem;", "showExpiryNotification", "alerts", "Lcom/homestock/data/model/ExpiryAlert;", "Companion", "app_debug"})
public final class NotificationHelper {
    @org.jetbrains.annotations.NotNull
    private final android.content.Context ctx = null;
    @org.jetbrains.annotations.NotNull
    public static final java.lang.String CHANNEL_ID_EXPIRY = "homestock_expiry";
    @org.jetbrains.annotations.NotNull
    public static final java.lang.String CHANNEL_NAME_EXPIRY = "\u4fdd\u8d28\u671f\u63d0\u9192";
    public static final int NOTIFICATION_ID_EXPIRY = 1001;
    @org.jetbrains.annotations.NotNull
    public static final java.lang.String CHANNEL_ID_CONSUMPTION = "homestock_consumption";
    @org.jetbrains.annotations.NotNull
    public static final java.lang.String CHANNEL_NAME_CONSUMPTION = "\u5e93\u5b58\u6d88\u8017\u63d0\u9192";
    public static final int NOTIFICATION_ID_CONSUMPTION = 1002;
    @org.jetbrains.annotations.NotNull
    public static final com.homestock.notification.NotificationHelper.Companion Companion = null;
    
    @javax.inject.Inject
    public NotificationHelper(@dagger.hilt.android.qualifiers.ApplicationContext
    @org.jetbrains.annotations.NotNull
    android.content.Context ctx) {
        super();
    }
    
    private final void createChannels() {
    }
    
    public final void showExpiryNotification(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.ExpiryAlert> alerts) {
    }
    
    public final void showConsumptionNotification(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.ForecastItem> forecasts) {
    }
    
    public final void cancelNotification() {
    }
    
    public final void cancelConsumptionNotification() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000b"}, d2 = {"Lcom/homestock/notification/NotificationHelper$Companion;", "", "()V", "CHANNEL_ID_CONSUMPTION", "", "CHANNEL_ID_EXPIRY", "CHANNEL_NAME_CONSUMPTION", "CHANNEL_NAME_EXPIRY", "NOTIFICATION_ID_CONSUMPTION", "", "NOTIFICATION_ID_EXPIRY", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}