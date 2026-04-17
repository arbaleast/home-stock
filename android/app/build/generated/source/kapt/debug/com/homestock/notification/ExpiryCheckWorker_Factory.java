package com.homestock.notification;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.homestock.data.api.HomeStockApi;
import com.homestock.data.local.AppDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class ExpiryCheckWorker_Factory {
  private final Provider<HomeStockApi> apiProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<AppDatabase> dbProvider;

  public ExpiryCheckWorker_Factory(Provider<HomeStockApi> apiProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<AppDatabase> dbProvider) {
    this.apiProvider = apiProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.dbProvider = dbProvider;
  }

  public ExpiryCheckWorker get(Context ctx, WorkerParameters workerParams) {
    return newInstance(ctx, workerParams, apiProvider.get(), notificationHelperProvider.get(), dbProvider.get());
  }

  public static ExpiryCheckWorker_Factory create(Provider<HomeStockApi> apiProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<AppDatabase> dbProvider) {
    return new ExpiryCheckWorker_Factory(apiProvider, notificationHelperProvider, dbProvider);
  }

  public static ExpiryCheckWorker newInstance(Context ctx, WorkerParameters workerParams,
      HomeStockApi api, NotificationHelper notificationHelper, AppDatabase db) {
    return new ExpiryCheckWorker(ctx, workerParams, api, notificationHelper, db);
  }
}
