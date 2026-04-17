package com.homestock.ui.screens.stats;

import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.text.font.FontWeight;
import androidx.lifecycle.ViewModel;
import com.homestock.R;
import com.homestock.data.model.CategoryStatBreakdown;
import com.homestock.data.model.MonthlyStat;
import com.homestock.data.model.TopItemStat;
import com.homestock.data.repository.HomeStockRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.StateFlow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001a\u0016\u0010\u0000\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0007\u001a\u0016\u0010\u0005\u001a\u00020\u00012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00070\u0003H\u0007\u001a \u0010\b\u001a\u00020\u00012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00010\n2\b\b\u0002\u0010\u000b\u001a\u00020\fH\u0007\u001a\u0016\u0010\r\u001a\u00020\u00012\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\u0003H\u0007\u00a8\u0006\u0010"}, d2 = {"CategoryPie", "", "breakdown", "", "Lcom/homestock/data/model/CategoryStatBreakdown;", "MonthlyChart", "series", "Lcom/homestock/data/model/MonthlyStat;", "StatsScreen", "onNavigateBack", "Lkotlin/Function0;", "viewModel", "Lcom/homestock/ui/screens/stats/StatsViewModel;", "TopItemsList", "items", "Lcom/homestock/data/model/TopItemStat;", "app_debug"})
public final class StatsScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable
    public static final void StatsScreen(@org.jetbrains.annotations.NotNull
    kotlin.jvm.functions.Function0<kotlin.Unit> onNavigateBack, @org.jetbrains.annotations.NotNull
    com.homestock.ui.screens.stats.StatsViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void MonthlyChart(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.MonthlyStat> series) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void CategoryPie(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.CategoryStatBreakdown> breakdown) {
    }
    
    @androidx.compose.runtime.Composable
    public static final void TopItemsList(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.TopItemStat> items) {
    }
}