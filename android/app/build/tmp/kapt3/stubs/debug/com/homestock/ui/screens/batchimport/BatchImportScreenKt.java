package com.homestock.ui.screens.batchimport;

import androidx.compose.foundation.layout.*;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.lifecycle.ViewModel;
import com.homestock.R;
import com.homestock.data.model.BatchItem;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\u001a \u0010\u0000\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00010\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u0007\u001aB\u0010\u0006\u001a\u00020\u00012\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0012\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00010\f2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00010\u00032\u0006\u0010\u000e\u001a\u00020\u000fH\u0007\u00a8\u0006\u0010"}, d2 = {"BatchImportScreen", "", "onNavigateBack", "Lkotlin/Function0;", "viewModel", "Lcom/homestock/ui/screens/batchimport/BatchImportViewModel;", "BatchItemCard", "index", "", "row", "Lcom/homestock/ui/screens/batchimport/BatchRow;", "onUpdate", "Lkotlin/Function1;", "onRemove", "canRemove", "", "app_debug"})
public final class BatchImportScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable
    public static final void BatchImportScreen(@org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onNavigateBack, @org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.batchimport.BatchImportViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void BatchItemCard(int index, @org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.batchimport.BatchRow row, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function1<? super com.homestock.ui.screens.batchimport.BatchRow, kotlin.Unit> onUpdate, @org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onRemove, boolean canRemove) {
    }
}