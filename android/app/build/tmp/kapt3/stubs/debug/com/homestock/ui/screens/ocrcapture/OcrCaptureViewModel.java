package com.homestock.ui.screens.ocrcapture;

import android.Manifest;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.Image;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.compose.foundation.layout.*;
import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;
import com.google.accompanist.permissions.ExperimentalPermissionsApi;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\u000e\u001a\u00020\u000fJ\u0006\u0010\u0010\u001a\u00020\u000fJ\u0012\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0013\u001a\u00020\u0012H\u0002J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0013\u001a\u00020\u0012H\u0002J\u0010\u0010\u0016\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0012H\u0002J\u0010\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0012H\u0002J\u0006\u0010\u001a\u001a\u00020\u000fJ\u0006\u0010\u001b\u001a\u00020\u000fJ\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u0012H\u0002J\u000e\u0010\u001f\u001a\u00020\u000f2\u0006\u0010 \u001a\u00020!J\u0006\u0010\"\u001a\u00020\u000fR\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00070\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r\u00a8\u0006#"}, d2 = {"Lcom/homestock/ui/screens/ocrcapture/OcrCaptureViewModel;", "Landroidx/lifecycle/ViewModel;", "repository", "Lcom/homestock/data/repository/HomeStockRepository;", "(Lcom/homestock/data/repository/HomeStockRepository;)V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/homestock/ui/screens/ocrcapture/OcrUiState;", "textRecognizer", "Lcom/google/mlkit/vision/text/TextRecognizer;", "uiState", "Lkotlinx/coroutines/flow/StateFlow;", "getUiState", "()Lkotlinx/coroutines/flow/StateFlow;", "clearError", "", "dismissResult", "extractDate", "", "line", "extractDays", "", "extractUnit", "hasOnlyDigits", "", "s", "onConfirmAdd", "onNavigateHandled", "parseProductText", "Lcom/homestock/ui/screens/ocrcapture/ExtractedProduct;", "text", "processImage", "imageProxy", "Landroidx/camera/core/ImageProxy;", "startCapture", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel
public final class OcrCaptureViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.repository.HomeStockRepository repository = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.MutableStateFlow<com.homestock.ui.screens.ocrcapture.OcrUiState> _uiState = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.StateFlow<com.homestock.ui.screens.ocrcapture.OcrUiState> uiState = null;
    @org.jetbrains.annotations.NotNull
    private final com.google.mlkit.vision.text.TextRecognizer textRecognizer = null;
    
    @javax.inject.Inject
    public OcrCaptureViewModel(@org.jetbrains.annotations.NotNull
    com.homestock.data.repository.HomeStockRepository repository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.StateFlow<com.homestock.ui.screens.ocrcapture.OcrUiState> getUiState() {
        return null;
    }
    
    public final void processImage(@org.jetbrains.annotations.NotNull
    androidx.camera.core.ImageProxy imageProxy) {
    }
    
    private final com.homestock.ui.screens.ocrcapture.ExtractedProduct parseProductText(java.lang.String text) {
        return null;
    }
    
    private final java.lang.String extractUnit(java.lang.String line) {
        return null;
    }
    
    private final java.lang.String extractDate(java.lang.String line) {
        return null;
    }
    
    private final int extractDays(java.lang.String line) {
        return 0;
    }
    
    private final boolean hasOnlyDigits(java.lang.String s) {
        return false;
    }
    
    public final void onConfirmAdd() {
    }
    
    public final void onNavigateHandled() {
    }
    
    public final void dismissResult() {
    }
    
    public final void startCapture() {
    }
    
    public final void clearError() {
    }
}