package com.homestock.ui.screens.batchimport;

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
public final class BatchImportViewModel_Factory implements Factory<BatchImportViewModel> {
  private final Provider<HomeStockRepository> repositoryProvider;

  public BatchImportViewModel_Factory(Provider<HomeStockRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public BatchImportViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static BatchImportViewModel_Factory create(
      Provider<HomeStockRepository> repositoryProvider) {
    return new BatchImportViewModel_Factory(repositoryProvider);
  }

  public static BatchImportViewModel newInstance(HomeStockRepository repository) {
    return new BatchImportViewModel(repository);
  }
}
