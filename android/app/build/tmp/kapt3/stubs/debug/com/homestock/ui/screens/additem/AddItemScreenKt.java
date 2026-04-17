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

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00004\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001aP\u0010\u0003\u001a\u00020\u00042\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\b2\b\b\u0002\u0010\u000b\u001a\u00020\b2\b\b\u0002\u0010\f\u001a\u00020\b2\b\b\u0002\u0010\r\u001a\u00020\u000eH\u0007\u001a\u001c\u0010\u000f\u001a\u00020\u00042\u0012\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00040\u0011H\u0007\u001a$\u0010\u0012\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u00142\u0012\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00040\u0011H\u0003\"\u0010\u0010\u0000\u001a\u00020\u0001X\u0082\u0004\u00a2\u0006\u0004\n\u0002\u0010\u0002\u00a8\u0006\u0015"}, d2 = {"NormalGreen", "Landroidx/compose/ui/graphics/Color;", "J", "AddItemScreen", "", "viewModel", "Lcom/homestock/ui/screens/additem/AddItemViewModel;", "preFillBarcode", "", "preFillName", "preFillBrand", "preFillCategory", "preFillUnit", "preFillExpiryDays", "", "CameraPreview", "onBarcodeDetected", "Lkotlin/Function1;", "processImage", "imageProxy", "Landroidx/camera/core/ImageProxy;", "app_debug"})
public final class AddItemScreenKt {
    private static final long NormalGreen = 0L;
    
    @kotlin.OptIn(markerClass = {com.google.accompanist.permissions.ExperimentalPermissionsApi.class, androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable
    public static final void AddItemScreen(@org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.additem.AddItemViewModel viewModel, @org.jetbrains.annotations.NotNull
    java.lang.String preFillBarcode, @org.jetbrains.annotations.NotNull
    java.lang.String preFillName, @org.jetbrains.annotations.Nullable
    java.lang.String preFillBrand, @org.jetbrains.annotations.NotNull
    java.lang.String preFillCategory, @org.jetbrains.annotations.NotNull
    java.lang.String preFillUnit, int preFillExpiryDays) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void CameraPreview(@org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onBarcodeDetected) {
    }
    
    @androidx.annotation.OptIn(markerClass = {androidx.camera.core.ExperimentalGetImage.class})
    private static final void processImage(androidx.camera.core.ImageProxy imageProxy, kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onBarcodeDetected) {
    }
}