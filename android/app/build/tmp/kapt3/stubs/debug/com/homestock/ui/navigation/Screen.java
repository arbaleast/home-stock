package com.homestock.ui.navigation;

import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.Composable;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.vector.ImageVector;
import androidx.annotation.StringRes;
import androidx.navigation.NavHostController;
import androidx.navigation.NavType;
import com.homestock.R;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\n\u000f\u0010\u0011\u0012\u0013\u0014\u0015\u0016\u0017\u0018B!\b\u0004\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bR\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e\u0082\u0001\n\u0019\u001a\u001b\u001c\u001d\u001e\u001f !\"\u00a8\u0006#"}, d2 = {"Lcom/homestock/ui/navigation/Screen;", "", "titleResId", "", "route", "", "icon", "Landroidx/compose/ui/graphics/vector/ImageVector;", "(ILjava/lang/String;Landroidx/compose/ui/graphics/vector/ImageVector;)V", "getIcon", "()Landroidx/compose/ui/graphics/vector/ImageVector;", "getRoute", "()Ljava/lang/String;", "getTitleResId", "()I", "AddItem", "BatchImport", "Category", "Forecast", "History", "Inventory", "Scan", "Settings", "ShoppingList", "Stats", "Lcom/homestock/ui/navigation/Screen$AddItem;", "Lcom/homestock/ui/navigation/Screen$BatchImport;", "Lcom/homestock/ui/navigation/Screen$Category;", "Lcom/homestock/ui/navigation/Screen$Forecast;", "Lcom/homestock/ui/navigation/Screen$History;", "Lcom/homestock/ui/navigation/Screen$Inventory;", "Lcom/homestock/ui/navigation/Screen$Scan;", "Lcom/homestock/ui/navigation/Screen$Settings;", "Lcom/homestock/ui/navigation/Screen$ShoppingList;", "Lcom/homestock/ui/navigation/Screen$Stats;", "app_debug"})
public abstract class Screen {
    private final int titleResId = 0;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String route = null;
    @org.jetbrains.annotations.NotNull
    private final androidx.compose.ui.graphics.vector.ImageVector icon = null;
    
    private Screen(@androidx.annotation.StringRes
    int titleResId, java.lang.String route, androidx.compose.ui.graphics.vector.ImageVector icon) {
        super();
    }
    
    public final int getTitleResId() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getRoute() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final androidx.compose.ui.graphics.vector.ImageVector getIcon() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$AddItem;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class AddItem extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.AddItem INSTANCE = null;
        
        private AddItem() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$BatchImport;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class BatchImport extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.BatchImport INSTANCE = null;
        
        private BatchImport() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$Category;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class Category extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.Category INSTANCE = null;
        
        private Category() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$Forecast;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class Forecast extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.Forecast INSTANCE = null;
        
        private Forecast() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$History;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class History extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.History INSTANCE = null;
        
        private History() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$Inventory;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class Inventory extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.Inventory INSTANCE = null;
        
        private Inventory() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$Scan;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class Scan extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.Scan INSTANCE = null;
        
        private Scan() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$Settings;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class Settings extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.Settings INSTANCE = null;
        
        private Settings() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$ShoppingList;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class ShoppingList extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.ShoppingList INSTANCE = null;
        
        private ShoppingList() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/homestock/ui/navigation/Screen$Stats;", "Lcom/homestock/ui/navigation/Screen;", "()V", "app_debug"})
    public static final class Stats extends com.homestock.ui.navigation.Screen {
        @org.jetbrains.annotations.NotNull
        public static final com.homestock.ui.navigation.Screen.Stats INSTANCE = null;
        
        private Stats() {
        }
    }
}