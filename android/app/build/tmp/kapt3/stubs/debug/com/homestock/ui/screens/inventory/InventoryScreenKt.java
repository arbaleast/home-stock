package com.homestock.ui.screens.inventory;

import androidx.compose.foundation.layout.*;
import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.font.FontWeight;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.ViewModel;
import com.homestock.R;
import com.homestock.data.local.ItemWithInventoryEntity;
import com.homestock.data.model.ItemWithInventory;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.StateFlow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000\u001c\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u001a\u0010\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\u0007\u001a\"\u0010\u0004\u001a\u00020\u00012\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00010\u00062\b\b\u0002\u0010\u0007\u001a\u00020\bH\u0007\u00a8\u0006\t"}, d2 = {"InventoryItemCard", "", "item", "Lcom/homestock/data/model/ItemWithInventory;", "InventoryScreen", "onNavigateToHistory", "Lkotlin/Function0;", "viewModel", "Lcom/homestock/ui/screens/inventory/InventoryViewModel;", "app_debug"})
public final class InventoryScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable
    public static final void InventoryScreen(@org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onNavigateToHistory, @org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.inventory.InventoryViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void InventoryItemCard(@org.jetbrains.annotations.NotNull
    com.homestock.data.model.ItemWithInventory item) {
    }
}