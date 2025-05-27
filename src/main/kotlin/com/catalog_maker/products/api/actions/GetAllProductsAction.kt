package com.catalog_maker.products.api.actions

import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.contracts.ProductRepository
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class GetAllProductsAction(
    private val productService: ProductRepository
) {

    @GetMapping()
    @Transactional(readOnly = true)
    fun getAllProducts(): ResponseEntity<List<ListProductDto>> {
        val products = productService.findAll()
        return ResponseEntity.ok(products)
    }
}
