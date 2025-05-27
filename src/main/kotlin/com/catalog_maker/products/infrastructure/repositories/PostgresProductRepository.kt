package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Product
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
class PostgresProductRepository(
    val repo: JpaProductRepository
) : ProductRepository {
    override fun save(product: Product) = repo.save(product)
    override fun findById(id: Long): Product? = repo.findById(id).orElse(null)
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.images")
    override fun findAll() : List<Product> = repo.findAll()
}

