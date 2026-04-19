package com.homestock.data.remote;

import com.homestock.data.api.HomeStockApi;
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
public final class RemoteDataSource_Factory implements Factory<RemoteDataSource> {
  private final Provider<HomeStockApi> apiProvider;

  public RemoteDataSource_Factory(Provider<HomeStockApi> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public RemoteDataSource get() {
    return newInstance(apiProvider.get());
  }

  public static RemoteDataSource_Factory create(Provider<HomeStockApi> apiProvider) {
    return new RemoteDataSource_Factory(apiProvider);
  }

  public static RemoteDataSource newInstance(HomeStockApi api) {
    return new RemoteDataSource(api);
  }
}
