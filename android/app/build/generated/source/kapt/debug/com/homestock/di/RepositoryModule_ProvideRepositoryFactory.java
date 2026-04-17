package com.homestock.di;

import com.homestock.data.repository.HomeStockRepository;
import com.homestock.data.sync.SyncManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class RepositoryModule_ProvideRepositoryFactory implements Factory<HomeStockRepository> {
  private final Provider<SyncManager> syncManagerProvider;

  public RepositoryModule_ProvideRepositoryFactory(Provider<SyncManager> syncManagerProvider) {
    this.syncManagerProvider = syncManagerProvider;
  }

  @Override
  public HomeStockRepository get() {
    return provideRepository(syncManagerProvider.get());
  }

  public static RepositoryModule_ProvideRepositoryFactory create(
      Provider<SyncManager> syncManagerProvider) {
    return new RepositoryModule_ProvideRepositoryFactory(syncManagerProvider);
  }

  public static HomeStockRepository provideRepository(SyncManager syncManager) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideRepository(syncManager));
  }
}
