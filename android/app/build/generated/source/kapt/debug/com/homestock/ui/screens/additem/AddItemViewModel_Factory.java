package com.homestock.ui.screens.additem;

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
public final class AddItemViewModel_Factory implements Factory<AddItemViewModel> {
  private final Provider<HomeStockRepository> repositoryProvider;

  public AddItemViewModel_Factory(Provider<HomeStockRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AddItemViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static AddItemViewModel_Factory create(Provider<HomeStockRepository> repositoryProvider) {
    return new AddItemViewModel_Factory(repositoryProvider);
  }

  public static AddItemViewModel newInstance(HomeStockRepository repository) {
    return new AddItemViewModel(repository);
  }
}
