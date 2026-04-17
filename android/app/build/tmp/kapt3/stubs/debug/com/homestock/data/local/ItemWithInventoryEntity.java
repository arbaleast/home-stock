package com.homestock.data.local;

import androidx.room.*;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0011\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ\t\u0010\u0013\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0014\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\u0015\u001a\u00020\u0007H\u00c6\u0003J\t\u0010\u0016\u001a\u00020\tH\u00c6\u0003J1\u0010\u0017\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\tH\u00c6\u0001J\u0013\u0010\u0018\u001a\u00020\t2\b\u0010\u0019\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001a\u001a\u00020\u001bH\u00d6\u0001J\t\u0010\u001c\u001a\u00020\u0007H\u00d6\u0001R\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\b\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012\u00a8\u0006\u001d"}, d2 = {"Lcom/homestock/data/local/ItemWithInventoryEntity;", "", "item", "Lcom/homestock/data/local/ItemEntity;", "quantity", "", "categoryName", "", "lowStock", "", "(Lcom/homestock/data/local/ItemEntity;DLjava/lang/String;Z)V", "getCategoryName", "()Ljava/lang/String;", "getItem", "()Lcom/homestock/data/local/ItemEntity;", "getLowStock", "()Z", "getQuantity", "()D", "component1", "component2", "component3", "component4", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
public final class ItemWithInventoryEntity {
    @androidx.room.Embedded
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.ItemEntity item = null;
    private final double quantity = 0.0;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String categoryName = null;
    private final boolean lowStock = false;
    
    public ItemWithInventoryEntity(@org.jetbrains.annotations.NotNull
    com.homestock.data.local.ItemEntity item, double quantity, @org.jetbrains.annotations.NotNull
    java.lang.String categoryName, boolean lowStock) {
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
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.data.local.ItemWithInventoryEntity copy(@org.jetbrains.annotations.NotNull
    com.homestock.data.local.ItemEntity item, double quantity, @org.jetbrains.annotations.NotNull
    java.lang.String categoryName, boolean lowStock) {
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