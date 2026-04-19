package com.homestock.data;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class VersionChecker_Factory implements Factory<VersionChecker> {
  private final Provider<Context> contextProvider;

  public VersionChecker_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public VersionChecker get() {
    return newInstance(contextProvider.get());
  }

  public static VersionChecker_Factory create(Provider<Context> contextProvider) {
    return new VersionChecker_Factory(contextProvider);
  }

  public static VersionChecker newInstance(Context context) {
    return new VersionChecker(context);
  }
}
