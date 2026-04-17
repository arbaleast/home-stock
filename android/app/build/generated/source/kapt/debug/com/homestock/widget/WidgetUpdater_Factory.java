package com.homestock.widget;

import android.content.Context;
import com.homestock.data.local.AppDatabase;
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
public final class WidgetUpdater_Factory implements Factory<WidgetUpdater> {
  private final Provider<Context> contextProvider;

  private final Provider<AppDatabase> dbProvider;

  public WidgetUpdater_Factory(Provider<Context> contextProvider,
      Provider<AppDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public WidgetUpdater get() {
    return newInstance(contextProvider.get(), dbProvider.get());
  }

  public static WidgetUpdater_Factory create(Provider<Context> contextProvider,
      Provider<AppDatabase> dbProvider) {
    return new WidgetUpdater_Factory(contextProvider, dbProvider);
  }

  public static WidgetUpdater newInstance(Context context, AppDatabase db) {
    return new WidgetUpdater(context, db);
  }
}
