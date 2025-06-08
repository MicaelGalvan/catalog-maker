package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.products.api.dtos.ImageDto
import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
class PostgresProductRepository(
    val repo: JpaProductRepository
) : ProductRepository {
    override fun save(product: Product) = repo.save(product)

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.images WHERE p.id = :id")
    override fun findById(id: Long): Product? = repo.findById(id).orElse(null)
    override fun findAll(pageable: Pageable): Page<ListProductDto> {
        return repo.findAll(pageable).map { product ->
            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map { image ->
                    ImageDto(
                        id = image.id,
                        url = image.url
                    )
                } ?: emptyList()
            )
        }
    }

    override fun findByNameContainingIgnoreCase(name: String, pageable: Pageable): Page<ListProductDto> {
        return repo.findByNameContainingIgnoreCase(name,pageable).map { product ->
            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map { ImageDto(
                    it.id,
                    url = it.url
                ) } as List<ImageDto>
            )
        }
    }

    override fun findAllWithImages(): List<Product> {
        return repo.findAllWithImages()
    }

    override fun findByIdWithImages(id: Long): Product {
        return repo.findByIdWithImages(id)
    }
    override fun findAllByIdWithImages(ids: List<Long>): List<Product> {
        return repo.findAllByIdWithImages(ids)
    }

    override fun deleteById(id: Long) {
        repo.deleteById(id)
    }
}

