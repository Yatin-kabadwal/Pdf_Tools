package com.pdftools.app.ui.screens.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

enum class ScanMode { COLOR, GRAYSCALE, BLACK_WHITE }
enum class ScanOrientation { PORTRAIT, LANDSCAPE }

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onImageCaptured: (Bitmap) -> Unit,
    captureController: CaptureController,
    flashEnabled: Boolean,
    scanMode: ScanMode,
    scanOrientation: ScanOrientation
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(flashEnabled) {
        startCamera(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            onImageCaptured = { bitmap ->
                val processed = processImage(bitmap, scanMode, scanOrientation)
                onImageCaptured(processed)
            },
            captureController = captureController,
            flashEnabled = flashEnabled
        )
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

class CaptureController {
    var capture: (() -> Unit)? = null
    fun takePicture() { capture?.invoke() }
}

fun processImage(
    bitmap: Bitmap,
    mode: ScanMode,
    orientation: ScanOrientation
): Bitmap {
    var result = bitmap

    // Apply orientation
    if (orientation == ScanOrientation.LANDSCAPE && bitmap.height > bitmap.width) {
        val matrix = Matrix().apply { postRotate(90f) }
        result = Bitmap.createBitmap(result, 0, 0, result.width, result.height, matrix, true)
    } else if (orientation == ScanOrientation.PORTRAIT && bitmap.width > bitmap.height) {
        val matrix = Matrix().apply { postRotate(-90f) }
        result = Bitmap.createBitmap(result, 0, 0, result.width, result.height, matrix, true)
    }

    // Apply color mode
    result = when (mode) {
        ScanMode.COLOR -> result
        ScanMode.GRAYSCALE -> applyGrayscale(result)
        ScanMode.BLACK_WHITE -> applyBlackAndWhite(result)
    }

    return result
}

fun applyGrayscale(src: Bitmap): Bitmap {
    val result = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(result)
    val paint = Paint()
    val matrix = ColorMatrix().apply { setSaturation(0f) }
    paint.colorFilter = ColorMatrixColorFilter(matrix)
    canvas.drawBitmap(src, 0f, 0f, paint)
    return result
}

fun applyBlackAndWhite(src: Bitmap): Bitmap {
    val grayscale = applyGrayscale(src)
    val result = Bitmap.createBitmap(grayscale.width, grayscale.height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(result)
    val paint = Paint()
    // High contrast B&W
    val matrix = ColorMatrix(floatArrayOf(
        4f, 0f, 0f, 0f, -200f,
        0f, 4f, 0f, 0f, -200f,
        0f, 0f, 4f, 0f, -200f,
        0f, 0f, 0f, 1f, 0f
    ))
    paint.colorFilter = ColorMatrixColorFilter(matrix)
    canvas.drawBitmap(grayscale, 0f, 0f, paint)
    return result
}

private fun startCamera(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    onImageCaptured: (Bitmap) -> Unit,
    captureController: CaptureController,
    flashEnabled: Boolean
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    val executor = Executors.newSingleThreadExecutor()

    cameraProviderFuture.addListener({
        val cameraProvider = cameraProviderFuture.get()
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setFlashMode(if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
            .build()

        captureController.capture = {
            imageCapture.takePicture(executor,
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        val buffer = image.planes[0].buffer
                        val bytes = ByteArray(buffer.remaining())
                        buffer.get(bytes)
                        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        val matrix = Matrix().apply {
                            postRotate(image.imageInfo.rotationDegrees.toFloat())
                        }
                        val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
                        image.close()
                        onImageCaptured(rotated)
                    }
                    override fun onError(e: ImageCaptureException) { e.printStackTrace() }
                })
        }
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview, imageCapture
            )
        } catch (e: Exception) { e.printStackTrace() }
    }, ContextCompat.getMainExecutor(context))
}