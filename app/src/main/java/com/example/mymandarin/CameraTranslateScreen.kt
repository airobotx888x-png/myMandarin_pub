package com.example.mymandarin

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text as MlText
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.TextRecognizer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

private enum class CameraTranslateMode(val title: String) {
    LIVE("Live Translate"),
    SCAN("Scan & Translate"),
    MENU("Menu Mode")
}

/**
 * Camera OCR runs on-device. The unbundled Latin and Chinese ML Kit models
 * are downloaded by Google Play services when the user first opens Camera Translate.
 */
@Composable
fun CameraTranslateScreen(
    s: AppState,
    onBack: () -> Unit,
    onTranslate: (String, Lang) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var mode by remember { mutableStateOf(CameraTranslateMode.LIVE) }
    var source by remember { mutableStateOf(Lang.DE) }
    var recognizedText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Point the camera at printed text.") }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var boundCameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var lastAutoTranslated by remember { mutableStateOf("") }
    var cameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }

    val latinRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val chineseRecognizer = remember { TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build()) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val analyzing = remember { AtomicBoolean(false) }
    val lastOcrAt = remember { AtomicLong(0L) }

    DisposableEffect(boundCameraProvider) {
        onDispose { boundCameraProvider?.unbindAll() }
    }

    DisposableEffect(latinRecognizer, chineseRecognizer, analyzerExecutor) {
        onDispose {
            latinRecognizer.close()
            chineseRecognizer.close()
            analyzerExecutor.shutdown()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraPermission = granted
        status = if (granted) "Camera ready." else "Camera permission is required for live scanning. You can still choose a photo."
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            status = "Reading image…"
            runCatching { InputImage.fromFilePath(context, uri) }
                .onSuccess { image ->
                    recognizeBoth(latinRecognizer, chineseRecognizer, image) { text, blocks ->
                        recognizedText = formatOcrText(text, blocks, mode == CameraTranslateMode.MENU)
                        if (recognizedText.isBlank()) status = "No readable text found. Try a sharper, closer photo."
                        else {
                            source = guessCameraLanguage(recognizedText, source)
                            status = "Text recognised. Review it, then translate."
                        }
                    }
                }
                .onFailure { status = it.message ?: "Could not open this image." }
        }
    }

    LaunchedEffect(cameraPermission, previewView, mode) {
        if (!cameraPermission) return@LaunchedEffect
        val view = previewView ?: return@LaunchedEffect
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            runCatching {
                val provider = providerFuture.get()
                boundCameraProvider = provider
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                if (mode == CameraTranslateMode.LIVE) {
                    analysis.setAnalyzer(analyzerExecutor) { proxy ->
                        val mediaImage = proxy.image
                        if (mediaImage == null || SystemClock.elapsedRealtime() - lastOcrAt.get() < 700L || !analyzing.compareAndSet(false, true)) {
                            proxy.close()
                        } else {
                            lastOcrAt.set(SystemClock.elapsedRealtime())
                            val image = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
                            recognizeBoth(latinRecognizer, chineseRecognizer, image) { rawText, blocks ->
                                val text = formatOcrText(rawText, blocks, false)
                                if (text.isNotBlank()) {
                                    recognizedText = text
                                    source = guessCameraLanguage(text, source)
                                    status = "Live text detected · tap Translate when ready."
                                }
                                analyzing.set(false)
                                proxy.close()
                            }
                        }
                    }
                } else {
                    analysis.clearAnalyzer()
                }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            }.onFailure {
                status = it.message ?: "Could not start the camera."
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(recognizedText, mode, source) {
        if (mode == CameraTranslateMode.LIVE && recognizedText.isNotBlank() &&
            recognizedText != lastAutoTranslated && recognizedText.length >= 3
        ) {
            val candidate = recognizedText.trim()
            kotlinx.coroutines.delay(1300)
            if (mode == CameraTranslateMode.LIVE && recognizedText.trim() == candidate &&
                candidate != lastAutoTranslated
            ) {
                lastAutoTranslated = candidate
                onTranslate(candidate, source)
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MintButton("‹ Back") { onBack() }
            Spacer(Modifier.weight(1f))
            GreenTag("Camera Translate")
        }
        Text("Read and translate signs, menus and documents — directly on this device.", color = Color.White)
        Text(
            when (mode) {
                CameraTranslateMode.LIVE -> "Live Translate · reads text and translates automatically when the view is steady."
                CameraTranslateMode.SCAN -> "Scan & Translate · capture a still image or choose a photo."
                CameraTranslateMode.MENU -> "Menu Mode · keeps menu items on separate lines for easier reading."
            },
            color = YellowText
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            CameraModeButton(mode == CameraTranslateMode.LIVE, "Live", Modifier.weight(1f)) { mode = CameraTranslateMode.LIVE }
            CameraModeButton(mode == CameraTranslateMode.SCAN, "Scan", Modifier.weight(1f)) { mode = CameraTranslateMode.SCAN }
            CameraModeButton(mode == CameraTranslateMode.MENU, "Menu", Modifier.weight(1f)) { mode = CameraTranslateMode.MENU }
        }
        if (cameraPermission) {
            Box(
                Modifier.fillMaxWidth().height(245.dp).clip(RoundedCornerShape(14.dp))
            ) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).also {
                            it.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            previewView = it
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                val overlayTranslation = s.result?.result.orEmpty()
                if (overlayTranslation.isNotBlank()) {
                    Text(
                        overlayTranslation,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.78f))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        } else {
            Box(
                Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp))
                    .background(Color.Black).padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Camera permission is not enabled.", color = Color.White)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (!cameraPermission) {
                MintButton("Enable camera", Modifier.weight(1f)) { permissionLauncher.launch(Manifest.permission.CAMERA) }
            } else {
                MintButton(if (mode == CameraTranslateMode.LIVE) "Live OCR" else "Capture & read", Modifier.weight(1f)) {
                    val bitmap = previewView?.bitmap
                    if (bitmap == null) status = "Camera image is not ready yet."
                    else {
                        status = "Reading camera image…"
                        recognizeBitmap(latinRecognizer, chineseRecognizer, bitmap) { rawText, blocks ->
                            recognizedText = formatOcrText(rawText, blocks, mode == CameraTranslateMode.MENU)
                            if (recognizedText.isBlank()) status = "No text found. Move closer and try again."
                            else {
                                source = guessCameraLanguage(recognizedText, source)
                                status = if (mode == CameraTranslateMode.MENU) "Menu text separated into lines." else "Scan complete. Review the text below."
                            }
                        }
                    }
                }
            }
            MintButton("Choose photo", Modifier.weight(1f)) { imagePicker.launch("image/*") }
        }
        Text(status, color = YellowText)
        Text(if (mode == CameraTranslateMode.LIVE) "Detected source language" else "Text language", color = YellowText)
        LangPicker(source, Modifier.fillMaxWidth()) { source = it }
        OutlinedTextField(
            value = recognizedText,
            onValueChange = { recognizedText = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 10,
            label = { Text("Recognised text") },
            placeholder = { Text("Recognised words will appear here…") }
        )
        MintButton("Translate recognised text", Modifier.fillMaxWidth()) {
            if (recognizedText.isBlank()) status = "Scan or choose a photo first."
            else onTranslate(recognizedText.trim(), source)
        }
        if (s.busy) Text("Translating…", color = YellowText)
        if (s.error.isNotBlank()) Text(s.error, color = Color(0xFFFF7777))
        s.result?.let { result ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF171717)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Translation", color = YellowText)
                if (result.de.isNotBlank()) Text("German: ${result.de}", color = Color.White)
                if (result.en.isNotBlank()) Text("English: ${result.en}", color = Color.White)
                if (result.zh.isNotBlank()) {
                    Text("简体中文: ${result.zh}", color = Color.White)
                    Text("繁體中文: ${ChineseScriptConverter.toTraditional(result.zh)}", color = Color.White)
                    Text("Pinyin: ${result.py}", color = Color(0xFF9BD9B5))
                }
            }
        }
        Text(
            "OCR runs on-device. Latin and Chinese recognition models are downloaded by Google Play services on first use. Translation uses your installed offline model when available.",
            color = Color.LightGray
        )
    }
}

@Composable
private fun CameraModeButton(selected: Boolean, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(9.dp))
            .background(if (selected) DarkGreen else MintBtn)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.TextButton(onClick = onClick) {
            Text(label, color = if (selected) YellowText else InkBlack)
        }
    }
}

private fun recognizeBitmap(
    latin: TextRecognizer,
    chinese: TextRecognizer,
    bitmap: Bitmap,
    onResult: (String, List<MlText.TextBlock>) -> Unit
) {
    recognizeBoth(latin, chinese, InputImage.fromBitmap(bitmap, 0), onResult)
}

private fun recognizeBoth(
    latin: TextRecognizer,
    chinese: TextRecognizer,
    image: InputImage,
    onResult: (String, List<MlText.TextBlock>) -> Unit
) {
    val latinTask = latin.process(image)
    val chineseTask = chinese.process(image)
    Tasks.whenAllComplete(latinTask, chineseTask).addOnCompleteListener {
        val latinResult = runCatching { latinTask.result }.getOrNull()
        val chineseResult = runCatching { chineseTask.result }.getOrNull()
        val best = when {
            chineseResult != null && chineseResult.text.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN } -> chineseResult
            latinResult != null && latinResult.text.isNotBlank() -> latinResult
            else -> chineseResult ?: latinResult
        }
        onResult(best?.text.orEmpty(), best?.textBlocks.orEmpty())
    }
}

private fun formatOcrText(
    rawText: String,
    blocks: List<MlText.TextBlock>,
    menuMode: Boolean
): String {
    if (menuMode) {
        return blocks.joinToString("\n\n") { block ->
            block.lines.joinToString("\n") { line -> line.text }
        }.ifBlank { rawText }
    }
    return blocks.joinToString("\n") { block ->
        block.lines.joinToString(" ") { line -> line.text }
    }.ifBlank { rawText }
}

private fun guessCameraLanguage(text: String, fallback: Lang): Lang {
    val han = text.filter { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }
    if (han.isNotEmpty()) {
        val traditionalMarkers = setOf('這', '個', '嗎', '們', '為', '沒', '發', '後', '裡', '與', '從', '說', '國', '門', '車', '學')
        return if (han.any { it in traditionalMarkers } || fallback == Lang.ZH_HANT) Lang.ZH_HANT else Lang.ZH
    }
    return LanguageDetector.detect(text).language
        ?.takeIf { it == Lang.DE || it == Lang.EN }
        ?: fallback
}
