package com.catalog_maker.catalogs.api.actions

import com.catalog_maker.catalogs.application.handlers.GenerateCatalogHandler
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/catalog")
class GenerateCatalogAction(
    private val handler: GenerateCatalogHandler
) {
    @GetMapping("/pdf")
    fun generate(): ResponseEntity<ByteArrayResource> {
        val pdfStream = handler.handle()

        val resource = ByteArrayResource(pdfStream.toByteArray())

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=catalogo.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(resource)
    }
}
