package com.homestock.data.local;

import androidx.room.*;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0014\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b\u00a2\u0006\u0002\u0010\fJ\t\u0010\u0017\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0018\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\u0019\u001a\u00020\u0007H\u00c6\u0003J\t\u0010\u001a\u001a\u00020\tH\u00c6\u0003J\t\u0010\u001b\u001a\u00020\u000bH\u00c6\u0003J;\u0010\u001c\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u000bH\u00c6\u0001J\u0013\u0010\u001d\u001a\u00020\t2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001f\u001a\u00020 H\u00d6\u0001J\t\u0010!\u001a\u00020\u0007H\u00d6\u0001R\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\n\u001a\u00020\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\b\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016\u00a8\u0006\""}, d2 = {"Lcom/homestock/data/local/ItemWithInventoryEntity;", "", "item", "Lcom/homestock/data/local/ItemEntity;", "quantity", "", "categoryName", "", "lowStock", "", "inventoryVersion", "", "(Lcom/homestock/data/local/ItemEntity;DLjava/lang/String;ZJ)V", "getCategoryName", "()Ljava/lang/String;", "getInventoryVersion", "()J", "getItem", "()Lcom/homestock/data/local/ItemEntity;", "getLowStock", "()Z", "getQuantity", "()D", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
public final class ItemWithInventoryEntity {
    @androidx.room.Embedded
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.ItemEntity item = null;
    private final double quantity = 0.0;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String categoryName = null;
    private final boolean lowStock = false;
    private final long inventoryVersion = 0L;
    
    public ItemWithInventoryEntity(@org.jetbrains.annotations.NotNull
    com.homestock.data.local.ItemEntity item, double quantity, @org.jetbrains.annotations.NotNull
    java.lang.String categoryName, boolean lowStock, long inventoryVersion) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.local.ItemEntity getItem() {
        return null;
    }
    
    public final double getQuantity() {
        return 0.0;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getCategoryName() {
        return null;
    }
    
    public final boolean getLowStock() {
        return false;
    }
    
    public final long getInventoryVersion() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.local.ItemEntity component1() {
        return null;
    }
    
    public final double component2() {
        return 0.0;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component3() {
        return null;
    }
    
    public final boolean component4() {
        return false;
    }
    
    public final long component5() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.local.ItemWithInventoryEntity copy(@org.jetbrains.annotations.NotNull
    com.homestock.data.local.ItemEntity item, double quantity, @org.jetbrains.annotations.NotNull
    java.lang.String categoryName, boolean lowStock, long inventoryVersion) {
        return null;
    }
    
    @java.lang.Override
    public boolean equals(@org.jetbrains.annotations.Nullable
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override
    @org.jetbrains.annotations.NotNull
    public java.lang.String toString() {
        return null;
    }
}