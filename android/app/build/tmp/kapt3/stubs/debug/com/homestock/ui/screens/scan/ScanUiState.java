package com.homestock.ui.screens.scan;

import android.Manifest;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.Image;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.compose.foundation.layout.*;
import androidx.compose.foundation.lazy.grid.GridCells;
import androidx.compose.material.icons.Icons;
import androidx.compose.material.icons.filled.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.vector.ImageVector;
import androidx.compose.ui.text.style.TextAlign;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;
import com.google.accompanist.permissions.ExperimentalPermissionsApi;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.homestock.data.model.Item;
import com.homestock.data.model.ProductLookupResult;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b$\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0087\u0001\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u000b\u001a\u00020\t\u0012\b\b\u0002\u0010\f\u001a\u00020\u0003\u0012\b\b\u0002\u0010\r\u001a\u00020\t\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u000f\u0012\b\b\u0002\u0010\u0010\u001a\u00020\t\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u000f\u00a2\u0006\u0002\u0010\u0013J\u000b\u0010$\u001a\u0004\u0018\u00010\u0003H\u00c6\u0003J\t\u0010%\u001a\u00020\tH\u00c6\u0003J\t\u0010&\u001a\u00020\u0003H\u00c6\u0003J\u000b\u0010\'\u001a\u0004\u0018\u00010\u000fH\u00c6\u0003J\u000b\u0010(\u001a\u0004\u0018\u00010\u0005H\u00c6\u0003J\t\u0010)\u001a\u00020\u0007H\u00c6\u0003J\t\u0010*\u001a\u00020\tH\u00c6\u0003J\u000b\u0010+\u001a\u0004\u0018\u00010\u0003H\u00c6\u0003J\t\u0010,\u001a\u00020\tH\u00c6\u0003J\t\u0010-\u001a\u00020\u0003H\u00c6\u0003J\t\u0010.\u001a\u00020\tH\u00c6\u0003J\u000b\u0010/\u001a\u0004\u0018\u00010\u000fH\u00c6\u0003J\u008b\u0001\u00100\u001a\u00020\u00002\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u000b\u001a\u00020\t2\b\b\u0002\u0010\f\u001a\u00020\u00032\b\b\u0002\u0010\r\u001a\u00020\t2\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\b\b\u0002\u0010\u0010\u001a\u00020\t2\b\b\u0002\u0010\u0011\u001a\u00020\u00032\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u000fH\u00c6\u0001J\u0013\u00101\u001a\u00020\t2\b\u00102\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u00103\u001a\u000204H\u00d6\u0001J\t\u00105\u001a\u00020\u0003H\u00d6\u0001R\u0011\u0010\u000b\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0013\u0010\n\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\b\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0015R\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\f\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0019R\u0013\u0010\u0012\u001a\u0004\u0018\u00010\u000f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u0011\u0010\u0011\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u0019R\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b \u0010\u0019R\u0011\u0010\r\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0015R\u0011\u0010\u0010\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u0015R\u0013\u0010\u000e\u001a\u0004\u0018\u00010\u000f\u00a2\u0006\b\n\u0000\u001a\u0004\b#\u0010\u001e\u00a8\u00066"}, d2 = {"Lcom/homestock/ui/screens/scan/ScanUiState;", "", "scannedBarcode", "", "item", "Lcom/homestock/data/model/Item;", "currentQty", "", "isLoading", "", "error", "addSuccess", "lastAction", "showBottomSheet", "suggestedProduct", "Lcom/homestock/data/model/ProductLookupResult;", "showCategoryPicker", "recognizedText", "pendingNavigateToAdd", "(Ljava/lang/String;Lcom/homestock/data/model/Item;DZLjava/lang/String;ZLjava/lang/String;ZLcom/homestock/data/model/ProductLookupResult;ZLjava/lang/String;Lcom/homestock/data/model/ProductLookupResult;)V", "getAddSuccess", "()Z", "getCurrentQty", "()D", "getError", "()Ljava/lang/String;", "getItem", "()Lcom/homestock/data/model/Item;", "getLastAction", "getPendingNavigateToAdd", "()Lcom/homestock/data/model/ProductLookupResult;", "getRecognizedText", "getScannedBarcode", "getShowBottomSheet", "getShowCategoryPicker", "getSuggestedProduct", "component1", "component10", "component11", "component12", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
public final class ScanUiState {
    @org.jetbrains.annotations.Nullable
    private final java.lang.String scannedBarcode = null;
    @org.jetbrains.annotations.Nullable
    private final com.homestock.data.model.Item item = null;
    private final double currentQty = 0.0;
    private final boolean isLoading = false;
    @org.jetbrains.annotations.Nullable
    private final java.lang.String error = null;
    private final boolean addSuccess = false;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String lastAction = null;
    private final boolean showBottomSheet = false;
    @org.jetbrains.annotations.Nullable
    private final com.homestock.data.model.ProductLookupResult suggestedProduct = null;
    private final boolean showCategoryPicker = false;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String recognizedText = null;
    @org.jetbrains.annotations.Nullable
    private final com.homestock.data.model.ProductLookupResult pendingNavigateToAdd = null;
    
    public ScanUiState(@org.jetbrains.annotations.Nullable
    java.lang.String scannedBarcode, @org.jetbrains.annotations.Nullable
    com.homestock.data.model.Item item, double currentQty, boolean isLoading, @org.jetbrains.annotations.Nullable
    java.lang.String error, boolean addSuccess, @org.jetbrains.annotations.NotNull
    java.lang.String lastAction, boolean showBottomSheet, @org.jetbrains.annotations.Nullable
    com.homestock.data.model.ProductLookupResult suggestedProduct, boolean showCategoryPicker, @org.jetbrains.annotations.NotNull
    java.lang.String recognizedText, @org.jetbrains.annotations.Nullable
    com.homestock.data.model.ProductLookupResult pendingNavigateToAdd) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String getScannedBarcode() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.data.model.Item getItem() {
        return null;
    }
    
    public final double getCurrentQty() {
        return 0.0;
    }
    
    public final boolean isLoading() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String getError() {
        return null;
    }
    
    public final boolean getAddSuccess() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getLastAction() {
        return null;
    }
    
    public final boolean getShowBottomSheet() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.data.model.ProductLookupResult getSuggestedProduct() {
        return null;
    }
    
    public final boolean getShowCategoryPicker() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getRecognizedText() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.data.model.ProductLookupResult getPendingNavigateToAdd() {
        return null;
    }
    
    public ScanUiState() {
        super();
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String component1() {
        return null;
    }
    
    public final boolean component10() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component11() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.data.model.ProductLookupResult component12() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.data.model.Item component2() {
        return null;
    }
    
    public final double component3() {
        return 0.0;
    }
    
    public final boolean component4() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String component5() {
        return null;
    }
    
    public final boolean component6() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component7() {
        return null;
    }
    
    public final boolean component8() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.data.model.ProductLookupResult component9() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.ui.screens.scan.ScanUiState copy(@org.jetbrains.annotations.Nullable
    java.lang.String scannedBarcode, @org.jetbrains.annotations.Nullable
    com.homestock.data.model.Item item, double currentQty, boolean isLoading, @org.jetbrains.annotations.Nullable
    java.lang.String error, boolean addSuccess, @org.jetbrains.annotations.NotNull
    java.lang.String lastAction, boolean showBottomSheet, @org.jetbrains.annotations.Nullable
    com.homestock.data.model.ProductLookupResult suggestedProduct, boolean showCategoryPicker, @org.jetbrains.annotations.NotNull
    java.lang.String recognizedText, @org.jetbrains.annotations.Nullable
    com.homestock.data.model.ProductLookupResult pendingNavigateToAdd) {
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