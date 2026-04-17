package com.homestock.notification;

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
public final class NotificationHelper_Factory implements Factory<NotificationHelper> {
  private final Provider<Context> ctxProvider;

  public NotificationHelper_Factory(Provider<Context> ctxProvider) {
    this.ctxProvider = ctxProvider;
  }

  @Override
  public NotificationHelper get() {
    return newInstance(ctxProvider.get());
  }

  public static NotificationHelper_Factory create(Provider<Context> ctxProvider) {
    return new NotificationHelper_Factory(ctxProvider);
  }

  public static NotificationHelper newInstance(Context ctx) {
    return new NotificationHelper(ctx);
  }
}
