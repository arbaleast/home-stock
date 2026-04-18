package com.homestock;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.compose.ui.Modifier;
import com.homestock.data.repository.HomeStockRepository;
import com.homestock.data.repository.SettingsRepository;
import dagger.hilt.android.AndroidEntryPoint;
import kotlinx.coroutines.Dispatchers;
import java.util.Locale;
import javax.inject.Inject;

@dagger.hilt.android.AndroidEntryPoint
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u000f\u001a\u00020\u0010H\u0002J\u0012\u0010\u0011\u001a\u00020\u00102\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0014R\u001e\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001e\u0010\t\u001a\u00020\n8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000e\u00a8\u0006\u0014"}, d2 = {"Lcom/homestock/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "homeStockRepository", "Lcom/homestock/data/repository/HomeStockRepository;", "getHomeStockRepository", "()Lcom/homestock/data/repository/HomeStockRepository;", "setHomeStockRepository", "(Lcom/homestock/data/repository/HomeStockRepository;)V", "settingsRepository", "Lcom/homestock/data/repository/SettingsRepository;", "getSettingsRepository", "()Lcom/homestock/data/repository/SettingsRepository;", "setSettingsRepository", "(Lcom/homestock/data/repository/SettingsRepository;)V", "applyLocale", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    @javax.inject.Inject
    public com.homestock.data.repository.SettingsRepository settingsRepository;
    @javax.inject.Inject
    public com.homestock.data.repository.HomeStockRepository homeStockRepository;
    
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
    
    @java.lang.Override
    protected void onCreate(@org.jetbrains.annotations.Nullable
    android.os.Bundle savedInstanceState) {
    }
    
    private final void applyLocale() {
    }
}