package com.homestock;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.compose.ui.Modifier;
import com.homestock.data.UpdateService;
import com.homestock.data.repository.HomeStockRepository;
import com.homestock.data.repository.SettingsRepository;
import dagger.hilt.android.AndroidEntryPoint;
import kotlinx.coroutines.Dispatchers;
import java.util.Locale;
import javax.inject.Inject;

@dagger.hilt.android.AndroidEntryPoint
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0015\u001a\u00020\u0016H\u0002J\u0012\u0010\u0017\u001a\u00020\u00162\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0014R\u001e\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001e\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u001e\u0010\u000f\u001a\u00020\u00108\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014\u00a8\u0006\u001a"}, d2 = {"Lcom/homestock/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "homeStockRepository", "Lcom/homestock/data/repository/HomeStockRepository;", "getHomeStockRepository", "()Lcom/homestock/data/repository/HomeStockRepository;", "setHomeStockRepository", "(Lcom/homestock/data/repository/HomeStockRepository;)V", "settingsRepository", "Lcom/homestock/data/repository/SettingsRepository;", "getSettingsRepository", "()Lcom/homestock/data/repository/SettingsRepository;", "setSettingsRepository", "(Lcom/homestock/data/repository/SettingsRepository;)V", "updateService", "Lcom/homestock/data/UpdateService;", "getUpdateService", "()Lcom/homestock/data/UpdateService;", "setUpdateService", "(Lcom/homestock/data/UpdateService;)V", "applyLocale", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    @javax.inject.Inject
    public com.homestock.data.repository.SettingsRepository settingsRepository;
    @javax.inject.Inject
    public com.homestock.data.repository.HomeStockRepository homeStockRepository;
    @javax.inject.Inject
    public com.homestock.data.UpdateService updateService;
    
    public MainActivity() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.repository.SettingsRepository getSettingsRepository() {
        return null;
    }
    
    public final void setSettingsRepository(@org.jetbrains.annotations.NotNull
    com.homestock.data.repository.SettingsRepository p0) {
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.repository.HomeStockRepository getHomeStockRepository() {
        return null;
    }
    
    public final void setHomeStockRepository(@org.jetbrains.annotations.NotNull
    com.homestock.data.repository.HomeStockRepository p0) {
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.UpdateService getUpdateService() {
        return null;
    }
    
    public final void setUpdateService(@org.jetbrains.annotations.NotNull
    com.homestock.data.UpdateService p0) {
    }
    
    @java.lang.Override
    protected void onCreate(@org.jetbrains.annotations.Nullable
    android.os.Bundle savedInstanceState) {
    }
    
    private final void applyLocale() {
    }
}