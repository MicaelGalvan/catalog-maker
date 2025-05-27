package com.catalog_maker.products.domain.contracts

import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.models.Product

interface ProductRepository {
    fun save(product: Product): Product
    fun findById(id: Long): Product?
    fun findAll(): List<ListProductDto>
    fun findByNameContainingIgnoreCase(name: String): List<Product>
}
