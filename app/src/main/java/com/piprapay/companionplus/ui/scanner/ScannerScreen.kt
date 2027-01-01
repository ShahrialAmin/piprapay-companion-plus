package com.piprapay.companionplus.ui.scanner

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.piprapay.companionplus.ui.miuix.MiuixButton
import com.piprapay.companionplus.ui.miuix.MiuixButtonStyle
import com.piprapay.companionplus.ui.miuix.MiuixIcon
import com.piprapay.companionplus.ui.miuix.MiuixTopBar
import com.piprapay.companionplus.ui.theme.DialogShape
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Photos
import top.yukonga.miuix.kmp.icon.symbol.Scan
import java.util.concurrent.Executors

/**
 * Full-screen QR reader: live camera via CameraX + ZXing, plus gallery image decode.
 * Returns the decoded text (expected format: baseUrl----otp).
 */
@Composable
fun ScannerScreen(onDecoded: (String) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasCameraPermission = it }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        decodeSampled(context, uri, 1600)?.let { bitmap ->
            QrDecoder.fromBitmap(bitmap)?.let(onDecoded)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Column(modifier.fillMaxSize().background(colors.background)) {
        MiuixTopBar(title = "Scan QR", onBack = onClose)

        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(440.dp)
                .clip(DialogShape)
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (hasCameraPermission) {
                CameraQrPreview(onDecoded = onDecoded, modifier = Modifier.fillMaxSize())
                ScanFrameOverlay(Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    MiuixIcon(
                        MiuixIcons.Symbol.Scan,
                        null,
                        Modifier.size(34.dp),
                        tint = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Camera access needed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    MiuixButton(
                        text = "Allow camera",
                        onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        style = MiuixButtonStyle.Tonal,
                    )
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Align the QR code inside the frame",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 14.dp),
            )
            MiuixButton(
                text = "Pick from gallery",
                icon = MiuixIcons.Symbol.Photos,
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * MIUIX scanner frame: four scrim strips dim everything outside the scan
 * window (the camera preview is an AndroidView, so BlendMode.Clear could not
 * composite over it), then brand-coloured corner brackets mark the target.
 */
@Composable
private fun ScanFrameOverlay(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val side = minOf(size.width, size.height) * 0.62f
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f
        val right = left + side
        val bottom = top + side
        val arm = side * 0.16f
        val sw = 4.dp.toPx()
        val scrim = Color.Black.copy(alpha = 0.45f)

        // Dim strips around the window — no overlaps, window stays clear.
        drawRect(scrim, topLeft = Offset.Zero, size = Size(size.width, top))
        drawRect(scrim, topLeft = Offset(0f, bottom), size = Size(size.width, size.height - bottom))
        drawRect(scrim, topLeft = Offset.Zero, size = Size(left, bottom - top))
        drawRect(scrim, topLeft = Offset(right, top), size = Size(size.width - right, bottom - top))

        val tint = colors.primary
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(tint, Offset(x1, y1), Offset(x2, y2), sw, cap = StrokeCap.Round)

        // Four corner brackets
        line(left, top, left + arm, top)
        line(left, top, left, top + arm)
        line(right, top, right - arm, top)
        line(right, top, right, top + arm)
        line(left, bottom, left + arm, bottom)
        line(left, bottom, left, bottom - arm)
        line(right, bottom, right - arm, bottom)
        line(right, bottom, right, bottom - arm)
    }
}

@Composable
private fun CameraQrPreview(onDecoded: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val delivered = remember { mutableStateOf(false) }

    val analyzer = remember {
        ImageAnalysis.Analyzer { proxy: ImageProxy ->
            if (delivered.value) {
                proxy.close()
                return@Analyzer
            }
            val text = QrDecoder.fromYuv(proxy)
            proxy.close()
            if (text != null) {
                delivered.value = true
                onDecoded(text)
            }
        }
    }

    val previewView = remember { PreviewView(context) }
    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { it.setAnalyzer(executor, analyzer) }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            } catch (_: Exception) { /* camera unavailable */ }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (_: Exception) {
                // camera provider unavailable
            }
            executor.shutdown()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

object QrDecoder {

    fun fromYuv(proxy: ImageProxy): String? = try {
        val plane = proxy.planes[0].buffer
        val bytes = ByteArray(plane.remaining())
        plane.get(bytes)
        var source: LuminanceSource = PlanarYUVLuminanceSource(
            bytes,
            proxy.width,
            proxy.height,
            0,
            0,
            proxy.width,
            proxy.height,
            false,
        )
        // Sensor frames arrive rotated on most phones — rotate the luminance source to match.
        val rotation = proxy.imageInfo.rotationDegrees % 360
        if (rotation == 90 || rotation == 270) source = source.rotateCounterClockwise()
        if (rotation == 180) source = source.rotateCounterClockwise().rotateCounterClockwise()
        fromLuminance(source)
    } catch (_: Exception) {
        null
    }

    fun fromBitmap(bitmap: Bitmap): String? = try {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        fromLuminance(RGBLuminanceSource(width, height, pixels))
    } catch (_: Exception) {
        null
    }

    private fun fromLuminance(source: com.google.zxing.LuminanceSource): String? = try {
        val reader = MultiFormatReader()
        reader.setHints(mapOf(DecodeHintType.TRY_HARDER to true))
        reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    } catch (_: NotFoundException) {
        null
    } catch (_: Exception) {
        null
    }
}

private fun decodeSampled(context: Context, uri: Uri, maxDim: Int): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
} catch (_: Exception) {
    null
}
