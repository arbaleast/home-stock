package com.homestock.ui.screens.forecast;

import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.font.FontWeight;
import androidx.lifecycle.ViewModel;
import com.homestock.R;
import com.homestock.data.model.ForecastItem;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000\u0016\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001a\u0010\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\u0007\u001a\u0012\u0010\u0004\u001a\u00020\u00012\b\b\u0002\u0010\u0005\u001a\u00020\u0006H\u0007\u00a8\u0006\u0007"}, d2 = {"ForecastItemCard", "", "forecast", "Lcom/homestock/data/model/ForecastItem;", "ForecastScreen", "viewModel", "Lcom/homestock/ui/screens/forecast/ForecastViewModel;", "app_debug"})
public final class ForecastScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable
    public static final void ForecastScreen(@org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.forecast.ForecastViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void ForecastItemCard(@org.jetbrains.annotations.NotNull
    com.homestock.data.model.ForecastItem forecast) {
    }
}