@file:OptIn(ExperimentalMaterial3Api::class)

package com.adawat.app.scanner

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PointF
import android.net.Uri
import android.widget.Toast
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.ui.components.AdawatTopBar
import com.adawat.app.ui.components.PermissionRationale
import com.adawat.app.ui.components.rememberCameraPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun DocumentScannerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val permission = rememberCameraPermission()

    val pages = remember { mutableStateListOf<File>() }
    var pendingPhoto by remember { mutableStateOf<File?>(null) }
    var cropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cropping by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var exportResult by remember { mutableStateOf<PdfExportResult?>(null) }

    // Clean temp files left over from an interrupted earlier session.
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.startsWith("scan_") || file.name.startsWith("page_"))) {
                    file.delete()
                }
            }
        }
    }

    // Decode the captured photo off the main thread and prepare the crop screen.
    LaunchedEffect(pendingPhoto) {
        val file = pendingPhoto
        if (file == null) {
            cropBitmap?.let { if (!it.isRecycled) it.recycle() }
            cropBitmap = null
            return@LaunchedEffect
        }
        cropBitmap = null
        val decoded = withContext(Dispatchers.IO) { BitmapUtils.decodeScaled(file, maxDim = 2400) }
        if (decoded == null) {
            withContext(Dispatchers.IO) { file.delete() }
            pendingPhoto = null
            Toast.makeText(context, s.imageReadError, Toast.LENGTH_SHORT).show()
        } else {
            cropBitmap = decoded
        }
    }

    val handleCrop: (List<Offset>) -> Unit = { corners ->
        val source = cropBitmap
        val raw = pendingPhoto
        if (source != null && raw != null && !cropping) {
            cropping = true
            scope.launch {
                val pageFile = File(context.cacheDir, "page_${System.currentTimeMillis()}.jpg")
                val saved = withContext(Dispatchers.IO) {
                    val cropped = try {
                        BitmapUtils.cropToQuad(source, corners.map { PointF(it.x, it.y) })
                    } catch (_: Exception) {
                        null
                    }
                    var ok = false
                    if (cropped != null) {
                        ok = BitmapUtils.saveJpeg(cropped, pageFile, 92)
                        cropped.recycle()
                    }
                    if (ok) {
                        raw.delete()
                    } else {
                        pageFile.delete()
                    }
                    ok
                }
                cropping = false
                if (saved) {
                    pages.add(pageFile)
                    pendingPhoto = null
                } else {
                    Toast.makeText(context, s.cropFailed, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val handleCancelCrop: () -> Unit = {
        val raw = pendingPhoto
        if (raw != null && !cropping) {
            scope.launch {
                withContext(Dispatchers.IO) { raw.delete() }
                pendingPhoto = null
            }
        }
    }

    val handleExport: () -> Unit = {
        if (!exporting && pages.isNotEmpty()) {
            exporting = true
            val files = pages.toList()
            scope.launch {
                val prefix = s.pdfFileNamePrefix
                val result = withContext(Dispatchers.IO) {
                    runCatching { PdfExporter.export(context, files, prefix) }.getOrNull()
                }
                exporting = false
                if (result != null) {
                    withContext(Dispatchers.IO) { files.forEach { it.delete() } }
                    pages.clear()
                    exportResult = result
                } else {
                    Toast.makeText(context, s.pdfFailed, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val rawPhoto = pendingPhoto
    if (rawPhoto != null) {
        val bitmap = cropBitmap
        if (bitmap != null) {
            CropScreen(
                bitmap = bitmap,
                processing = cropping,
                onCancel = handleCancelCrop,
                onConfirm = handleCrop,
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AdawatTopBar(title = s.cropTitle, onBack = handleCancelCrop)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    } else {
        CaptureScreen(
            pagesCount = pages.size,
            exporting = exporting,
            hasPermission = permission.granted,
            onRequestPermission = permission.request,
            onBack = onBack,
            onCaptured = { file -> pendingPhoto = file },
            onExport = handleExport,
        )
    }

    exportResult?.let { result ->
        AlertDialog(
            onDismissRequest = { exportResult = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
            },
            title = {
                Text(
                    text = s.pdfCreatedTitle,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column {
                    Text(s.pdfSavedMessage)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (result.savedToDownloads) {
                            s.pdfLocationDownloads
                        } else {
                            s.pdfLocationAppFolder
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = result.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { sharePdf(context, result.shareUri, s.noShareApp) },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.share)
                }
            },
            dismissButton = {
                TextButton(onClick = { exportResult = null }) {
                    Text(s.done)
                }
            },
        )
    }
}

@Composable
private fun CaptureScreen(
    pagesCount: Int,
    exporting: Boolean,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onBack: () -> Unit,
    onCaptured: (File) -> Unit,
    onExport: () -> Unit,
) {
    val context = LocalContext.current
    val s = LocalStrings.current
    val mono = com.adawat.app.ui.theme.LocalMonochrome.current
    val exportAccent = if (mono) Color.White else Color(0xFF14B8A6)
    val exportOnAccent = if (mono) Color.Black else Color(0xFF042F2E)
    val spinnerColor = if (mono) Color.Black else Color(0xFF0F766E)
    val lifecycleOwner = LocalLifecycleOwner.current

    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var torchAvailable by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    var capturing by remember { mutableStateOf(false) }
    var bindingError by remember { mutableStateOf<String?>(null) }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(hasPermission) {
        if (!hasPermission) {
            onDispose { }
        } else {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            val mainExecutor = ContextCompat.getMainExecutor(context)
            var provider: ProcessCameraProvider? = null

            val listener = Runnable {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    provider = cameraProvider
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    cameraProvider.unbindAll()
                    val boundCamera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture,
                    )
                    camera = boundCamera
                    imageCapture = capture
                    torchAvailable = boundCamera.cameraInfo.hasFlashUnit()
                    bindingError = null
                } catch (_: Exception) {
                    bindingError = s.cameraUnavailable
                }
            }
            cameraProviderFuture.addListener(listener, mainExecutor)

            onDispose {
                try {
                    camera?.cameraControl?.enableTorch(false)
                } catch (_: Exception) {
                }
                try {
                    provider?.unbindAll()
                } catch (_: Exception) {
                }
            }
        }
    }

    LaunchedEffect(torchOn) {
        try {
            camera?.cameraControl?.enableTorch(torchOn)
        } catch (_: Exception) {
        }
    }

    fun capture() {
        val captureUseCase = imageCapture ?: return
        if (capturing || exporting) return
        capturing = true
        captureUseCase.targetRotation = previewView.display?.rotation ?: android.view.Surface.ROTATION_0
        val file = File(context.cacheDir, "scan_${System.currentTimeMillis()}.jpg")
        val options = ImageCapture.OutputFileOptions.Builder(file).build()
        captureUseCase.takePicture(
            options,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    capturing = false
                    onCaptured(file)
                }

                override fun onError(exception: ImageCaptureException) {
                    capturing = false
                    file.delete()
                    Toast.makeText(context, s.captureFailed, Toast.LENGTH_SHORT).show()
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AdawatTopBar(
            title = s.scannerTitle,
            onBack = onBack,
            actions = {
                if (hasPermission) {
                    if (pagesCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = s.pagesCount(pagesCount),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        Spacer(Modifier.width(2.dp))
                    }
                    if (torchAvailable) {
                        IconButton(onClick = { torchOn = !torchOn }) {
                            Icon(
                                imageVector = if (torchOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                contentDescription = s.flash,
                                tint = if (torchOn) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                            )
                        }
                    }
                }
            },
        )

        if (!hasPermission) {
            PermissionRationale(
                message = s.scannerPermissionMessage,
                onRequest = onRequestPermission,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize(),
                )

                // Document framing guide
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-20).dp)
                        .size(width = 300.dp, height = 390.dp)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(16.dp),
                        )
                )

                val error = bindingError
                if (error != null) {
                    Text(
                        text = error,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                            )
                        )
                        .navigationBarsPadding()
                        .padding(top = 36.dp, bottom = 18.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (pagesCount > 0) {
                        Button(
                            onClick = onExport,
                            enabled = !exporting && !capturing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = exportAccent,
                                contentColor = exportOnAccent,
                                disabledContainerColor = exportAccent.copy(alpha = 0.5f),
                                disabledContentColor = exportOnAccent.copy(alpha = 0.7f),
                            ),
                        ) {
                            if (exporting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = exportOnAccent,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(s.creatingPdf, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(s.createPdf(pagesCount), fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .semantics { contentDescription = s.capturePhoto }
                            .clickable(
                                enabled = !capturing && !exporting,
                                role = Role.Button,
                                onClick = { capture() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    if (capturing || exporting) {
                                        Color.White.copy(alpha = 0.55f)
                                    } else {
                                        Color.White
                                    }
                                )
                                .border(3.dp, Color.Black.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (capturing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    color = spinnerColor,
                                    strokeWidth = 3.dp,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = if (pagesCount == 0) {
                            s.scanFirstPageHint
                        } else {
                            s.scanMorePagesHint
                        },
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

private fun sharePdf(context: Context, uri: Uri, errorMessage: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, null))
    } catch (_: Exception) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}
