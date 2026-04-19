package com.homestock.data.local;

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
public final class LocalDataSource_Factory implements Factory<LocalDataSource> {
  private final Provider<AppDatabase> dbProvider;

  public LocalDataSource_Factory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public LocalDataSource get() {
    return newInstance(dbProvider.get());
  }

  public static LocalDataSource_Factory create(Provider<AppDatabase> dbProvider) {
    return new LocalDataSource_Factory(dbProvider);
  }

  public static LocalDataSource newInstance(AppDatabase db) {
    return new LocalDataSource(db);
  }
}
