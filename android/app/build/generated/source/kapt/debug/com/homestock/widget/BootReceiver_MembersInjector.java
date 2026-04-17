package com.homestock.widget;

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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<WidgetUpdater> widgetUpdaterProvider;

  public BootReceiver_MembersInjector(Provider<WidgetUpdater> widgetUpdaterProvider) {
    this.widgetUpdaterProvider = widgetUpdaterProvider;
  }

  public static MembersInjector<BootReceiver> create(
      Provider<WidgetUpdater> widgetUpdaterProvider) {
    return new BootReceiver_MembersInjector(widgetUpdaterProvider);
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectWidgetUpdater(instance, widgetUpdaterProvider.get());
  }

  @InjectedFieldSignature("com.homestock.widget.BootReceiver.widgetUpdater")
  public static void injectWidgetUpdater(BootReceiver instance, WidgetUpdater widgetUpdater) {
    instance.widgetUpdater = widgetUpdater;
  }
}
