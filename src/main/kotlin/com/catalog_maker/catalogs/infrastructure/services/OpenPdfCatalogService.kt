package com.catalog_maker.catalogs.infrastructure.services

import com.catalog_maker.catalogs.domain.contracts.CatalogService
import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import com.lowagie.text.pdf.draw.LineSeparator
import org.springframework.stereotype.Service
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URL
import javax.imageio.ImageIO

@Service
class OpenPdfCatalogService : CatalogService {

    override fun generatePdf(products: List<CatalogCategorySection>): ByteArrayOutputStream {
        val out = ByteArrayOutputStream()
        val document = Document(PageSize.A4, 36f, 36f, 36f, 36f)
        PdfWriter.getInstance(document, out)
        document.open()

        // Fuentes profesionales
        val titleFont = Font(Font.HELVETICA, 20f, Font.BOLD, Color(33, 37, 41))
        val categoryFont = Font(Font.HELVETICA, 16f, Font.BOLD, Color(60, 60, 60))
        val nameFont = Font(Font.HELVETICA, 10f, Font.BOLD, Color.BLACK)
        val descFont = Font(Font.HELVETICA, 8f, Font.NORMAL, Color.DARK_GRAY)

        // Título general
        val title = Paragraph("Catálogo de Productos", titleFont).apply {
            alignment = Element.ALIGN_CENTER
            spacingAfter = 20f
        }
        document.add(title)

        // Flujo continuo sin saltos de página por sección
        products.sortedBy { it.order }.forEach { section ->
            // Subtítulo de categoría
            val categoryTitle = Paragraph(section.categoryName, categoryFont).apply {
                alignment = Element.ALIGN_LEFT
                spacingBefore = 12f
                spacingAfter = 6f
            }
            document.add(categoryTitle)
            document.add(LineSeparator().apply { lineColor = Color(200, 200, 200) })

            // Espacio antes de tabla
            document.add(Paragraph(" "))

            // Tabla con 4 columnas
            val columns = 4
            val table = PdfPTable(columns).apply {
                widthPercentage = 100f
                setWidths(FloatArray(columns) { 1f })
                horizontalAlignment = Element.ALIGN_CENTER
            }
            // Alineación vertical/horizontal y ascender/descender en celdas por defecto
            table.defaultCell.horizontalAlignment = Element.ALIGN_CENTER
            table.defaultCell.verticalAlignment = Element.ALIGN_TOP
            table.defaultCell.setUseAscender(true)
            table.defaultCell.setUseDescender(true)

            section.products.forEach { product ->
                val cell = PdfPCell().apply {
                    border = Rectangle.NO_BORDER
                    backgroundColor = Color(0,0,0,0)
                    setPadding(6f)
                    setUseAscender(true)
                    setUseDescender(true)
                    horizontalAlignment = Element.ALIGN_CENTER
                    verticalAlignment = Element.ALIGN_TOP
                }
                // Tarjeta interna sin borde adicional
                val card = PdfPTable(1).apply {
                    widthPercentage = 100f
                    defaultCell.border = Rectangle.NO_BORDER
                    defaultCell.setPadding(4f)
                    defaultCell.horizontalAlignment = Element.ALIGN_CENTER
                }

                // Imagen con tamaño uniforme
                val defaultImageSize = 80f
                val defaultImage = try {
                    val imageBytes = convertWebPToPng(URL(product.imageUrl))
                    Image.getInstance(imageBytes).apply {
                        alignment = Image.ALIGN_CENTER
                        scaleToFit(defaultImageSize, defaultImageSize)
                    }
                } catch (_: Exception) {
                    val fallbackStream = javaClass.getResourceAsStream("/images/default.png")
                        ?: throw RuntimeException("Imagen por defecto no encontrada en /images/default.png")

                    Image.getInstance(fallbackStream.readBytes()).apply {
                        alignment = Image.ALIGN_CENTER
                        scaleToFit(defaultImageSize, defaultImageSize)
                    }
                }
                card.addCell(PdfPCell(defaultImage).apply {
                    border = Rectangle.NO_BORDER
                    horizontalAlignment = Element.ALIGN_CENTER
                    fixedHeight = defaultImageSize // altura uniforme para celda de imagen
                })

                // Nombre
                card.addCell(PdfPCell(Paragraph(product.name, nameFont)).apply {
                    border = Rectangle.NO_BORDER
                    horizontalAlignment = Element.ALIGN_CENTER
                    setPaddingBottom(2f)
                })
                // Descripción
                card.addCell(PdfPCell(Paragraph(product.description, descFont)).apply {
                    border = Rectangle.NO_BORDER
                    horizontalAlignment = Element.ALIGN_CENTER
                    setPaddingBottom(4f)
                })

                cell.addElement(card)
                table.addCell(cell)
            }

            // Rellenar celdas si hace falta
            val rem = section.products.size % columns
            if (rem != 0) repeat(columns - rem) {
                table.addCell(PdfPCell().apply { border = Rectangle.NO_BORDER })
            }

            document.add(table)
        }

        document.close()
        return out
    }

    private fun convertWebPToPng(url: URL): ByteArray {
        return try {
            ImageIO.scanForPlugins()
            val img: BufferedImage = ImageIO.read(url)
            val outStream = ByteArrayOutputStream()
            ImageIO.write(img, "png", outStream)
            outStream.toByteArray()
        } catch (e: IOException) {
            throw RuntimeException("Error reading image", e)
        }
    }
}