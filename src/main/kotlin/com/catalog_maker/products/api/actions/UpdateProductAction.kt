package com.catalog_maker.products.api.actions

import com.catalog_maker.products.api.dtos.ProductDto
import com.catalog_maker.products.application.commands.CreateProductCommand
import com.catalog_maker.products.application.commands.UpdateProductCommand
import com.catalog_maker.products.application.handlers.CreateProductHandler
import com.catalog_maker.products.application.handlers.UpdateProductHandler
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/products")
class UpdateProductAction(
    private val updateHandler: UpdateProductHandler,
) {

    @PutMapping("/{id}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun update(
        @PathVariable id: Long,
        @RequestParam name: String,
        @RequestParam description: String,
        @RequestPart(required = false) images: List<MultipartFile>?
    ): ResponseEntity<ProductDto> {
        val cmd = UpdateProductCommand(id, name, description, images ?: emptyList())
        val updated = updateHandler.handle(cmd)
        return ResponseEntity.ok(ProductDto.from(updated))
    }
}
