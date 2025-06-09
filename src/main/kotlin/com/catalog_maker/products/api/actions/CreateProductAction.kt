package com.catalog_maker.products.api.actions

import com.catalog_maker.products.api.dtos.ProductDto
import com.catalog_maker.products.application.commands.CreateProductCommand
import com.catalog_maker.products.application.handlers.CreateProductHandler
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/products")
class CreateProductAction(
    val createHandler: CreateProductHandler,
) {

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun create(
        @RequestParam name: String,
        @RequestParam description: String? = "",
        @RequestPart images: List<MultipartFile>
    ): ResponseEntity<ProductDto> {
        val cmd = CreateProductCommand(name, description, images)
        val prod = createHandler.handle(cmd)
        return ResponseEntity.ok(ProductDto.from(prod))
    }

}
