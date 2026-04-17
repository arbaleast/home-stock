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

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0017\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BQ\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0006\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010\n\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\b\u00a2\u0006\u0002\u0010\fJ\t\u0010\u0015\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0016\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0017\u001a\u00020\u0006H\u00c6\u0003J\u000b\u0010\u0018\u001a\u0004\u0018\u00010\bH\u00c6\u0003J\u000b\u0010\u0019\u001a\u0004\u0018\u00010\u0006H\u00c6\u0003J\t\u0010\u001a\u001a\u00020\u0003H\u00c6\u0003J\u000b\u0010\u001b\u001a\u0004\u0018\u00010\bH\u00c6\u0003JU\u0010\u001c\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b2\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\n\u001a\u00020\u00032\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\bH\u00c6\u0001J\u0013\u0010\u001d\u001a\u00020\u00032\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001f\u001a\u00020 H\u00d6\u0001J\t\u0010!\u001a\u00020\u0006H\u00d6\u0001R\u0013\u0010\t\u001a\u0004\u0018\u00010\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0013\u0010\u0007\u001a\u0004\u0018\u00010\b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0002\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0004\u0010\u0011R\u0013\u0010\u000b\u001a\u0004\u0018\u00010\b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000eR\u0011\u0010\n\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0011\u00a8\u0006\""}, d2 = {"Lcom/homestock/ui/screens/ocrcapture/OcrUiState;", "", "isCapturing", "", "isRecognizing", "recognizedText", "", "extractedProduct", "Lcom/homestock/ui/screens/ocrcapture/ExtractedProduct;", "error", "showResult", "pendingNavigateToAdd", "(ZZLjava/lang/String;Lcom/homestock/ui/screens/ocrcapture/ExtractedProduct;Ljava/lang/String;ZLcom/homestock/ui/screens/ocrcapture/ExtractedProduct;)V", "getError", "()Ljava/lang/String;", "getExtractedProduct", "()Lcom/homestock/ui/screens/ocrcapture/ExtractedProduct;", "()Z", "getPendingNavigateToAdd", "getRecognizedText", "getShowResult", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
public final class OcrUiState {
    private final boolean isCapturing = false;
    private final boolean isRecognizing = false;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String recognizedText = null;
    @org.jetbrains.annotations.Nullable
    private final com.homestock.ui.screens.ocrcapture.ExtractedProduct extractedProduct = null;
    @org.jetbrains.annotations.Nullable
    private final java.lang.String error = null;
    private final boolean showResult = false;
    @org.jetbrains.annotations.Nullable
    private final com.homestock.ui.screens.ocrcapture.ExtractedProduct pendingNavigateToAdd = null;
    
    public OcrUiState(boolean isCapturing, boolean isRecognizing, @org.jetbrains.annotations.NotNull
    java.lang.String recognizedText, @org.jetbrains.annotations.Nullable
    com.homestock.ui.screens.ocrcapture.ExtractedProduct extractedProduct, @org.jetbrains.annotations.Nullable
    java.lang.String error, boolean showResult, @org.jetbrains.annotations.Nullable
    com.homestock.ui.screens.ocrcapture.ExtractedProduct pendingNavigateToAdd) {
        super();
    }
    
    public final boolean isCapturing() {
        return false;
    }
    
    public final boolean isRecognizing() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getRecognizedText() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.ui.screens.ocrcapture.ExtractedProduct getExtractedProduct() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String getError() {
        return null;
    }
    
    public final boolean getShowResult() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.ui.screens.ocrcapture.ExtractedProduct getPendingNavigateToAdd() {
        return null;
    }
    
    public OcrUiState() {
        super();
    }
    
    public final boolean component1() {
        return false;
    }
    
    public final boolean component2() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component3() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.ui.screens.ocrcapture.ExtractedProduct component4() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String component5() {
        return null;
    }
    
    public final boolean component6() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.homestock.ui.screens.ocrcapture.ExtractedProduct component7() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.ui.screens.ocrcapture.OcrUiState copy(boolean isCapturing, boolean isRecognizing, @org.jetbrains.annotations.NotNull
    java.lang.String recognizedText, @org.jetbrains.annotations.Nullable
    com.homestock.ui.screens.ocrcapture.ExtractedProduct extractedProduct, @org.jetbrains.annotations.Nullable
    java.lang.String error, boolean showResult, @org.jetbrains.annotations.Nullable
    com.homestock.ui.screens.ocrcapture.ExtractedProduct pendingNavigateToAdd) {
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