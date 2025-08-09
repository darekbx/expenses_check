package com.darekbx.expensescheck.modules.pdfexport

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.Options
import androidx.core.graphics.createBitmap
import coil3.request.CachePolicy

data class PdfPageRequest(val pdfRenderer: PdfRenderer, val pageIndex: Int)

class PdfPageFetcher(
    private val request: PdfPageRequest,
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        var bitmap: Bitmap? = null

        request.pdfRenderer.openPage(request.pageIndex).use { page ->
            bitmap = createBitmap(page.width, page.height)
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        }

        return bitmap?.let {
            ImageFetchResult(
                image = it.asImage(),
                isSampled = false,
                dataSource = DataSource.DISK
            )
        }
    }

    class Factory : Fetcher.Factory<PdfPageRequest> {
        override fun create(
            data: PdfPageRequest,
            options: Options,
            imageLoader: ImageLoader
        ): Fetcher {
            return PdfPageFetcher(data)
        }
    }

    companion object {
        fun createPdfImageLoader(context: Context): ImageLoader {
            return ImageLoader.Builder(context)
                .components { add(Factory()) }
                .diskCachePolicy(CachePolicy.DISABLED)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .networkCachePolicy(CachePolicy.DISABLED)
                .build()
        }
    }
}
