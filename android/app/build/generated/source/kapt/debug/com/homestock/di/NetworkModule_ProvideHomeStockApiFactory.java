package com.homestock.di;

import com.homestock.data.api.HomeStockApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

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
public final class NetworkModule_ProvideHomeStockApiFactory implements Factory<HomeStockApi> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideHomeStockApiFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public HomeStockApi get() {
    return provideHomeStockApi(retrofitProvider.get());
  }

  public static NetworkModule_ProvideHomeStockApiFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideHomeStockApiFactory(retrofitProvider);
  }

  public static HomeStockApi provideHomeStockApi(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideHomeStockApi(retrofit));
  }
}
