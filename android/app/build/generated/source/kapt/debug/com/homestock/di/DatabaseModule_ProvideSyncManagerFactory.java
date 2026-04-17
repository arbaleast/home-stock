package com.homestock.di;

import android.content.Context;
import com.homestock.data.api.HomeStockApi;
import com.homestock.data.local.AppDatabase;
import com.homestock.data.sync.SyncManager;
import com.homestock.widget.WidgetUpdater;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideSyncManagerFactory implements Factory<SyncManager> {
  private final Provider<Context> contextProvider;

  private final Provider<HomeStockApi> apiProvider;

  private final Provider<AppDatabase> dbProvider;

  private final Provider<WidgetUpdater> widgetUpdaterProvider;

  public DatabaseModule_ProvideSyncManagerFactory(Provider<Context> contextProvider,
      Provider<HomeStockApi> apiProvider, Provider<AppDatabase> dbProvider,
      Provider<WidgetUpdater> widgetUpdaterProvider) {
    this.contextProvider = contextProvider;
    this.apiProvider = apiProvider;
    this.dbProvider = dbProvider;
    this.widgetUpdaterProvider = widgetUpdaterProvider;
  }

  @Override
  public SyncManager get() {
    return provideSyncManager(contextProvider.get(), apiProvider.get(), dbProvider.get(), widgetUpdaterProvider.get());
  }

  public static DatabaseModule_ProvideSyncManagerFactory create(Provider<Context> contextProvider,
      Provider<HomeStockApi> apiProvider, Provider<AppDatabase> dbProvider,
      Provider<WidgetUpdater> widgetUpdaterProvider) {
    return new DatabaseModule_ProvideSyncManagerFactory(contextProvider, apiProvider, dbProvider, widgetUpdaterProvider);
  }

  public static SyncManager provideSyncManager(Context context, HomeStockApi api, AppDatabase db,
      WidgetUpdater widgetUpdater) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideSyncManager(context, api, db, widgetUpdater));
  }
}
