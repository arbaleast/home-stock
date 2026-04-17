package com.homestock.notification;

import android.content.Context;
import androidx.hilt.work.HiltWorker;
import androidx.work.*;
import com.homestock.data.api.HomeStockApi;
import com.homestock.data.local.AppDatabase;
import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;
import java.util.concurrent.TimeUnit;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0007\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B3\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0001\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u00a2\u0006\u0002\u0010\fJ\u000e\u0010\r\u001a\u00020\u000eH\u0082@\u00a2\u0006\u0002\u0010\u000fJ\u000e\u0010\u0010\u001a\u00020\u0011H\u0096@\u00a2\u0006\u0002\u0010\u000fJ\u000e\u0010\u0012\u001a\u00020\u000eH\u0082@\u00a2\u0006\u0002\u0010\u000fJ\b\u0010\u0013\u001a\u00020\u0014H\u0002R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0016"}, d2 = {"Lcom/homestock/notification/ExpiryCheckWorker;", "Landroidx/work/CoroutineWorker;", "ctx", "Landroid/content/Context;", "workerParams", "Landroidx/work/WorkerParameters;", "api", "Lcom/homestock/data/api/HomeStockApi;", "notificationHelper", "Lcom/homestock/notification/NotificationHelper;", "db", "Lcom/homestock/data/local/AppDatabase;", "(Landroid/content/Context;Landroidx/work/WorkerParameters;Lcom/homestock/data/api/HomeStockApi;Lcom/homestock/notification/NotificationHelper;Lcom/homestock/data/local/AppDatabase;)V", "checkLocalExpiringItems", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "doWork", "Landroidx/work/ListenableWorker$Result;", "fetchAndNotify", "isNetworkAvailable", "", "Companion", "app_debug"})
@androidx.hilt.work.HiltWorker
public final class ExpiryCheckWorker extends androidx.work.CoroutineWorker {
    @org.jetbrains.annotations.NotNull
    private final android.content.Context ctx = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.api.HomeStockApi api = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.notification.NotificationHelper notificationHelper = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.AppDatabase db = null;
    @org.jetbrains.annotations.NotNull
    public static final java.lang.String WORK_NAME = "expiry_check";
    @org.jetbrains.annotations.NotNull
    public static final com.homestock.notification.ExpiryCheckWorker.Companion Companion = null;
    
    @dagger.assisted.AssistedInject
    public ExpiryCheckWorker(@dagger.assisted.Assisted
    @org.jetbrains.annotations.NotNull
    android.content.Context ctx, @dagger.assisted.Assisted
    @org.jetbrains.annotations.NotNull
    androidx.work.WorkerParameters workerParams, @org.jetbrains.annotations.NotNull
    com.homestock.data.api.HomeStockApi api, @org.jetbrains.annotations.NotNull
    com.homestock.notification.NotificationHelper notificationHelper, @org.jetbrains.annotations.NotNull
    com.homestock.data.local.AppDatabase db) {
        super(null, null);
    }
    
    @java.lang.Override
    @org.jetbrains.annotations.Nullable
    public java.lang.Object doWork(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super androidx.work.ListenableWorker.Result> $completion) {
        return null;
    }
    
    private final java.lang.Object fetchAndNotify(kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object checkLocalExpiringItems(kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final boolean isNetworkAvailable() {
        return false;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bJ\u000e\u0010\t\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\n"}, d2 = {"Lcom/homestock/notification/ExpiryCheckWorker$Companion;", "", "()V", "WORK_NAME", "", "runOnce", "", "context", "Landroid/content/Context;", "schedule", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        public final void schedule(@org.jetbrains.annotations.NotNull
        android.content.Context context) {
        }
        
        public final void runOnce(@org.jetbrains.annotations.NotNull
        android.content.Context context) {
        }
    }
}