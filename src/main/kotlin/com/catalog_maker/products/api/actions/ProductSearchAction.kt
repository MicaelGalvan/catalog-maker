package com.catalog_maker.products.api.actions


import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.models.Product
import com.catalog_maker.products.infrastructure.services.ProductCategoryService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class ProductSearchAction(
    private val productCategoryService: ProductCategoryService
) {

    @GetMapping("/search")
    fun findProductsByName(
        @RequestParam name: String
    ): List<ListProductDto> {
        return productCategoryService.findProductsByName(name)
    }
}