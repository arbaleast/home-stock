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

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\f\u001a\u00020\rJ\u0006\u0010\u000e\u001a\u00020\rJ\u000e\u0010\u000f\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0011J\u0006\u0010\u0012\u001a\u00020\rJ\u0016\u0010\u0013\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u0015R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b\u00a8\u0006\u0016"}, d2 = {"Lcom/homestock/ui/screens/batchimport/BatchImportViewModel;", "Landroidx/lifecycle/ViewModel;", "repository", "Lcom/homestock/data/repository/HomeStockRepository;", "(Lcom/homestock/data/repository/HomeStockRepository;)V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/homestock/ui/screens/batchimport/BatchImportUiState;", "uiState", "Lkotlinx/coroutines/flow/StateFlow;", "getUiState", "()Lkotlinx/coroutines/flow/StateFlow;", "addRow", "", "clearResult", "removeRow", "index", "", "submit", "updateRow", "row", "Lcom/homestock/ui/screens/batchimport/BatchRow;", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel
public final class BatchImportViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.repository.HomeStockRepository repository = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.MutableStateFlow<com.homestock.ui.screens.batchimport.BatchImportUiState> _uiState = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.StateFlow<com.homestock.ui.screens.batchimport.BatchImportUiState> uiState = null;
    
    @javax.inject.Inject
    public BatchImportViewModel(@org.jetbrains.annotations.NotNull
    com.homestock.data.repository.HomeStockRepository repository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.StateFlow<com.homestock.ui.screens.batchimport.BatchImportUiState> getUiState() {
        return null;
    }
    
    public final void addRow() {
    }
    
    public final void removeRow(int index) {
    }
    
    public final void updateRow(int index, @org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.batchimport.BatchRow row) {
    }
    
    public final void submit() {
    }
    
    public final void clearResult() {
    }
}