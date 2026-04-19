package com.homestock.data;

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
public final class UpdateService_Factory implements Factory<UpdateService> {
  private final Provider<VersionChecker> versionCheckerProvider;

  private final Provider<HomeStockApi> apiProvider;

  public UpdateService_Factory(Provider<VersionChecker> versionCheckerProvider,
      Provider<HomeStockApi> apiProvider) {
    this.versionCheckerProvider = versionCheckerProvider;
    this.apiProvider = apiProvider;
  }

  @Override
  public UpdateService get() {
    return newInstance(versionCheckerProvider.get(), apiProvider.get());
  }

  public static UpdateService_Factory create(Provider<VersionChecker> versionCheckerProvider,
      Provider<HomeStockApi> apiProvider) {
    return new UpdateService_Factory(versionCheckerProvider, apiProvider);
  }

  public static UpdateService newInstance(VersionChecker versionChecker, HomeStockApi api) {
    return new UpdateService(versionChecker, api);
  }
}
