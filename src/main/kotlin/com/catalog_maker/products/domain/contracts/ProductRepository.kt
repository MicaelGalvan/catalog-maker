package com.catalog_maker.products.domain.contracts

import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.models.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ProductRepository {
    fun save(product: Product): Product
    fun findById(id: Long): ListProductDto?
    fun findAll(pageable: Pageable): Page<ListProductDto>
    fun findAllWithImages() : List<ListProductDto>
    fun findByIdWithImages(id: Long): ListProductDto
    fun findAllByIdWithImages(ids: List<Long>): List<ListProductDto>
    fun findByNameContainingIgnoreCase(name: String,pageable: Pageable): Page<ListProductDto>
    fun deleteById(id: Long)
}
