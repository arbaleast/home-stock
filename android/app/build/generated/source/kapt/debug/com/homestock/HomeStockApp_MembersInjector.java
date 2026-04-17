package com.homestock;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class HomeStockApp_MembersInjector implements MembersInjector<HomeStockApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public HomeStockApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<HomeStockApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new HomeStockApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(HomeStockApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.homestock.HomeStockApp.workerFactory")
  public static void injectWorkerFactory(HomeStockApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
