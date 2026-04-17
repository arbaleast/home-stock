package com.homestock.ui.screens.additem;

import android.Manifest;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.compose.foundation.layout.*;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;
import com.google.accompanist.permissions.ExperimentalPermissionsApi;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.homestock.R;
import com.homestock.data.model.BatchImportRequest;
import com.homestock.data.model.BatchItem;
import com.homestock.data.model.Category;
import com.homestock.data.model.CreateItemRequest;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\b\b\u0007\u0018\u00002\u00020\u0001:\u0001/B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\u000e\u001a\u00020\u000fJ\b\u0010\u0010\u001a\u00020\u000fH\u0002J\u000e\u0010\u0011\u001a\u00020\u000f2\u0006\u0010\u0012\u001a\u00020\u0013J\u0016\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u00152\u0006\u0010\u0017\u001a\u00020\u0013H\u0002J\u0006\u0010\u0018\u001a\u00020\u000fJ\u000e\u0010\u0019\u001a\u00020\u000f2\u0006\u0010\u001a\u001a\u00020\tJ\u0006\u0010\u001b\u001a\u00020\u000fJ\u0006\u0010\u001c\u001a\u00020\u000fJ\u0006\u0010\u001d\u001a\u00020\u000fJ\u0006\u0010\u001e\u001a\u00020\u000fJ\u000e\u0010\u001f\u001a\u00020\u000f2\u0006\u0010\u0012\u001a\u00020\u0013J\u000e\u0010 \u001a\u00020\u000f2\u0006\u0010\u0017\u001a\u00020\u0013J\u000e\u0010!\u001a\u00020\u000f2\u0006\u0010\"\u001a\u00020\u0013J\u000e\u0010#\u001a\u00020\u000f2\u0006\u0010$\u001a\u00020%J\u000e\u0010&\u001a\u00020\u000f2\u0006\u0010\'\u001a\u00020(J\u000e\u0010)\u001a\u00020\u000f2\u0006\u0010*\u001a\u00020\u0013J\u000e\u0010+\u001a\u00020\u000f2\u0006\u0010,\u001a\u00020(J\u000e\u0010-\u001a\u00020\u000f2\u0006\u0010.\u001a\u00020\u0013R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00070\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r\u00a8\u00060"}, d2 = {"Lcom/homestock/ui/screens/additem/AddItemViewModel;", "Landroidx/lifecycle/ViewModel;", "repository", "Lcom/homestock/data/repository/HomeStockRepository;", "(Lcom/homestock/data/repository/HomeStockRepository;)V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/homestock/ui/screens/additem/AddItemUiState;", "preFillData", "Lcom/homestock/ui/screens/additem/AddItemViewModel$PreFillData;", "uiState", "Lkotlinx/coroutines/flow/StateFlow;", "getUiState", "()Lkotlinx/coroutines/flow/StateFlow;", "init", "", "loadCategories", "onBarcodeScanned", "barcode", "", "parseBatchItems", "", "Lcom/homestock/data/model/BatchItem;", "json", "resetSuccess", "setPreFill", "data", "submit", "submitBatchImport", "toggleBatchImport", "toggleScanner", "updateBarcode", "updateBatchJson", "updateBrand", "brand", "updateCategoryId", "id", "", "updateExpiryDays", "expiryDays", "", "updateName", "name", "updateThreshold", "threshold", "updateUnit", "unit", "PreFillData", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel
public final class AddItemViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.repository.HomeStockRepository repository = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.MutableStateFlow<com.homestock.ui.screens.additem.AddItemUiState> _uiState = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.StateFlow<com.homestock.ui.screens.additem.AddItemUiState> uiState = null;
    @org.jetbrains.annotations.Nullable
    private com.homestock.ui.screens.additem.AddItemViewModel.PreFillData preFillData;
    
    @javax.inject.Inject
    public AddItemViewModel(@org.jetbrains.annotations.NotNull
    com.homestock.data.repository.HomeStockRepository repository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.StateFlow<com.homestock.ui.screens.additem.AddItemUiState> getUiState() {
        return null;
    }
    
    public final void setPreFill(@org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.additem.AddItemViewModel.PreFillData data) {
    }
    
    public final void init() {
    }
    
    private final void loadCategories() {
    }
    
    public final void updateBarcode(@org.jetbrains.annotations.NotNull
    java.lang.String barcode) {
    }
    
    public final void updateName(@org.jetbrains.annotations.NotNull
    java.lang.String name) {
    }
    
    public final void updateBrand(@org.jetbrains.annotations.NotNull
    java.lang.String brand) {
    }
    
    public final void updateCategoryId(long id) {
    }
    
    public final void updateUnit(@org.jetbrains.annotations.NotNull
    java.lang.String unit) {
    }
    
    public final void updateThreshold(int threshold) {
    }
    
    public final void updateExpiryDays(int expiryDays) {
    }
    
    public final void toggleScanner() {
    }
    
    public final void toggleBatchImport() {
    }
    
    public final void updateBatchJson(@org.jetbrains.annotations.NotNull
    java.lang.String json) {
    }
    
    public final void submitBatchImport() {
    }
    
    private final java.util.List<com.homestock.data.model.BatchItem> parseBatchItems(java.lang.String json) {
        return null;
    }
    
    public final void onBarcodeScanned(@org.jetbrains.annotations.NotNull
    java.lang.String barcode) {
    }
    
    public final void submit() {
    }
    
    public final void resetSuccess() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0011\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ\t\u0010\u0013\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0014\u001a\u00020\u0003H\u00c6\u0003J\u000b\u0010\u0015\u001a\u0004\u0018\u00010\u0003H\u00c6\u0003J\t\u0010\u0016\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0017\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0018\u001a\u00020\tH\u00c6\u0003JG\u0010\u0019\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\tH\u00c6\u0001J\u0013\u0010\u001a\u001a\u00020\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001d\u001a\u00020\tH\u00d6\u0001J\t\u0010\u001e\u001a\u00020\u0003H\u00d6\u0001R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0013\u0010\u0005\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\fR\u0011\u0010\b\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\fR\u0011\u0010\u0007\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\f\u00a8\u0006\u001f"}, d2 = {"Lcom/homestock/ui/screens/additem/AddItemViewModel$PreFillData;", "", "barcode", "", "name", "brand", "category", "unit", "expiryDays", "", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V", "getBarcode", "()Ljava/lang/String;", "getBrand", "getCategory", "getExpiryDays", "()I", "getName", "getUnit", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "toString", "app_debug"})
    public static final class PreFillData {
        @org.jetbrains.annotations.NotNull
        private final java.lang.String barcode = null;
        @org.jetbrains.annotations.NotNull
        private final java.lang.String name = null;
        @org.jetbrains.annotations.Nullable
        private final java.lang.String brand = null;
        @org.jetbrains.annotations.NotNull
        private final java.lang.String category = null;
        @org.jetbrains.annotations.NotNull
        private final java.lang.String unit = null;
        private final int expiryDays = 0;
        
        public PreFillData(@org.jetbrains.annotations.NotNull
        java.lang.String barcode, @org.jetbrains.annotations.NotNull
        java.lang.String name, @org.jetbrains.annotations.Nullable
        java.lang.String brand, @org.jetbrains.annotations.NotNull
        java.lang.String category, @org.jetbrains.annotations.NotNull
        java.lang.String unit, int expiryDays) {
            super();
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String getBarcode() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String getName() {
            return null;
        }
        
        @org.jetbrains.annotations.Nullable
        public final java.lang.String getBrand() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String getCategory() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String getUnit() {
            return null;
        }
        
        public final int getExpiryDays() {
            return 0;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String component1() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String component2() {
            return null;
        }
        
        @org.jetbrains.annotations.Nullable
        public final java.lang.String component3() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String component4() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull
        public final java.lang.String component5() {
            return null;
        }
        
        public final int component6() {
            return 0;
        }
        
        @org.jetbrains.annotations.NotNull
        public final com.homestock.ui.screens.additem.AddItemViewModel.PreFillData copy(@org.jetbrains.annotations.NotNull
        java.lang.String barcode, @org.jetbrains.annotations.NotNull
        java.lang.String name, @org.jetbrains.annotations.Nullable
        java.lang.String brand, @org.jetbrains.annotations.NotNull
        java.lang.String category, @org.jetbrains.annotations.NotNull
        java.lang.String unit, int expiryDays) {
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
}