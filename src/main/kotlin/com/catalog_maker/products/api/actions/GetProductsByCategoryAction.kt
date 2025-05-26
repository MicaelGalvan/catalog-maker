package com.catalog_maker.products.api.actions

import com.catalog_maker.products.domain.models.Product
import com.catalog_maker.products.infrastructure.services.ProductCategoryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class GetProductsByCategoryAction(
    private val productCategoryService: ProductCategoryService
) {

    @GetMapping("/by-category/{categoryId}")
    fun getProductsByCategoryWithDescendants(
        @PathVariable categoryId: Long
    ): ResponseEntity<List<Product>> {
        val products = productCategoryService.getProductsByCategoryAndDescendants(categoryId)
        return ResponseEntity.ok(products)
    }
}
