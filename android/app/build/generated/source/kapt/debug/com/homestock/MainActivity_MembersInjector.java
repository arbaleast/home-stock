package com.homestock;

import com.homestock.data.UpdateService;
import com.homestock.data.repository.HomeStockRepository;
import com.homestock.data.repository.SettingsRepository;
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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<HomeStockRepository> homeStockRepositoryProvider;

  private final Provider<UpdateService> updateServiceProvider;

  public MainActivity_MembersInjector(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<HomeStockRepository> homeStockRepositoryProvider,
      Provider<UpdateService> updateServiceProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.homeStockRepositoryProvider = homeStockRepositoryProvider;
    this.updateServiceProvider = updateServiceProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<HomeStockRepository> homeStockRepositoryProvider,
      Provider<UpdateService> updateServiceProvider) {
    return new MainActivity_MembersInjector(settingsRepositoryProvider, homeStockRepositoryProvider, updateServiceProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectSettingsRepository(instance, settingsRepositoryProvider.get());
    injectHomeStockRepository(instance, homeStockRepositoryProvider.get());
    injectUpdateService(instance, updateServiceProvider.get());
  }

  @InjectedFieldSignature("com.homestock.MainActivity.settingsRepository")
  public static void injectSettingsRepository(MainActivity instance,
      SettingsRepository settingsRepository) {
    instance.settingsRepository = settingsRepository;
  }

  @InjectedFieldSignature("com.homestock.MainActivity.homeStockRepository")
  public static void injectHomeStockRepository(MainActivity instance,
      HomeStockRepository homeStockRepository) {
    instance.homeStockRepository = homeStockRepository;
  }

  @InjectedFieldSignature("com.homestock.MainActivity.updateService")
  public static void injectUpdateService(MainActivity instance, UpdateService updateService) {
    instance.updateService = updateService;
  }
}
