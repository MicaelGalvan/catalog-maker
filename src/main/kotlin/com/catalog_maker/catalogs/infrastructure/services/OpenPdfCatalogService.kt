package com.catalog_maker.catalogs.infrastructure.services

import com.catalog_maker.catalogs.domain.contracts.CatalogService
import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.springframework.stereotype.Service
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.net.URL
import javax.imageio.ImageIO

@Service
class OpenPdfCatalogService : CatalogService {
    private val imageCache = mutableMapOf<String, ByteArray>()
    private val fallbackImageBytes: ByteArray by lazy {
        try {
            ImageIO.scanForPlugins()
            val img: BufferedImage = ImageIO.read(URL("https://res.cloudinary.com/dwz22guma/image/upload/v1749646307/default_rnkizc.png"))
            val resized = resizeImage(img, 150, 150)
            ByteArrayOutputStream().use { out ->
                ImageIO.write(resized, "png", out)
                out.toByteArray()
            }
        } catch (e: Exception) {
            throw RuntimeException("No se pudo cargar la imagen por defecto desde la URL", e)
        }
    }

    override fun generatePdf(products: List<CatalogCategorySection>): ByteArrayOutputStream {
        val out = ByteArrayOutputStream()
        val document = Document(PageSize.A4, 36f, 36f, 36f, 36f)
        val writer = PdfWriter.getInstance(document, out).apply { setFullCompression() }
        document.open()

        // Fuentes profesionales
        val titleFont = Font(Font.HELVETICA, 20f, Font.BOLD, Color(33, 37, 41))
        val categoryFont = Font(Font.HELVETICA, 16f, Font.BOLD, Color(60, 60, 60))
        val nameFont = Font(Font.HELVETICA, 10f, Font.BOLD, Color.BLACK)
        val descFont = Font(Font.HELVETICA, 8f, Font.NORMAL, Color.DARK_GRAY)
        val defaultImageSize = 80f

        // Portada
        document.add(
            Paragraph("Catálogo de Productos", titleFont).apply {
                alignment = Element.ALIGN_CENTER
                spacingAfter = 20f
            }
        )

        products.sortedBy { it.order }
            .forEach { section ->
                addCategorySection(document, writer, section, categoryFont, nameFont, descFont, defaultImageSize)
            }

        document.close()
        return out
    }

    private fun ensureSpaceForHeader(
        document: Document,
        writer: PdfWriter,
        categoryFont: Font,
        defaultImageSize: Float
    ) {
        val currentPos = writer.getVerticalPosition(true)
        val headerHeight = categoryFont.size + 12f /*padding*/ + defaultImageSize + 6f /*row padding*/
        if (currentPos < headerHeight) {
            document.newPage()
        }
    }

    private fun addCategorySection(
        document: Document,
        writer: PdfWriter,
        section: CatalogCategorySection,
        categoryFont: Font,
        nameFont: Font,
        descFont: Font,
        defaultImageSize: Float
    ) {
        // Asegura que haya espacio para header + al menos una fila
        ensureSpaceForHeader(document, writer, categoryFont, defaultImageSize)

        // Construir tabla con header (título + separador) y productos
        val table = PdfPTable(4).apply {
            widthPercentage = 100f
            setWidths(FloatArray(4) { 1f })
            headerRows = 2
        }

        // Header fila 1: título de la categoría (colspan=4)
        val titleCell = PdfPCell(Paragraph(section.categoryName, categoryFont)).apply {
            colspan = 4
            border = Rectangle.NO_BORDER
            paddingBottom = 6f
            horizontalAlignment = Element.ALIGN_LEFT
        }
        table.addCell(titleCell)

        // Header fila 2: línea separadora (colspan=4)
        val sepCell = PdfPCell().apply {
            colspan = 4
            border = Rectangle.BOTTOM
            borderWidthBottom = 1f
            paddingBottom = 8f
        }
        table.addCell(sepCell)

        // Agregar todos los productos, en celdas normales
        section.products.forEach { product ->
            table.addCell(buildProductCell(product, nameFont, descFont, defaultImageSize))
        }
        // Rellenar última fila si hace falta
        val rem = section.products.size % 4
        if (rem != 0) repeat(4 - rem) {
            table.addCell(PdfPCell().apply { border = Rectangle.NO_BORDER })
        }

        document.add(table)
    }

    private fun buildProductCell(
        product: com.catalog_maker.catalogs.domain.models.CatalogProduct,
        nameFont: Font,
        descFont: Font,
        defaultImageSize: Float
    ): PdfPCell {
        val card = PdfPTable(1).apply {
            widthPercentage = 100f
            defaultCell.apply {
                border = Rectangle.NO_BORDER
                setPadding(4f)
                horizontalAlignment = Element.ALIGN_CENTER
            }
        }

        // Imagen
        val imageBytes = loadImageBytes(product.imageUrl)
        val img = Image.getInstance(imageBytes).apply {
            alignment = Image.ALIGN_CENTER
            scaleToFit(defaultImageSize, defaultImageSize)
        }
        card.addCell(PdfPCell(img).apply {
            border = Rectangle.NO_BORDER
            horizontalAlignment = Element.ALIGN_CENTER
            fixedHeight = defaultImageSize
        })

        // Nombre y descripción
        card.addCell(PdfPCell(Paragraph(product.name, nameFont)).apply {
            border = Rectangle.NO_BORDER
            horizontalAlignment = Element.ALIGN_CENTER
            paddingBottom = 2f
        })
        card.addCell(PdfPCell(Paragraph(product.description, descFont)).apply {
            border = Rectangle.NO_BORDER
            horizontalAlignment = Element.ALIGN_CENTER
            paddingBottom = 4f
        })

        return PdfPCell().apply {
            border = Rectangle.NO_BORDER
            setPadding(6.toFloat())
            horizontalAlignment = Element.ALIGN_CENTER
            verticalAlignment = Element.ALIGN_TOP
            addElement(card)
        }
    }

    private fun loadImageBytes(url: String): ByteArray {
        return imageCache.getOrPut(url) {
            try {
                ImageIO.scanForPlugins()
                val img: BufferedImage = ImageIO.read(URL(url))
                val resized = resizeImage(img, 150, 150)
                ByteArrayOutputStream().use { out ->
                    ImageIO.write(resized, "png", out)
                    out.toByteArray()
                }
            } catch (_: Exception) {
                fallbackImageBytes
            }
        }
    }

    private fun resizeImage(image: BufferedImage, maxWidth: Int, maxHeight: Int): BufferedImage {
        val width = image.width
        val height = image.height
        val scale = minOf(maxWidth.toFloat() / width, maxHeight.toFloat() / height, 1f)
        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()

        val resized = BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB)
        val g2d = resized.createGraphics()
        g2d.drawImage(image, 0, 0, newWidth, newHeight, null)
        g2d.dispose()
        return resized
    }
}