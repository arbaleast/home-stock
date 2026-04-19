package com.homestock.feature.additem.ui.screens.additem

import android.Manifest
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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
import com.homestock.feature.additem.R
import com.homestock.data.model.BatchImportRequest
import com.homestock.data.model.BatchItem
import com.homestock.data.model.Category
import com.homestock.data.model.CreateItemRequest
import com.homestock.data.repository.HomeStockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddItemUiState(
    val barcode: String = "",
    val name: String = "",
    val brand: String = "",
    val categoryId: Long = 0,
    val unit: String = "瓶",
    val threshold: Int = 2,
    val expiryDays: Int = 0,
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val addSuccess: Boolean = false,
    val showScanner: Boolean = false,
    val showBatchImport: Boolean = false,
    val batchJson: String = "",
    val batchResult: String? = null,
    // Pre-fill from scan suggestion
    val preFillCategory: String = "",
    val preFillApplied: Boolean = false
)

@HiltViewModel
class AddItemViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddItemUiState())
    val uiState: StateFlow<AddItemUiState> = _uiState

    // Pre-fill data set before init
    private var preFillData: PreFillData? = null

    data class PreFillData(
        val barcode: String,
        val name: String,
        val brand: String?,
        val category: String,
        val unit: String,
        val expiryDays: Int
    )

    fun setPreFill(data: PreFillData) {
        preFillData = data
        _uiState.value = _uiState.value.copy(
            barcode = data.barcode,
            name = data.name,
            brand = data.brand ?: "",
            unit = data.unit,
            expiryDays = data.expiryDays,
            preFillCategory = data.category
        )
    }

    fun init() {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().collect { categories ->
                val preFillCat = preFillData?.category
                val matchedId = if (!preFillCat.isNullOrBlank()) {
                    categories.find { it.name == preFillCat }?.id ?: categories.firstOrNull()?.id ?: 0L
                } else {
                    categories.firstOrNull()?.id ?: 0L
                }
                _uiState.value = _uiState.value.copy(
                    categories = categories,
                    categoryId = matchedId,
                    preFillApplied = preFillCat != null
                )
            }
        }
    }

    fun updateBarcode(barcode: String) {
        _uiState.value = _uiState.value.copy(barcode = barcode)
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun updateBrand(brand: String) {
        _uiState.value = _uiState.value.copy(brand = brand)
    }

    fun updateCategoryId(id: Long) {
        _uiState.value = _uiState.value.copy(categoryId = id)
    }

    fun updateUnit(unit: String) {
        _uiState.value = _uiState.value.copy(unit = unit)
    }

    fun updateThreshold(threshold: Int) {
        if (threshold >= 0) _uiState.value = _uiState.value.copy(threshold = threshold)
    }

    fun updateExpiryDays(expiryDays: Int) {
        if (expiryDays >= 0) _uiState.value = _uiState.value.copy(expiryDays = expiryDays)
    }

    fun toggleScanner() {
        _uiState.value = _uiState.value.copy(showScanner = !_uiState.value.showScanner)
    }

    fun toggleBatchImport() {
        _uiState.value = _uiState.value.copy(showBatchImport = !_uiState.value.showBatchImport)
    }

    fun updateBatchJson(json: String) {
        _uiState.value = _uiState.value.copy(batchJson = json)
    }

    fun submitBatchImport() {
        val json = _uiState.value.batchJson
        if (json.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "请输入JSON")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val items = parseBatchItems(json)
                val req = BatchImportRequest(items)
                repository.batchImportItems(items).let { result ->
                    if (result.isSuccess) {
                        val r = result.getOrNull()
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            batchResult = "导入成功: ${r?.imported} 条, 跳过: ${r?.skipped} 条",
                            batchJson = "",
                            error = null
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.exceptionOrNull()?.message ?: "导入失败"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "JSON解析错误: ${e.message}"
                )
            }
        }
    }

    private fun parseBatchItems(json: String): List<BatchItem> {
        val list = mutableListOf<BatchItem>()
        val trimmed = json.trim()
        if (trimmed.startsWith("[")) {
            // Simple JSON array parse
            val content = trimmed.removeSurrounding("[", "]")
            if (content.isBlank()) return list
            content.split("},{").forEach { itemStr ->
                val s = itemStr.removePrefix("{").removeSuffix("}")
                val fields = mutableMapOf<String, String>()
                s.split(",").forEach { pair ->
                    val kv = pair.split(":")
                    if (kv.size == 2) {
                        fields[kv[0].trim().removeSurrounding("\"")] = kv[1].trim().removeSurrounding("\"")
                    }
                }
                if (fields["barcode"] != null && fields["name"] != null) {
                    list.add(BatchItem(
                        barcode = fields["barcode"] ?: "",
                        name = fields["name"] ?: "",
                        brand = fields["brand"],
                        categoryId = fields["category_id"]?.toLongOrNull() ?: 1,
                        unit = fields["unit"] ?: "瓶",
                        threshold = fields["threshold"]?.toIntOrNull() ?: 2,
                        expiryDays = fields["expiry_days"]?.toIntOrNull() ?: 0
                    ))
                }
            }
        }
        return list
    }

    fun onBarcodeScanned(barcode: String) {
        _uiState.value = _uiState.value.copy(barcode = barcode, showScanner = false)
    }

    fun submit() {
        val state = _uiState.value
        if (state.barcode.isBlank() || state.name.isBlank() || state.categoryId == 0L) {
            _uiState.value = _uiState.value.copy(error = "请填写必填项")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val req = CreateItemRequest(
                barcode = state.barcode,
                name = state.name,
                brand = state.brand.ifBlank { null },
                categoryId = state.categoryId,
                unit = state.unit,
                threshold = state.threshold,
                expiryDays = state.expiryDays
            )
            repository.createItem(req).let { result ->
                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        addSuccess = true,
                        barcode = "",
                        name = "",
                        brand = "",
                        threshold = 2
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "添加失败"
                    )
                }
            }
        }
    }

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(addSuccess = false)
    }
}

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    viewModel: AddItemViewModel = hiltViewModel(),
    preFillBarcode: String = "",
    preFillName: String = "",
    preFillBrand: String? = null,
    preFillCategory: String = "",
    preFillUnit: String = "",
    preFillExpiryDays: Int = 0
) {
    val uiState by viewModel.uiState.collectAsState()
    // Snapshot capture to avoid smart-cast issues with StateFlow
    val snapshot = uiState
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Apply pre-fill data from scan suggestion
    LaunchedEffect(Unit) {
        if (preFillBarcode.isNotBlank() && preFillName.isNotBlank()) {
            viewModel.setPreFill(
                AddItemViewModel.PreFillData(
                    barcode = preFillBarcode,
                    name = preFillName,
                    brand = preFillBrand,
                    category = preFillCategory,
                    unit = preFillUnit.ifBlank { "瓶" },
                    expiryDays = preFillExpiryDays
                )
            )
        }
        viewModel.init()
    }

    LaunchedEffect(snapshot.addSuccess) {
        if (uiState.addSuccess) {
            kotlinx.coroutines.delay(2000)
            viewModel.resetSuccess()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(if (uiState.showBatchImport) R.string.screen_batch_import else R.string.add_item_submit)) },
            actions = {
                IconButton(onClick = { viewModel.toggleBatchImport() }) {
                    Icon(
                        Icons.Default.Upload,
                        contentDescription = stringResource(if (uiState.showBatchImport) R.string.add_item_mode_single else R.string.nav_batch_import)
                    )
                }
            }
        )

        if (uiState.showBatchImport) {
            // Batch import form
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "输入JSON数组格式:",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = uiState.batchJson,
                    onValueChange = { viewModel.updateBatchJson(it) },
                    label = { Text("JSON") },
                    placeholder = { Text("[{\"barcode\":\"1\",\"name\":\"商品\",\"category_id\":1,\"unit\":\"瓶\",\"threshold\":2}]") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )

                if (snapshot.error != null) {
                    Text(
                        text = snapshot.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (snapshot.batchResult != null) {
                    Text(
                        text = snapshot.batchResult,
                        color = NormalGreen,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = { viewModel.submitBatchImport() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.batch_import_submit))
                    }
                }
            }
        } else if (uiState.showScanner && cameraPermissionState.status.isGranted) {
            // Scanner mode
            Box(modifier = Modifier.fillMaxSize()) {
                CameraPreview(
                    onBarcodeDetected = { barcode ->
                        viewModel.onBarcodeScanned(barcode)
                    }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .background(Color.Transparent)
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleScanner() },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = stringResource(R.string.cancel))
                }
            }
        } else {
            // Form mode
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Barcode field with scan button
                OutlinedTextField(
                    value = uiState.barcode,
                    onValueChange = { viewModel.updateBarcode(it) },
                    label = { Text("条码 *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = {
                            if (!cameraPermissionState.status.isGranted) {
                                cameraPermissionState.launchPermissionRequest()
                            } else {
                                viewModel.toggleScanner()
                            }
                        }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = stringResource(R.string.nav_scan))
                        }
                    }
                )

                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = { viewModel.updateName(it) },
                    label = { Text("商品名称 *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.brand,
                    onValueChange = { viewModel.updateBrand(it) },
                    label = { Text("品牌") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = uiState.categories.find { it.id == uiState.categoryId }?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("品类 *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        uiState.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    viewModel.updateCategoryId(category.id)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.unit,
                    onValueChange = { viewModel.updateUnit(it) },
                    label = { Text("单位 *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.threshold.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { v -> viewModel.updateThreshold(v) }
                    },
                    label = { Text("预警阈值 *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.expiryDays.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { v -> viewModel.updateExpiryDays(v) }
                    },
                    label = { Text(stringResource(R.string.add_item_expiry_days)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.error != null) {
                    Text(
                        text = uiState.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = { viewModel.submit() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("添加商品")
                    }
                }

                if (uiState.addSuccess) {
                    Text(
                        text = "添加成功！",
                        color = NormalGreen,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

private val NormalGreen = Color(0xFF4CAF50)

@Composable
fun CameraPreview(onBarcodeDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        modifier = Modifier.fillMaxSize(),
        update = { previewView ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                            processImage(imageProxy, onBarcodeDetected)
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
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        val scanner = BarcodeScanning.getClient()
        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    barcode.rawValue?.let { value ->
                        if (barcode.format == Barcode.FORMAT_EAN_13 ||
                            barcode.format == Barcode.FORMAT_EAN_8 ||
                            barcode.format == Barcode.FORMAT_UPC_A ||
                            barcode.format == Barcode.FORMAT_UPC_E ||
                            barcode.format == Barcode.FORMAT_CODE_128 ||
                            barcode.format == Barcode.FORMAT_CODE_39
                        ) {
                            onBarcodeDetected(value)
                        }
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}
