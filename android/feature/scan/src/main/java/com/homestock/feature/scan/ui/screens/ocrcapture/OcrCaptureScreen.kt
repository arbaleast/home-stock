package com.homestock.feature.scan.ui.screens.ocrcapture

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.Image
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.homestock.data.repository.HomeStockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.regex.Pattern
import javax.inject.Inject

data class OcrUiState(
    val isCapturing: Boolean = false,
    val isRecognizing: Boolean = false,
    val recognizedText: String = "",
    val extractedProduct: ExtractedProduct? = null,
    val error: String? = null,
    val showResult: Boolean = false,
    val pendingNavigateToAdd: ExtractedProduct? = null
)

data class ExtractedProduct(
    val name: String = "",
    val brand: String = "",
    val category: String = "食品",
    val unit: String = "瓶",
    val expiryDays: Int = 0,
    val rawText: String = ""
)

@HiltViewModel
class OcrCaptureViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OcrUiState())
    val uiState: StateFlow<OcrUiState> = _uiState

    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun processImage(imageProxy: ImageProxy) {
        if (_uiState.value.isRecognizing) {
            imageProxy.close()
            return
        }

        _uiState.value = _uiState.value.copy(isRecognizing = true, error = null)

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            _uiState.value = _uiState.value.copy(isRecognizing = false, error = "无法获取图像")
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        viewModelScope.launch {
            try {
                val result = textRecognizer.process(image).await()
                val text = result.text

                if (text.isBlank()) {
                    _uiState.value = _uiState.value.copy(
                        isRecognizing = false,
                        isCapturing = false,
                        error = "未识别到文字，请确保商品包装文字清晰可见"
                    )
                } else {
                    val extracted = parseProductText(text)
                    _uiState.value = _uiState.value.copy(
                        isRecognizing = false,
                        isCapturing = false,
                        recognizedText = text,
                        extractedProduct = extracted,
                        showResult = true,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isRecognizing = false,
                    isCapturing = false,
                    error = "识别失败: ${e.message}"
                )
            } finally {
                imageProxy.close()
            }
        }
    }

    private fun parseProductText(text: String): ExtractedProduct {
        val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }

        var name = ""
        var brand = ""
        var unit = ""
        var expiryDays = 0
        val category = "食品" // default, user can change

        // Extract product name - look for "品名", "产品名称" or use first prominent line
        for (line in lines) {
            when {
                line.startsWith("品名:") || line.startsWith("品名：") -> {
                    name = line.substringAfter(":").substringAfter("：").trim()
                }
                line.startsWith("产品名称:") || line.startsWith("产品名称：") -> {
                    name = line.substringAfter(":").substringAfter("：").trim()
                }
            }
        }

        // If no explicit name found, use the first prominent line (usually product name)
        if (name.isBlank() && lines.isNotEmpty()) {
            name = lines.firstOrNull { it.length >= 2 && it.length <= 20 && !hasOnlyDigits(it) } ?: ""
        }

        // Extract brand
        for (line in lines) {
            when {
                line.startsWith("品牌:") || line.startsWith("品牌：") -> {
                    brand = line.substringAfter(":").substringAfter("：").trim()
                }
                line.startsWith("商标:") || line.startsWith("商标：") -> {
                    brand = line.substringAfter(":").substringAfter("：").trim()
                }
            }
        }

        // Extract unit/quantity
        for (line in lines) {
            when {
                line.startsWith("规格:") || line.startsWith("规格：") -> {
                    unit = extractUnit(line)
                }
                line.startsWith("净含量:") || line.startsWith("净含量：") -> {
                    unit = extractUnit(line)
                }
                line.startsWith("容量:") || line.startsWith("容量：") -> {
                    unit = extractUnit(line)
                }
            }
        }

        if (unit.isBlank()) {
            unit = "瓶" // default unit
        }

        // Extract expiry info
        for (line in lines) {
            // Pattern: 生产日期 2024-01-15 有效期至 2025-01-15
            val expiryDate = extractDate(line)
            if (expiryDate != null) {
                val today = LocalDate.now()
                val expiryLocalDate = try {
                    LocalDate.parse(expiryDate, DateTimeFormatter.ISO_LOCAL_DATE)
                } catch (e: Exception) {
                    null
                }
                if (expiryLocalDate != null) {
                    expiryDays = java.time.temporal.ChronoUnit.DAYS.between(today, expiryLocalDate).toInt()
                }
            }

            // Pattern: 保质期 365天 / 保质期: 18个月
            val shelfLifeDays = extractDays(line)
            if (shelfLifeDays > 0 && expiryDays == 0) {
                expiryDays = shelfLifeDays
            }
        }

        return ExtractedProduct(
            name = name,
            brand = brand,
            category = category,
            unit = unit,
            expiryDays = maxOf(0, expiryDays),
            rawText = text
        )
    }

    private fun extractUnit(line: String): String {
        // Extract unit after colon
        val value = line.substringAfter(":").substringAfter("：").trim()
        // Common units
        val unitPatterns = listOf("瓶", "袋", "盒", "罐", "杯", "支", "箱", "包", "g", "ml", "kg", "L", "个")
        for (pattern in unitPatterns) {
            if (value.contains(pattern)) {
                return pattern
            }
        }
        // Return the last word-like segment
        val words = value.split(Regex("[\\s,，、]+"))
        return words.lastOrNull { it.isNotBlank() && (it.length <= 3 || it.matches(Regex(".*\\d+.*"))) } ?: ""
    }

    private fun extractDate(line: String): String? {
        // Match dates in format YYYY-MM-DD, YYYY/MM/DD, YYYY年MM月DD日
        val datePatterns = listOf(
            Pattern.compile("(\\d{4}[-/年]\\d{1,2}[-/月]\\d{1,2}[日]?)"),
            Pattern.compile("有效期至[：:]?\\s*(\\d{4}[-/年]\\d{1,2}[-/月]\\d{1,2}[日]?)"),
            Pattern.compile("(\\d{4}\\d{2}\\d{2})")
        )

        for (pattern in datePatterns) {
            val matcher = pattern.matcher(line)
            if (matcher.find()) {
                var dateStr = matcher.group(1) ?: matcher.group()
                // Normalize separators
                dateStr = dateStr.replace("年", "-").replace("月", "-").replace("日", "").replace("/", "-")
                if (dateStr.length == 8) {
                    // YYYYMMDD format
                    dateStr = "${dateStr.substring(0, 4)}-${dateStr.substring(4, 6)}-${dateStr.substring(6, 8)}"
                }
                return dateStr
            }
        }
        return null
    }

    private fun extractDays(line: String): Int {
        // Match "XX天", "XX个月", "X个月" patterns
        val patterns = listOf(
            Pattern.compile("(\\d+)\\s*个?月"),
            Pattern.compile("保质期[：:]?\\s*(\\d+)"),
            Pattern.compile("(\\d+)\\s*天")
        )

        for (pattern in patterns) {
            val matcher = pattern.matcher(line)
            if (matcher.find()) {
                val num = matcher.group(1)?.toIntOrNull() ?: 0
                if (line.contains("月")) {
                    return num * 30 // approximate month to days
                }
                return num
            }
        }
        return 0
    }

    private fun hasOnlyDigits(s: String): Boolean = s.all { it.isDigit() || it == '.' || it == ' ' }

    fun onConfirmAdd() {
        _uiState.value.extractedProduct?.let { product ->
            _uiState.value = _uiState.value.copy(
                pendingNavigateToAdd = product,
                showResult = false
            )
        }
    }

    fun onNavigateHandled() {
        _uiState.value = _uiState.value.copy(pendingNavigateToAdd = null)
    }

    fun dismissResult() {
        _uiState.value = _uiState.value.copy(
            showResult = false,
            extractedProduct = null,
            recognizedText = ""
        )
    }

    fun startCapture() {
        _uiState.value = _uiState.value.copy(isCapturing = true)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OcrCaptureScreen(
    viewModel: OcrCaptureViewModel = hiltViewModel(),
    onNavigateToAddItem: (barcode: String, name: String, brand: String?, category: String, unit: String, expiryDays: Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Handle navigation
    LaunchedEffect(uiState.pendingNavigateToAdd) {
        uiState.pendingNavigateToAdd?.let { product ->
            onNavigateToAddItem(
                "",
                product.name,
                product.brand.takeIf { it.isNotBlank() },
                product.category,
                product.unit,
                product.expiryDays
            )
            viewModel.onNavigateHandled()
        }
    }

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (cameraPermissionState.status.isGranted) {
            OcrCameraPreview(
                onImageCaptured = { imageProxy ->
                    viewModel.processImage(imageProxy)
                },
                isCapturing = uiState.isCapturing
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("需要相机权限来识别商品文字")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                    Text("授权")
                }
            }
        }

        // Top bar with back button
        TopAppBar(
            title = { Text("拍照识别") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.Close, contentDescription = "关闭")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black.copy(alpha = 0.5f),
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            ),
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Guide text
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "将商品包装文字对准镜头",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "自动识别品名、品牌、保质期",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Capture button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        ) {
            if (uiState.isRecognizing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(72.dp),
                    color = Color.White
                )
            } else {
                FloatingActionButton(
                    onClick = { viewModel.startCapture() },
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "拍照识别",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Result bottom sheet
        if (uiState.showResult && uiState.extractedProduct != null) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.dismissResult() }
            ) {
                OcrResultContent(
                    product = uiState.extractedProduct!!,
                    onConfirm = { viewModel.onConfirmAdd() },
                    onDismiss = { viewModel.dismissResult() }
                )
            }
        }

        // Error snackbar
        if (uiState.error != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("关闭")
                    }
                }
            ) {
                Text(uiState.error!!)
            }
        }
    }
}

@Composable
fun OcrCameraPreview(
    onImageCaptured: (ImageProxy) -> Unit,
    isCapturing: Boolean
) {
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
            if (!isCapturing) return@AndroidView

            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture
                    )

                    // Take picture
                    imageCapture.takePicture(
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                onImageCaptured(image)
                            }

                            override fun onError(exception: ImageCaptureException) {
                                // handled in ViewModel
                            }
                        }
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        }
    )
}

@Composable
fun OcrResultContent(
    product: ExtractedProduct,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "识别结果",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (product.name.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("品名", style = MaterialTheme.typography.labelMedium)
                        Text(product.name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (product.brand.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("品牌", style = MaterialTheme.typography.labelMedium)
                        Text(product.brand, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("品类", style = MaterialTheme.typography.labelMedium)
                    Text(product.category, style = MaterialTheme.typography.bodyMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("单位", style = MaterialTheme.typography.labelMedium)
                    Text(product.unit, style = MaterialTheme.typography.bodyMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("保质期", style = MaterialTheme.typography.labelMedium)
                    Text(
                        if (product.expiryDays > 0) "${product.expiryDays}天" else "未识别",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "确认后将跳转至添加商品页面",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text("取消")
            }
            Button(
                onClick = onConfirm,
                modifier = Modifier.weight(1f)
            ) {
                Text("添加")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
