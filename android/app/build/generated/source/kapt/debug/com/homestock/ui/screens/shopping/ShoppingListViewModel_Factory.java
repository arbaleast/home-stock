package com.homestock.ui.screens.shopping;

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
public final class ShoppingListViewModel_Factory implements Factory<ShoppingListViewModel> {
  private final Provider<HomeStockRepository> repositoryProvider;

  public ShoppingListViewModel_Factory(Provider<HomeStockRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ShoppingListViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ShoppingListViewModel_Factory create(
      Provider<HomeStockRepository> repositoryProvider) {
    return new ShoppingListViewModel_Factory(repositoryProvider);
  }

  public static ShoppingListViewModel newInstance(HomeStockRepository repository) {
    return new ShoppingListViewModel(repository);
  }
}
