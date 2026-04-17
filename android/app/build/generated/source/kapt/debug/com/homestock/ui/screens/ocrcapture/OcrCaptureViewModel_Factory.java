package com.homestock.ui.screens.ocrcapture;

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
public final class OcrCaptureViewModel_Factory implements Factory<OcrCaptureViewModel> {
  private final Provider<HomeStockRepository> repositoryProvider;

  public OcrCaptureViewModel_Factory(Provider<HomeStockRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public OcrCaptureViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static OcrCaptureViewModel_Factory create(
      Provider<HomeStockRepository> repositoryProvider) {
    return new OcrCaptureViewModel_Factory(repositoryProvider);
  }

  public static OcrCaptureViewModel newInstance(HomeStockRepository repository) {
    return new OcrCaptureViewModel(repository);
  }
}
