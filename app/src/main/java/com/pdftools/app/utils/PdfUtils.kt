package com.pdftools.app.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.WriterProperties
import com.itextpdf.kernel.utils.PdfMerger
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.AreaBreak
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.properties.HorizontalAlignment
import com.pdftools.app.data.db.AppDatabase
import com.pdftools.app.data.model.HistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream

object PdfUtils {

    // ────────────────────────────────────────────
    // OUTPUT STREAM
    // Saves to app external files — real path
    // for in-app viewer
    // ────────────────────────────────────────────
    private fun getOutputStream(
        context: Context,
        fileName: String
    ): Pair<OutputStream, String> {
        val appDir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "PDFTools"
        )
        if (!appDir.exists()) appDir.mkdirs()
        val file = File(appDir, "$fileName.pdf")
        return Pair(file.outputStream(), file.absolutePath)
    }

    // ────────────────────────────────────────────
    // COPY TO PUBLIC STORAGE
    // Makes file visible in Files app / file manager
    // Under Documents/PDFTools/
    // ────────────────────────────────────────────
    private fun copyToPublicStorage(
        context: Context,
        sourceFile: File,
        fileName: String
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver      = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.pdf")
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOCUMENTS + "/PDFTools"
                    )
                }
                val uri = resolver.insert(
                    MediaStore.Files.getContentUri("external"),
                    contentValues
                )
                uri?.let {
                    resolver.openOutputStream(it)?.use { out ->
                        sourceFile.inputStream().use { ins -> ins.copyTo(out) }
                    }
                }
            } else {
                val publicDir = File(
                    Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOCUMENTS
                    ),
                    "PDFTools"
                )
                if (!publicDir.exists()) publicDir.mkdirs()
                sourceFile.copyTo(File(publicDir, "$fileName.pdf"), overwrite = true)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ────────────────────────────────────────────
    // SAVE TO HISTORY
    // ────────────────────────────────────────────
    private suspend fun saveToHistory(
        context: Context,
        fileName: String,
        filePath: String,
        toolType: String,
        sizeKb: Long
    ) {
        val dao = AppDatabase.getInstance(context).historyDao()
        dao.insertHistory(
            HistoryEntity(
                fileName   = "$fileName.pdf",
                filePath   = filePath,
                toolType   = toolType,
                fileSizeKb = sizeKb
            )
        )
    }

    // ────────────────────────────────────────────
    // LENIENT PDF READER
    // ────────────────────────────────────────────
    private fun createLenientReader(filePath: String): PdfReader {
        val reader = PdfReader(filePath)
        reader.setUnethicalReading(true)
        return reader
    }

    // ────────────────────────────────────────────
    // IMAGE TO PDF
    // ────────────────────────────────────────────
    suspend fun imagesToPdf(
        context: Context,
        imageUris: List<Uri>,
        fileName: String
    ): String = withContext(Dispatchers.IO) {

        val (outputStream, filePath) = getOutputStream(context, fileName)
        val writer   = PdfWriter(outputStream)
        val pdfDoc   = PdfDocument(writer)
        val document = Document(pdfDoc, PageSize.A4)
        document.setMargins(20f, 20f, 20f, 20f)

        for ((index, uri) in imageUris.withIndex()) {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)

            val imageData = ImageDataFactory.create(stream.toByteArray())
            val pdfImage  = Image(imageData)

            pdfImage.scaleToFit(
                PageSize.A4.width  - 40f,
                PageSize.A4.height - 40f
            )
            pdfImage.setHorizontalAlignment(HorizontalAlignment.CENTER)
            document.add(pdfImage)

            if (index < imageUris.size - 1) {
                document.add(AreaBreak())
            }
        }

        document.close()

        // Copy to public Documents/PDFTools — visible in file manager
        copyToPublicStorage(context, File(filePath), fileName)

        saveToHistory(context, fileName, filePath, "Image to PDF", 0L)
        filePath
    }

    // ────────────────────────────────────────────
    // MERGE PDF
    // Uses Android PdfRenderer — works on ANY PDF
    // ────────────────────────────────────────────
    suspend fun mergePdfs(
        context: Context,
        pdfUris: List<Uri>,
        fileName: String
    ): String = withContext(Dispatchers.IO) {

        val (outputStream, filePath) = getOutputStream(context, fileName)
        val writer   = PdfWriter(outputStream)
        val pdfDoc   = PdfDocument(writer)
        val document = Document(pdfDoc, PageSize.A4)
        document.setMargins(0f, 0f, 0f, 0f)

        for (uri in pdfUris) {
            val tempFile = File(
                context.cacheDir,
                "merge_render_${System.currentTimeMillis()}.pdf"
            )
            context.contentResolver.openInputStream(uri)?.use { ins ->
                tempFile.outputStream().use { out -> ins.copyTo(out) }
            }

            try {
                val fd = android.os.ParcelFileDescriptor.open(
                    tempFile,
                    android.os.ParcelFileDescriptor.MODE_READ_ONLY
                )
                val renderer = android.graphics.pdf.PdfRenderer(fd)

                for (i in 0 until renderer.pageCount) {
                    val page = renderer.openPage(i)

                    val scale        = 2.0f
                    val bitmapWidth  = (page.width  * scale).toInt()
                    val bitmapHeight = (page.height * scale).toInt()

                    val bitmap = android.graphics.Bitmap.createBitmap(
                        bitmapWidth, bitmapHeight,
                        android.graphics.Bitmap.Config.ARGB_8888
                    )
                    bitmap.eraseColor(android.graphics.Color.WHITE)
                    page.render(
                        bitmap, null, null,
                        android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_PRINT
                    )
                    page.close()

                    val stream = ByteArrayOutputStream()
                    bitmap.compress(
                        android.graphics.Bitmap.CompressFormat.JPEG,
                        95, stream
                    )
                    bitmap.recycle()

                    val imageData = ImageDataFactory.create(stream.toByteArray())
                    val pdfImage  = Image(imageData)
                    val pageSize  = PageSize(
                        page.width.toFloat(),
                        page.height.toFloat()
                    )
                    pdfDoc.addNewPage(pageSize)
                    pdfImage.setFixedPosition(pdfDoc.numberOfPages, 0f, 0f)
                    pdfImage.scaleToFit(
                        page.width.toFloat(),
                        page.height.toFloat()
                    )
                    document.add(pdfImage)
                }

                renderer.close()
                fd.close()
            } catch (e: Exception) {
                tempFile.delete()
                document.close()
                throw Exception("Failed to process PDF.\nDetails: ${e.message}")
            }
            tempFile.delete()
        }

        document.close()

        // Copy to public Documents/PDFTools
        copyToPublicStorage(context, File(filePath), fileName)

        saveToHistory(context, fileName, filePath, "Merge PDF", 0L)
        filePath
    }

    // ────────────────────────────────────────────
    // COMPRESS PDF
    // ────────────────────────────────────────────
    suspend fun compressPdf(
        context: Context,
        pdfUri: Uri,
        fileName: String,
        quality: Int = 50
    ): String = withContext(Dispatchers.IO) {

        val tempInput = File(
            context.cacheDir,
            "compress_input_${System.currentTimeMillis()}.pdf"
        )
        context.contentResolver.openInputStream(pdfUri)?.use { ins ->
            tempInput.outputStream().use { out -> ins.copyTo(out) }
        }

        val (outputStream, filePath) = getOutputStream(context, fileName)
        val writerProperties = WriterProperties()
            .setCompressionLevel(9)
            .useSmartMode()

        val reader = createLenientReader(tempInput.absolutePath)
        val writer = PdfWriter(outputStream, writerProperties)
        val pdfDoc = PdfDocument(reader, writer)

        for (i in 1..pdfDoc.numberOfPages) {
            val page = pdfDoc.getPage(i)
            val resourcesDic = page.getPdfObject()
                .getAsDictionary(
                    com.itextpdf.kernel.pdf.PdfName.Resources
                ) ?: continue
            val xObjects = resourcesDic
                .getAsDictionary(
                    com.itextpdf.kernel.pdf.PdfName.XObject
                ) ?: continue

            for (key in xObjects.keySet()) {
                val xObjStream = xObjects.getAsStream(key) ?: continue
                val subtype = xObjStream.getAsName(
                    com.itextpdf.kernel.pdf.PdfName.Subtype
                )
                if (com.itextpdf.kernel.pdf.PdfName.Image == subtype) {
                    try {
                        val imageBytes = xObjStream.getBytes(true)
                        val bitmap = BitmapFactory.decodeByteArray(
                            imageBytes, 0, imageBytes.size
                        )
                        if (bitmap != null) {
                            val compressed = ByteArrayOutputStream()
                            bitmap.compress(
                                Bitmap.CompressFormat.JPEG,
                                quality, compressed
                            )
                            xObjStream.setData(compressed.toByteArray(), false)
                            xObjStream.put(
                                com.itextpdf.kernel.pdf.PdfName.Filter,
                                com.itextpdf.kernel.pdf.PdfName.DCTDecode
                            )
                            xObjStream.put(
                                com.itextpdf.kernel.pdf.PdfName.Width,
                                com.itextpdf.kernel.pdf.PdfNumber(bitmap.width)
                            )
                            xObjStream.put(
                                com.itextpdf.kernel.pdf.PdfName.Height,
                                com.itextpdf.kernel.pdf.PdfNumber(bitmap.height)
                            )
                        }
                    } catch (ignored: Exception) { }
                }
            }
        }

        pdfDoc.close()
        tempInput.delete()

        // Copy to public Documents/PDFTools
        copyToPublicStorage(context, File(filePath), fileName)

        saveToHistory(context, fileName, filePath, "Compress PDF", 0L)
        filePath
    }

    // ────────────────────────────────────────────
    // SPLIT PDF
    // ────────────────────────────────────────────
    suspend fun splitPdf(
        context: Context,
        pdfUri: Uri,
        fileName: String,
        fromPage: Int,
        toPage: Int
    ): String = withContext(Dispatchers.IO) {

        val tempInput = File(
            context.cacheDir,
            "split_input_${System.currentTimeMillis()}.pdf"
        )
        context.contentResolver.openInputStream(pdfUri)?.use { ins ->
            tempInput.outputStream().use { out -> ins.copyTo(out) }
        }

        val (outputStream, filePath) = getOutputStream(context, fileName)

        val reader  = createLenientReader(tempInput.absolutePath)
        val writer  = PdfWriter(outputStream)
        val srcDoc  = PdfDocument(reader)
        val destDoc = PdfDocument(writer)

        val safeFrom = fromPage.coerceIn(1, srcDoc.numberOfPages)
        val safeTo   = toPage.coerceIn(safeFrom, srcDoc.numberOfPages)

        srcDoc.copyPagesTo(safeFrom, safeTo, destDoc)
        destDoc.close()
        srcDoc.close()
        tempInput.delete()

        // Copy to public Documents/PDFTools
        copyToPublicStorage(context, File(filePath), fileName)

        saveToHistory(context, fileName, filePath, "Split PDF", 0L)
        filePath
    }

    // ────────────────────────────────────────────
    // ROTATE PDF
    // ────────────────────────────────────────────
    suspend fun rotatePdf(
        context: Context,
        pdfUri: Uri,
        fileName: String,
        degrees: Int
    ): String = withContext(Dispatchers.IO) {

        val tempInput = File(
            context.cacheDir,
            "rotate_input_${System.currentTimeMillis()}.pdf"
        )
        context.contentResolver.openInputStream(pdfUri)?.use { ins ->
            tempInput.outputStream().use { out -> ins.copyTo(out) }
        }

        val (outputStream, filePath) = getOutputStream(context, fileName)

        val reader = createLenientReader(tempInput.absolutePath)
        val writer = PdfWriter(outputStream)
        val pdfDoc = PdfDocument(reader, writer)

        for (i in 1..pdfDoc.numberOfPages) {
            val page    = pdfDoc.getPage(i)
            val current = page.pdfObject
                .getAsNumber(com.itextpdf.kernel.pdf.PdfName.Rotate)
                ?.intValue() ?: 0
            page.pdfObject.put(
                com.itextpdf.kernel.pdf.PdfName.Rotate,
                com.itextpdf.kernel.pdf.PdfNumber((current + degrees) % 360)
            )
        }

        pdfDoc.close()
        tempInput.delete()

        // Copy to public Documents/PDFTools
        copyToPublicStorage(context, File(filePath), fileName)

        saveToHistory(context, fileName, filePath, "Rotate PDF", 0L)
        filePath
    }
}