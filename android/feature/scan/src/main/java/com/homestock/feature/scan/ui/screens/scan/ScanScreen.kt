package com.homestock.feature.scan.ui.screens.scan

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.Image
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.homestock.data.model.Item
import com.homestock.data.model.ProductLookupResult
import com.homestock.data.repository.HomeStockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class ScanUiState(
    val scannedBarcode: String? = null,
    val item: Item? = null,
    val currentQty: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val addSuccess: Boolean = false,
    val lastAction: String = "",
    val showBottomSheet: Boolean = false,
    val suggestedProduct: ProductLookupResult? = null,
    // Non-barcode item identification
    val showCategoryPicker: Boolean = false,
    val recognizedText: String = "",
    // Navigation callback data
    val pendingNavigateToAdd: ProductLookupResult? = null
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState

    fun onBarcodeScanned(barcode: String) {
        if (_uiState.value.scannedBarcode == barcode) return
        _uiState.value = _uiState.value.copy(
            scannedBarcode = barcode,
            isLoading = true,
            showBottomSheet = true,
            showCategoryPicker = false,
            recognizedText = ""
        )
        lookupBarcode(barcode)
    }

    fun reloadItem() {
        _uiState.value.scannedBarcode?.let { barcode ->
            _uiState.value = _uiState.value.copy(isLoading = true)
            lookupBarcode(barcode)
        }
    }

    private fun lookupBarcode(barcode: String) {
        viewModelScope.launch {
            val result = repository.getBarcodeItem(barcode)
            if (result.isSuccess) {
                val (entity, currentQty) = result.getOrNull() ?: Pair(null, null)
                if (entity != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        item = Item(
                            id = entity.id, barcode = entity.barcode, name = entity.name,
                            brand = entity.brand, categoryId = entity.categoryId,
                            unit = entity.unit, threshold = entity.threshold,
                            createdAt = entity.createdAt, updatedAt = entity.updatedAt
                        ),
                        currentQty = currentQty ?: 0.0, error = null
                    )
                } else {
                    val productResult = repository.lookupProduct(barcode)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, item = null,
                        suggestedProduct = productResult,
                        error = if (productResult == null) "商品未注册" else null
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "查询失败", item = null
                )
            }
        }
    }

    fun onTextRecognized(text: String) {
        if (text.isBlank()) return
        val category = guessCategoryFromText(text)
        _uiState.value = _uiState.value.copy(
            recognizedText = text,
            showCategoryPicker = true,
            showBottomSheet = false
        )
    }

    fun onCategorySelected(category: String, name: String = category) {
        val product = ProductLookupResult(
            barcode = "",
            name = name,
            brand = null,
            category = category,
            unit = guessUnit(category),
            expiryDays = guessExpiryDays(category),
            commonNames = null
        )
        _uiState.value = _uiState.value.copy(
            pendingNavigateToAdd = product,
            showCategoryPicker = false
        )
    }

    fun addInventory(quantity: Int) {
        val itemId = _uiState.value.item?.id ?: return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.addInventory(itemId, quantity, today)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, addSuccess = true, lastAction = "add")
                reloadItem()
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "入库失败")
            }
        }
    }

    fun consumeInventory(quantity: Int) {
        val itemId = _uiState.value.item?.id ?: return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.consumeInventory(itemId, quantity, today)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, addSuccess = true, lastAction = "consume")
                reloadItem()
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "库存不足")
            }
        }
    }

    fun dismissSheet() {
        _uiState.value = ScanUiState()
    }

    fun dismissCategoryPicker() {
        _uiState.value = _uiState.value.copy(showCategoryPicker = false)
    }

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(addSuccess = false, lastAction = "")
    }

    fun onConfirmAddProduct() {
        _uiState.value.suggestedProduct?.let { product ->
            _uiState.value = _uiState.value.copy(pendingNavigateToAdd = product, showBottomSheet = false)
        }
    }

    fun onNavigateToAddHandled() {
        _uiState.value = _uiState.value.copy(pendingNavigateToAdd = null)
    }
}

// Chinese text → category mapping
private fun guessCategoryFromText(text: String): String {
    val t = text.lowercase()
    return when {
        t.contains("牛奶") || t.contains("酸奶") || t.contains("乳制品") || t.contains("奶酪") || t.contains("黄油") || t.contains("奶油") -> "乳制品"
        t.contains("可口可乐") || t.contains("百事") || t.contains("雪碧") || t.contains("芬达") || t.contains("农夫山泉") || t.contains("怡宝") || t.contains("娃哈哈") || t.contains("冰红茶") || t.contains("绿茶") || t.contains("红茶") || t.contains("奶茶") || t.contains("咖啡") || t.contains("可乐") || t.contains("汽水") || t.contains("饮料") || t.contains("水") -> "饮料"
        t.contains("苹果") || t.contains("香蕉") || t.contains("橙子") || t.contains("葡萄") || t.contains("西瓜") || t.contains("草莓") || t.contains("芒果") || t.contains("菠萝") || t.contains("桃子") || t.contains("梨") || t.contains("猕猴桃") || t.contains("蓝莓") || t.contains("柚子") || t.contains("水果") || t.contains("果") -> "水果"
        t.contains("白菜") || t.contains("菠菜") || t.contains("青菜") || t.contains("黄瓜") || t.contains("番茄") || t.contains("西红柿") || t.contains("土豆") || t.contains("胡萝卜") || t.contains("洋葱") || t.contains("大蒜") || t.contains("生姜") || t.contains("辣椒") || t.contains("青椒") || t.contains("西兰花") || t.contains("菜") || t.contains("芹") || t.contains("萝") || t.contains("菇") || t.contains("藕") || t.contains("苦瓜") || t.contains("丝瓜") -> "蔬菜"
        t.contains("猪肉") || t.contains("牛肉") || t.contains("鸡肉") || t.contains("羊肉") || t.contains("香肠") || t.contains("火腿") || t.contains("腊肉") || t.contains("肉") || t.contains("丸子") -> "肉类"
        t.contains("鱼") || t.contains("虾") || t.contains("蟹") || t.contains("龙虾") || t.contains("贝") || t.contains("螺") || t.contains("海参") || t.contains("海") || t.contains("鲜") -> "海鲜"
        t.contains("鸡蛋") || t.contains("鸭蛋") || t.contains("鹌鹑蛋") || t.contains("蛋") -> "蛋类"
        t.contains("米饭") || t.contains("面条") || t.contains("粉丝") || t.contains("方便面") || t.contains("挂面") || t.contains("意面") || t.contains("通心粉") || t.contains("面粉") || t.contains("米") || t.contains("面") || t.contains("包") || t.contains("馒头") || t.contains("饼") -> "主食"
        t.contains("薯片") || t.contains("饼干") || t.contains("巧克力") || t.contains("糖果") || t.contains("坚果") || t.contains("瓜子") || t.contains("花生") || t.contains("爆米花") || t.contains("锅巴") || t.contains("虾条") || t.contains("零食") || t.contains("小吃") -> "零食"
        t.contains("酱油") || t.contains("醋") || t.contains("盐") || t.contains("糖") || t.contains("鸡精") || t.contains("味精") || t.contains("香料") || t.contains("调味") || t.contains("酱") || t.contains("料") || t.contains("油") -> "调味品"
        t.contains("酸奶") || t.contains("酸奶") -> "乳制品"
        t.contains("冷冻") || t.contains("冰") || t.contains("雪糕") || t.contains("冰淇淋") || t.contains("冰棍") -> "冷冻食品"
        t.contains("啤酒") || t.contains("白酒") || t.contains("红酒") || t.contains("葡萄酒") || t.contains("酒") -> "酒类"
        t.contains("婴儿") || t.contains("奶粉") || t.contains("母婴") || t.contains("米粉") || t.contains("辅食") -> "母婴"
        t.contains("维生素") || t.contains("保健品") || t.contains("燕窝") || t.contains("蜂蜜") || t.contains("枸杞") || t.contains("营养") -> "保健品"
        else -> "食品"
    }
}

private fun guessUnit(category: String): String = when (category) {
    "蔬菜", "水果" -> "个"
    "饮料" -> "瓶"
    "乳制品" -> "盒"
    "肉类", "海鲜" -> "克"
    "蛋类" -> "个"
    "主食", "零食", "调味品" -> "袋"
    "烘焙" -> "个"
    "冷冻食品" -> "袋"
    "酒类" -> "瓶"
    "母婴" -> "盒"
    "保健品" -> "瓶"
    else -> "个"
}

private fun guessExpiryDays(category: String): Int = when (category) {
    "饮料" -> 180
    "乳制品" -> 14
    "水果" -> 7
    "蔬菜" -> 5
    "肉类" -> 5
    "海鲜" -> 3
    "蛋类" -> 14
    "零食" -> 180
    "烘焙" -> 5
    "主食" -> 365
    "调味品" -> 365
    "冷冻食品" -> 180
    "酒类" -> 730
    "母婴" -> 180
    "保健品" -> 365
    else -> 90
}

data class CategoryItem(val name: String, val icon: ImageVector, val examples: String)

private val categoryList = listOf(
    CategoryItem("蔬菜", Icons.Default.Eco, "白菜/菠菜/黄瓜/番茄"),
    CategoryItem("水果", Icons.Default.Spa, "苹果/香蕉/橙子/葡萄"),
    CategoryItem("饮料", Icons.Default.LocalCafe, "矿泉水/可乐/果汁/牛奶"),
    CategoryItem("乳制品", Icons.Default.Egg, "牛奶/酸奶/奶酪/黄油"),
    CategoryItem("肉类", Icons.Default.Restaurant, "猪肉/牛肉/鸡肉/香肠"),
    CategoryItem("海鲜", Icons.Default.SetMeal, "鱼/虾/蟹/贝类"),
    CategoryItem("蛋类", Icons.Default.EggAlt, "鸡蛋/鸭蛋/鹌鹑蛋"),
    CategoryItem("主食", Icons.Default.BakeryDining, "面条/面粉/方便面/米饭"),
    CategoryItem("零食", Icons.Default.Cookie, "薯片/饼干/巧克力/坚果"),
    CategoryItem("调味品", Icons.Default.RestaurantMenu, "酱油/醋/盐/糖/香料"),
    CategoryItem("冷冻食品", Icons.Default.AcUnit, "冰淇淋/冷冻水饺/雪糕"),
    CategoryItem("酒类", Icons.Default.LocalBar, "啤酒/白酒/红酒"),
    CategoryItem("母婴", Icons.Default.ChildCare, "奶粉/婴儿辅食/米粉"),
    CategoryItem("保健品", Icons.Default.HealthAndSafety, "维生素/蜂蜜/燕窝"),
    CategoryItem("日化", Icons.Default.CleanHands, "洗发水/沐浴露/纸巾"),
    CategoryItem("其他", Icons.Default.Category, "其他商品")
)

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: ScanViewModel = hiltViewModel(),
    onNavigateToAddItem: (barcode: String, name: String, brand: String?, category: String, unit: String, expiryDays: Int) -> Unit = { _, _, _, _, _, _ -> },
    onNavigateToOcr: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (cameraPermissionState.status.isGranted) {
            CameraPreview(
                onBarcodeDetected = { barcode -> viewModel.onBarcodeScanned(barcode) },
                onImageCaptured = { imageProxy ->
                    runTextRecognition(imageProxy) { text -> viewModel.onTextRecognized(text) }
                }
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("需要相机权限来扫描条码")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { cameraPermissionState.launchPermissionRequest() }) { Text("授权") }
            }
        }

        // Scanning overlay
        Box(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.size(250.dp).background(Color.Transparent))
        }

        // Top action buttons
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 56.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Identify button (text recognition for non-barcode items)
            FloatingActionButton(
                onClick = { /* text recognition is triggered by capture */ },
                modifier = Modifier.size(48.dp),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                Icon(Icons.Default.ImageSearch, contentDescription = "识别物品")
            }
            // OCR button
            FloatingActionButton(
                onClick = onNavigateToOcr,
                modifier = Modifier.size(48.dp),
                containerColor = Color.Black.copy(alpha = 0.6f),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "拍照识别文字")
            }
        }

        // Scanning guide text
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("将条码对准扫描框", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("或点击右侧按钮识别商品", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
        }

        // Handle pending navigation to AddItem screen
        LaunchedEffect(uiState.pendingNavigateToAdd) {
            uiState.pendingNavigateToAdd?.let { product ->
                onNavigateToAddItem(product.barcode, product.name, product.brand, product.category, product.unit, product.expiryDays)
                viewModel.onNavigateToAddHandled()
            }
        }

        // Bottom sheet for barcode scan result
        if (uiState.showBottomSheet) {
            ModalBottomSheet(onDismissRequest = { viewModel.dismissSheet() }) {
                if (uiState.suggestedProduct != null) {
                    ScanSuggestionContent(
                        product = uiState.suggestedProduct!!,
                        onConfirm = { viewModel.onConfirmAddProduct() },
                        onDismiss = { viewModel.dismissSheet() }
                    )
                } else {
                    ScanResultContent(
                        uiState = uiState,
                        onAdd = { qty -> viewModel.addInventory(qty) },
                        onConsume = { qty -> viewModel.consumeInventory(qty) },
                        onDismiss = { viewModel.dismissSheet() }
                    )
                }
            }
        }

        // Category picker for non-barcode items
        if (uiState.showCategoryPicker) {
            ModalBottomSheet(onDismissRequest = { viewModel.dismissCategoryPicker() }) {
                CategoryPickerContent(
                    recognizedText = uiState.recognizedText,
                    onSelect = { cat, name -> viewModel.onCategorySelected(cat, name) },
                    onDismiss = { viewModel.dismissCategoryPicker() }
                )
            }
        }

        // Success toast
        if (uiState.addSuccess) {
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(1500)
                viewModel.resetSuccess()
                viewModel.dismissSheet()
            }
            Snackbar(
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            ) {
                Text(if (uiState.lastAction == "consume") "消耗成功！" else "入库成功！")
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun runTextRecognition(imageProxy: ImageProxy, onResult: (String) -> Unit) {
    val mediaImage = imageProxy.image ?: run { imageProxy.close(); return }
    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    recognizer.process(image)
        .addOnSuccessListener { result -> onResult(result.text) }
        .addOnCompleteListener { imageProxy.close() }
}

@Composable
fun CameraPreview(
    onBarcodeDetected: (String) -> Unit,
    onImageCaptured: (ImageProxy) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE }
        },
        modifier = Modifier.fillMaxSize(),
        update = { previewView ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }

                val imageAnalyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { proxy ->
                            processImage(proxy, onBarcodeDetected)
                        }
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalyzer
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        }
    )
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processImage(imageProxy: ImageProxy, onBarcodeDetected: (String) -> Unit) {
    val mediaImage = imageProxy.image
    if (mediaImage == null) { imageProxy.close(); return }
    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    val scanner = BarcodeScanning.getClient()
    scanner.process(image)
        .addOnSuccessListener { barcodes ->
            for (barcode in barcodes) {
                barcode.rawValue?.let { value ->
                    val format = barcode.format
                    if (format == Barcode.FORMAT_EAN_13 || format == Barcode.FORMAT_EAN_8 ||
                        format == Barcode.FORMAT_UPC_A || format == Barcode.FORMAT_UPC_E ||
                        format == Barcode.FORMAT_CODE_128 || format == Barcode.FORMAT_CODE_39
                    ) {
                        onBarcodeDetected(value)
                    }
                }
            }
        }
        .addOnCompleteListener { imageProxy.close() }
}

@Composable
fun ScanResultContent(
    uiState: ScanUiState,
    onAdd: (Int) -> Unit,
    onConsume: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var quantity by remember { mutableStateOf("1") }
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("扫描结果", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text("条码: ${uiState.scannedBarcode}", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.item != null) {
            Text(uiState.item.name, style = MaterialTheme.typography.headlineMedium)
            Text("当前库存: ${uiState.currentQty.toInt()} ${uiState.item.unit}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = quantity, onValueChange = { quantity = it.filter { c -> c.isDigit() } }, label = { Text("数量") }, singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { quantity.toIntOrNull()?.let { onConsume(it) } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) { Text("消耗") }
                Button(onClick = { quantity.toIntOrNull()?.let { onAdd(it) } }, modifier = Modifier.weight(1f)) { Text("入库") }
            }
        } else {
            Text(uiState.error ?: "商品未注册", color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
            Text("请先在\"添加商品\"页面注册此商品")
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onDismiss) { Text("继续扫描") }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ScanSuggestionContent(
    product: ProductLookupResult,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("商品识别", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text("条码: ${product.barcode}", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(product.name, style = MaterialTheme.typography.headlineMedium)
                val brand = product.brand
                if (!brand.isNullOrBlank()) {
                    Text(brand, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("品类", style = MaterialTheme.typography.labelSmall); Text(product.category, style = MaterialTheme.typography.bodyMedium) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("单位", style = MaterialTheme.typography.labelSmall); Text(product.unit, style = MaterialTheme.typography.bodyMedium) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("保质期", style = MaterialTheme.typography.labelSmall); Text(if (product.expiryDays > 0) "${product.expiryDays}天" else "无", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("是否将此商品添加到库存？", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("取消") }
            Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text("添加") }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CategoryPickerContent(
    recognizedText: String,
    onSelect: (category: String, name: String) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("选择商品类别", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        if (recognizedText.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("识别到的文字：", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
                    Text(recognizedText.take(100), style = MaterialTheme.typography.bodySmall, maxLines = 3)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text("点击选择商品类别（可手动输入名称）", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.heightIn(max = 400.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categoryList) { cat ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(cat.name, cat.name) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(cat.icon, contentDescription = cat.name, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(cat.name, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        Text(cat.examples, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("取消") }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
