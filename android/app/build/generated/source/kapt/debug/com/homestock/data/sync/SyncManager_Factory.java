package com.homestock.data.sync;

import android.content.Context;
import com.homestock.data.api.HomeStockApi;
import com.homestock.data.local.AppDatabase;
import com.homestock.widget.WidgetUpdater;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class SyncManager_Factory implements Factory<SyncManager> {
  private final Provider<Context> ctxProvider;

  private final Provider<HomeStockApi> apiProvider;

  private final Provider<AppDatabase> dbProvider;

  private final Provider<WidgetUpdater> widgetUpdaterProvider;

  public SyncManager_Factory(Provider<Context> ctxProvider, Provider<HomeStockApi> apiProvider,
      Provider<AppDatabase> dbProvider, Provider<WidgetUpdater> widgetUpdaterProvider) {
    this.ctxProvider = ctxProvider;
    this.apiProvider = apiProvider;
    this.dbProvider = dbProvider;
    this.widgetUpdaterProvider = widgetUpdaterProvider;
  }

  @Override
  public SyncManager get() {
    return newInstance(ctxProvider.get(), apiProvider.get(), dbProvider.get(), widgetUpdaterProvider.get());
  }

  public static SyncManager_Factory create(Provider<Context> ctxProvider,
      Provider<HomeStockApi> apiProvider, Provider<AppDatabase> dbProvider,
      Provider<WidgetUpdater> widgetUpdaterProvider) {
    return new SyncManager_Factory(ctxProvider, apiProvider, dbProvider, widgetUpdaterProvider);
  }

  public static SyncManager newInstance(Context ctx, HomeStockApi api, AppDatabase db,
      WidgetUpdater widgetUpdater) {
    return new SyncManager(ctx, api, db, widgetUpdater);
  }
}
