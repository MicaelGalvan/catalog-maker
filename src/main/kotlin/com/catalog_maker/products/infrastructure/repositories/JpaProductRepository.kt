package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.products.domain.models.Product
import org.springframework.data.jpa.repository.JpaRepository

interface JpaProductRepository : JpaRepository<Product, Long> {
    fun findByNameContainingIgnoreCase(name: String): List<Product>
}