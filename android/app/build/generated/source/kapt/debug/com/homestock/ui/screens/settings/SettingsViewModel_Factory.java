package com.homestock.ui.screens.settings;

import com.homestock.data.UpdateService;
import com.homestock.data.repository.SettingsRepository;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<UpdateService> updateServiceProvider;

  public SettingsViewModel_Factory(Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<UpdateService> updateServiceProvider) {
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.updateServiceProvider = updateServiceProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsRepositoryProvider.get(), updateServiceProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<UpdateService> updateServiceProvider) {
    return new SettingsViewModel_Factory(settingsRepositoryProvider, updateServiceProvider);
  }

  public static SettingsViewModel newInstance(SettingsRepository settingsRepository,
      UpdateService updateService) {
    return new SettingsViewModel(settingsRepository, updateService);
  }
}
