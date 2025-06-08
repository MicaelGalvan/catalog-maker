package com.catalog_maker.products.api.actions

import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Product
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class GetProductAction(
    private val productService: ProductRepository
) {

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    fun getProduct(
        @PathVariable("id") id: Long
    ): ListProductDto? {
        return productService.findById(id)
    }
}
