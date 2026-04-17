package com.homestock.ui.screens.scan;

import com.homestock.data.repository.HomeStockRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ScanViewModel_Factory implements Factory<ScanViewModel> {
  private final Provider<HomeStockRepository> repositoryProvider;

  public ScanViewModel_Factory(Provider<HomeStockRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ScanViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ScanViewModel_Factory create(Provider<HomeStockRepository> repositoryProvider) {
    return new ScanViewModel_Factory(repositoryProvider);
  }

  public static ScanViewModel newInstance(HomeStockRepository repository) {
    return new ScanViewModel(repository);
  }
}
