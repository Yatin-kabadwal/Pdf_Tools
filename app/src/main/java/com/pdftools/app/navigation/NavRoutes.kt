package com.pdftools.app.navigation

object NavRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TOOLS = "tools"
    const val HISTORY = "history"
    const val IMAGE_TO_PDF = "image_to_pdf"
    const val MERGE_PDF = "merge_pdf"
    const val COMPRESS_PDF = "compress_pdf"
    const val SCANNER = "scanner"
    const val SPLIT_PDF = "split_pdf"
    const val ROTATE_PDF = "rotate_pdf"
    const val PDF_VIEWER = "pdf_viewer/{filePath}"

    fun pdfViewer(filePath: String): String {
        val encoded = java.net.URLEncoder.encode(filePath, "UTF-8")
        return "pdf_viewer/$encoded"
    }
}