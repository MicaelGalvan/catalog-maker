package com.catalog_maker.catalogs.infrastructure.services

import com.catalog_maker.catalogs.domain.contracts.CatalogService
import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.lowagie.text.*
import com.lowagie.text.pdf.*
import com.github.benmanes.caffeine.cache.Caffeine
import okhttp3.OkHttpClient
import okhttp3.Request
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayOutputStream
import java.time.Duration
import java.util.concurrent.Executors
import kotlinx.coroutines.*

@Service
class OpenPdfCatalogService : CatalogService {

    /* ---------- 1.  Recursos reutilizables & thread‑pool  ---------------- */
    private val http = OkHttpClient.Builder()
        .connectTimeout(Duration.ofSeconds(3))
        .readTimeout(Duration.ofSeconds(4))
        .followRedirects(true)
        .build()

    private val imageCache = Caffeine.newBuilder()
        .maximumWeight(100 * 1024 * 1024)           // 100 MB
        .weigher<String, ByteArray> { _, v -> v.size }
        .build<String, ByteArray>()

    // llamamos una sola vez
    companion object { init { javax.imageio.ImageIO.scanForPlugins() } }

    private val ioDispatcher = Executors.newFixedThreadPool(8).asCoroutineDispatcher()

    /* ---------- 2.  API público  ---------------------------------------- */
    override fun generatePdf(products: List<CatalogCategorySection>): ByteArrayOutputStream {
        val out = ByteArrayOutputStream()
        val doc = Document(PageSize.A4, 36f, 36f, 36f, 36f)
        PdfWriter.getInstance(doc, out).setFullCompression()
        doc.open()

        val titleFont    = Font(Font.HELVETICA, 20f, Font.BOLD, Color(33, 37, 41))
        val categoryFont = Font(Font.HELVETICA, 16f, Font.BOLD, Color(60, 60, 60))
        val nameFont     = Font(Font.HELVETICA, 10f, Font.BOLD, Color.BLACK)
        val descFont     = Font(Font.HELVETICA, 8f, Font.NORMAL, Color.DARK_GRAY)
        val imgSize      = 80f

        doc.add(Paragraph("Catálogo de Productos", titleFont).apply {
            alignment = Element.ALIGN_CENTER; spacingAfter = 20f
        })

        /* ---------- 3.  Prefetch de todas las miniaturas en paralelo ------ */
        runBlocking(ioDispatcher) {
            products.flatMap { it.products }
                .map { async { preloadImage(it.imageUrl) } }
                .awaitAll()     // descartamos resultado: ya queda en caché
        }

        /* ---------- 4.  Construcción de secciones (todavía secuencial,       */
        /*       pero ya con todas las imágenes cacheadas)                    */
        products.sortedBy { it.order }.forEach { section ->
            addCategorySection(doc, section, categoryFont, nameFont, descFont, imgSize)
        }

        doc.close()
        return out
    }

    /* ---------- 5.  Helpers  -------------------------------------------- */
    private fun cloudinaryThumb(url: String): String =
        url.replace("/upload/", "/upload/w_150,h_150,c_limit,q_auto,f_auto/")

    private suspend fun preloadImage(url: String): ByteArray = withContext(ioDispatcher) {
        imageCache.get(url) {
            val req = Request.Builder().url(cloudinaryThumb(url)).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) byteArrayOf()
                else resp.body!!.bytes()
            }
        }
    }

    private fun addCategorySection(
        doc: Document,
        section: CatalogCategorySection,
        categoryFont: Font,
        nameFont: Font,
        descFont: Font,
        imgSize: Float
    ) {
        val cols = 3                        // ← ahora son 3 columnas

        val table = PdfPTable(cols).apply {
            widthPercentage = 100f
            setWidths(FloatArray(cols) { 1f })
            headerRows = 2
        }
        table.addCell(PdfPCell(Paragraph(section.categoryName, categoryFont)).apply {
            colspan = cols; border = Rectangle.NO_BORDER; paddingBottom = 6f
        })
        table.addCell(PdfPCell().apply {
            colspan = cols; border = Rectangle.BOTTOM; borderWidthBottom = 1f; paddingBottom = 8f
        })

        // En paralelo, pero limitado a 4 celdas -> PTable no es thread‑safe,
        // así que generamos fuera y luego añadimos.
        section.products
            .parallelStream()
            .map { buildProductCell(it, nameFont, descFont, imgSize) }
            .forEachOrdered { table.addCell(it) }

        val rem = section.products.size % cols
        repeat(if (rem == 0) 0 else cols - rem) { table.addCell(PdfPCell().apply { border = Rectangle.NO_BORDER }) }
        doc.add(table)
    }

    private fun buildProductCell(
        prod: com.catalog_maker.catalogs.domain.models.CatalogProduct,
        nameFont: Font,
        descFont: Font,
        imgSize: Float
    ): PdfPCell {
        val card = PdfPTable(1).apply { widthPercentage = 100f }
        val imgBytes = imageCache.getIfPresent(prod.imageUrl) ?: byteArrayOf()
        if (imgBytes.isNotEmpty()) {
            val img = Image.getInstance(imgBytes).apply { scaleToFit(imgSize, imgSize) }
            card.addCell(PdfPCell(img).apply {
                border = Rectangle.NO_BORDER
                fixedHeight = imgSize
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
            })
        } else {
            card.addCell(PdfPCell().apply {
                border = Rectangle.NO_BORDER
                fixedHeight = imgSize
                horizontalAlignment = Element.ALIGN_CENTER
                verticalAlignment = Element.ALIGN_MIDDLE
            })
        }
        card.addCell(PdfPCell(Paragraph(prod.name, nameFont)).apply {
            border = Rectangle.NO_BORDER
            paddingBottom = 2f
            horizontalAlignment = Element.ALIGN_CENTER
        })

        card.addCell(PdfPCell(Paragraph(prod.description, descFont)).apply {
            border = Rectangle.NO_BORDER
            horizontalAlignment = Element.ALIGN_CENTER
        })
        return PdfPCell(card).apply { border = Rectangle.NO_BORDER; setPadding(6f) }
    }
}
