package com.homestock.data.repository;

import com.homestock.data.sync.SyncManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class HomeStockRepository_Factory implements Factory<HomeStockRepository> {
  private final Provider<SyncManager> syncManagerProvider;

  public HomeStockRepository_Factory(Provider<SyncManager> syncManagerProvider) {
    this.syncManagerProvider = syncManagerProvider;
  }

  @Override
  public HomeStockRepository get() {
    return newInstance(syncManagerProvider.get());
  }

  public static HomeStockRepository_Factory create(Provider<SyncManager> syncManagerProvider) {
    return new HomeStockRepository_Factory(syncManagerProvider);
  }

  public static HomeStockRepository newInstance(SyncManager syncManager) {
    return new HomeStockRepository(syncManager);
  }
}
