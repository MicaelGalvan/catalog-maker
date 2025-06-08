package com.catalog_maker.products.domain.contracts

import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.models.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ProductRepository {
    fun save(product: Product): Product
    fun findById(id: Long): Product?
    fun findAll(pageable: Pageable): Page<ListProductDto>
    fun findAllWithImages() : List<Product>
    fun findByIdWithImages(id: Long): Product
    fun findAllByIdWithImages(ids: List<Long>): List<Product>
    fun findByNameContainingIgnoreCase(name: String,pageable: Pageable): Page<ListProductDto>
    fun deleteById(id: Long)
}
