package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.products.domain.models.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface JpaProductRepository : JpaRepository<Product, Long> {
    fun findByNameContainingIgnoreCase(name: String, pageable: Pageable): Page<Product>

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.images")
    fun findAllWithImages(): List<Product>


    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.images WHERE p.id = :id")
    fun findByIdWithImages(id: Long): Product

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.images WHERE p.id IN :ids")
    fun findAllByIdWithImages(ids: List<Long>): Set<Product>

    @EntityGraph(attributePaths = ["images"])
    override fun findAll(pageable: Pageable): Page<Product>
}