package com.homestock.ui.screens.scan;

import android.Manifest;
import android.annotation.SuppressLint;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.compose.foundation.layout.*;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.material.icons.Icons;
import androidx.compose.material.icons.filled.*;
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
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.homestock.data.model.Item;
import com.homestock.data.model.ProductLookupResult;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000l\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u001a6\u0010\u0004\u001a\u00020\u00052\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00050\u00072\u0018\u0010\b\u001a\u0014\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\t\u0012\u0004\u0012\u00020\u00050\u0007H\u0007\u001a8\u0010\u000b\u001a\u00020\u00052\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\n0\t2\u0012\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00050\u00072\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00050\u000fH\u0007\u001aF\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u00122\u0012\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u00050\u00072\u0012\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u00050\u00072\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00050\u000fH\u0007\u001a\u00b4\u0001\u0010\u0016\u001a\u00020\u00052\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u008f\u0001\b\u0002\u0010\u0019\u001a\u0088\u0001\u0012\u0013\u0012\u00110\u0002\u00a2\u0006\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\b(\u001d\u0012\u0013\u0012\u00110\u0002\u00a2\u0006\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\b(\u001c\u0012\u0015\u0012\u0013\u0018\u00010\u0002\u00a2\u0006\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\b(\u001e\u0012\u0013\u0012\u00110\u0002\u00a2\u0006\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\b(\u001f\u0012\u0013\u0012\u00110\u0002\u00a2\u0006\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\b( \u0012\u0013\u0012\u00110\u0014\u00a2\u0006\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\b(!\u0012\u0004\u0012\u00020\u00050\u001a2\u000e\b\u0002\u0010\"\u001a\b\u0012\u0004\u0012\u00020\u00050\u000fH\u0007\u001a,\u0010#\u001a\u00020\u00052\u0006\u0010$\u001a\u00020%2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u000f2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00050\u000fH\u0007\u001a\u0010\u0010&\u001a\u00020\u00142\u0006\u0010\u001f\u001a\u00020\u0002H\u0002\u001a\u0010\u0010\'\u001a\u00020\u00022\u0006\u0010\u001f\u001a\u00020\u0002H\u0002\u001aN\u0010(\u001a\u00020\u00052\u0006\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020,2\u0006\u0010-\u001a\u00020.2\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00050\u00072\u0018\u0010\b\u001a\u0014\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\t\u0012\u0004\u0012\u00020\u00050\u0007H\u0003\u001a\u0010\u0010/\u001a\u00020\n2\u0006\u00100\u001a\u00020\u0002H\u0002\"\u001a\u0010\u0000\u001a\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u00061"}, d2 = {"labelCategoryMap", "", "", "Lcom/homestock/ui/screens/scan/LabelInfo;", "CameraPreview", "", "onBarcodeDetected", "Lkotlin/Function1;", "onImageLabelsDetected", "", "Lcom/homestock/ui/screens/scan/ImageLabelResult;", "ImageLabelResultContent", "labels", "onConfirm", "onDismiss", "Lkotlin/Function0;", "ScanResultContent", "uiState", "Lcom/homestock/ui/screens/scan/ScanUiState;", "onAdd", "", "onConsume", "ScanScreen", "viewModel", "Lcom/homestock/ui/screens/scan/ScanViewModel;", "onNavigateToAddItem", "Lkotlin/Function6;", "Lkotlin/ParameterName;", "name", "barcode", "brand", "category", "unit", "expiryDays", "onNavigateToOcr", "ScanSuggestionContent", "product", "Lcom/homestock/data/model/ProductLookupResult;", "guessExpiryDays", "guessUnit", "processImage", "imageProxy", "Landroidx/camera/core/ImageProxy;", "barcodeScanner", "Lcom/google/mlkit/vision/barcode/BarcodeScanner;", "imageLabeler", "Lcom/google/mlkit/vision/label/ImageLabeler;", "translateLabel", "label", "app_debug"})
public final class ScanScreenKt {
    @org.jetbrains.annotations.NotNull
    private static final java.util.Map<java.lang.String, com.homestock.ui.screens.scan.LabelInfo> labelCategoryMap = null;
    
    private static final com.homestock.ui.screens.scan.ImageLabelResult translateLabel(java.lang.String label) {
        return null;
    }
    
    private static final java.lang.String guessUnit(java.lang.String category) {
        return null;
    }
    
    private static final int guessExpiryDays(java.lang.String category) {
        return 0;
    }
    
    @kotlin.OptIn(markerClass = {com.google.accompanist.permissions.ExperimentalPermissionsApi.class, androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable
    public static final void ScanScreen(@org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.scan.ScanViewModel viewModel, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function6<? super java.lang.String, ? super java.lang.String, ? super java.lang.String, ? super java.lang.String, ? super java.lang.String, ? super java.lang.Integer, kotlin.Unit> onNavigateToAddItem, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onNavigateToOcr) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void CameraPreview(@org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onBarcodeDetected, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super java.util.List<com.homestock.ui.screens.scan.ImageLabelResult>, kotlin.Unit> onImageLabelsDetected) {
    }
    
    @androidx.annotation.OptIn(markerClass = {androidx.camera.core.ExperimentalGetImage.class})
    private static final void processImage(androidx.camera.core.ImageProxy imageProxy, com.google.mlkit.vision.barcode.BarcodeScanner barcodeScanner, com.google.mlkit.vision.label.ImageLabeler imageLabeler, kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onBarcodeDetected, kotlin.jvm.functions.Function1<? super java.util.List<com.homestock.ui.screens.scan.ImageLabelResult>, kotlin.Unit> onImageLabelsDetected) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void ScanResultContent(@org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.scan.ScanUiState uiState, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super java.lang.Integer, kotlin.Unit> onAdd, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super java.lang.Integer, kotlin.Unit> onConsume, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onDismiss) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void ScanSuggestionContent(@org.jetbrains.annotations.NotNull
    com.homestock.data.model.ProductLookupResult product, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onConfirm, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onDismiss) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void ImageLabelResultContent(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.ui.screens.scan.ImageLabelResult> labels, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super com.homestock.ui.screens.scan.ImageLabelResult, kotlin.Unit> onConfirm, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onDismiss) {
    }
}