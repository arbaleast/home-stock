package com.homestock.di;

import android.content.Context;
import com.homestock.data.local.AppDatabase;
import com.homestock.widget.WidgetUpdater;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideWidgetUpdaterFactory implements Factory<WidgetUpdater> {
  private final Provider<Context> contextProvider;

  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideWidgetUpdaterFactory(Provider<Context> contextProvider,
      Provider<AppDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public WidgetUpdater get() {
    return provideWidgetUpdater(contextProvider.get(), dbProvider.get());
  }

  public static DatabaseModule_ProvideWidgetUpdaterFactory create(Provider<Context> contextProvider,
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideWidgetUpdaterFactory(contextProvider, dbProvider);
  }

  public static WidgetUpdater provideWidgetUpdater(Context context, AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideWidgetUpdater(context, db));
  }
}
