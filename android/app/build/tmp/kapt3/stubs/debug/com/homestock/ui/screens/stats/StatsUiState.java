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

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0016\b\u0086\b\u0018\u00002\u00020\u0001BU\u0012\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00060\u0003\u0012\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\b0\u0003\u0012\b\b\u0002\u0010\t\u001a\u00020\n\u0012\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\f\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e\u00a2\u0006\u0002\u0010\u000fJ\u000f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u00c6\u0003J\u000f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00060\u0003H\u00c6\u0003J\u000f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\b0\u0003H\u00c6\u0003J\t\u0010\u001c\u001a\u00020\nH\u00c6\u0003J\u000b\u0010\u001d\u001a\u0004\u0018\u00010\fH\u00c6\u0003J\t\u0010\u001e\u001a\u00020\u000eH\u00c6\u0003JY\u0010\u001f\u001a\u00020\u00002\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00060\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\b0\u00032\b\b\u0002\u0010\t\u001a\u00020\n2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\f2\b\b\u0002\u0010\r\u001a\u00020\u000eH\u00c6\u0001J\u0013\u0010 \u001a\u00020\n2\b\u0010!\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\"\u001a\u00020\u000eH\u00d6\u0001J\t\u0010#\u001a\u00020\fH\u00d6\u0001R\u0017\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00060\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0013\u0010\u000b\u001a\u0004\u0018\u00010\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\t\u001a\u00020\n\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\u0014R\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0011R\u0011\u0010\r\u001a\u00020\u000e\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\b0\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0011\u00a8\u0006$"}, d2 = {"Lcom/homestock/ui/screens/stats/StatsUiState;", "", "monthly", "", "Lcom/homestock/data/model/MonthlyStat;", "categoryBreakdown", "Lcom/homestock/data/model/CategoryStatBreakdown;", "topItems", "Lcom/homestock/data/model/TopItemStat;", "isLoading", "", "error", "", "selectedMonths", "", "(Ljava/util/List;Ljava/util/List;Ljava/util/List;ZLjava/lang/String;I)V", "getCategoryBreakdown", "()Ljava/util/List;", "getError", "()Ljava/lang/String;", "()Z", "getMonthly", "getSelectedMonths", "()I", "getTopItems", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "other", "hashCode", "toString", "app_debug"})
public final class StatsUiState {
    @org.jetbrains.annotations.NotNull
    private final java.util.List<com.homestock.data.model.MonthlyStat> monthly = null;
    @org.jetbrains.annotations.NotNull
    private final java.util.List<com.homestock.data.model.CategoryStatBreakdown> categoryBreakdown = null;
    @org.jetbrains.annotations.NotNull
    private final java.util.List<com.homestock.data.model.TopItemStat> topItems = null;
    private final boolean isLoading = false;
    @org.jetbrains.annotations.Nullable
    private final java.lang.String error = null;
    private final int selectedMonths = 0;
    
    public StatsUiState(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.MonthlyStat> monthly, @org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.CategoryStatBreakdown> categoryBreakdown, @org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.TopItemStat> topItems, boolean isLoading, @org.jetbrains.annotations.Nullable
    java.lang.String error, int selectedMonths) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.util.List<com.homestock.data.model.MonthlyStat> getMonthly() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.util.List<com.homestock.data.model.CategoryStatBreakdown> getCategoryBreakdown() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.util.List<com.homestock.data.model.TopItemStat> getTopItems() {
        return null;
    }
    
    public final boolean isLoading() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String getError() {
        return null;
    }
    
    public final int getSelectedMonths() {
        return 0;
    }
    
    public StatsUiState() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.util.List<com.homestock.data.model.MonthlyStat> component1() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.util.List<com.homestock.data.model.CategoryStatBreakdown> component2() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.util.List<com.homestock.data.model.TopItemStat> component3() {
        return null;
    }
    
    public final boolean component4() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String component5() {
        return null;
    }
    
    public final int component6() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.homestock.ui.screens.stats.StatsUiState copy(@org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.MonthlyStat> monthly, @org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.CategoryStatBreakdown> categoryBreakdown, @org.jetbrains.annotations.NotNull
    java.util.List<com.homestock.data.model.TopItemStat> topItems, boolean isLoading, @org.jetbrains.annotations.Nullable
    java.lang.String error, int selectedMonths) {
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