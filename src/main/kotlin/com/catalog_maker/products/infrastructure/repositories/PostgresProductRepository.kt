package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryRepository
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
    val repo: JpaProductRepository,
    val categoryProductAssignmentRepository: CategoryProductAssignmentRepository,
    val categoryRepository: CategoryRepository

) : ProductRepository {
    override fun save(product: Product) = repo.save(product)

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.images WHERE p.id = :id")
    override fun findById(id: Long): ListProductDto? {
        return repo.findById(id).orElse(null).let { product ->
            val categoryIds = categoryProductAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
                product.id!!.toString(),
                RelatedEntityType.PRODUCT
            ).map { it.category.categoryId }

            val categories = categoryRepository.findByCategoryIdIn(categoryIds)

            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map { image ->
                    ImageDto(
                        id = image.id,
                        url = image.url
                    )
                } ?: emptyList(),
                categories = categories
            )
        }
    }
    override fun findAll(pageable: Pageable): Page<ListProductDto> {
        return repo.findAll(pageable).map { product ->
            val categoryIds = categoryProductAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
                product.id!!.toString(),
                RelatedEntityType.PRODUCT
            ).map { it.category.categoryId }

            val categories = categoryRepository.findByCategoryIdIn(categoryIds)

            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map { image ->
                    ImageDto(
                        id = image.id,
                        url = image.url
                    )
                } ?: emptyList(),
                categories = categories
            )
        }
    }

    override fun findByNameContainingIgnoreCase(name: String, pageable: Pageable): Page<ListProductDto> {
        return repo.findByNameContainingIgnoreCase(name, pageable).map { product ->
            val categoryIds = categoryProductAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
                product.id!!.toString(),
                RelatedEntityType.PRODUCT
            ).map { it.category.categoryId }

            val categories = categoryRepository.findByCategoryIdIn(categoryIds)

            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map {
                    ImageDto(
                        it.id,
                        url = it.url
                    )
                } as List<ImageDto>,
                categories = categories
            )
        }
    }

    override fun findAllWithImages(): List<ListProductDto> {
        val products = repo.findAllWithImages().map { product ->
            val categoryIds = categoryProductAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
                product.id!!.toString(),
                RelatedEntityType.PRODUCT
            ).map { it.category.categoryId }

            val categories = categoryRepository.findByCategoryIdIn(categoryIds)

            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map {
                    ImageDto(
                        it.id,
                        url = it.url
                    )
                } as List<ImageDto>,
                categories = categories
            )
        }

        return products
    }

    override fun findByIdWithImages(id: Long): ListProductDto {
        val product = repo.findByIdWithImages(id)
        val categoryIds = categoryProductAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
            product.id!!.toString(),
            RelatedEntityType.PRODUCT
        ).map { it.category.categoryId }

        val categories = categoryRepository.findByCategoryIdIn(categoryIds)
        return ListProductDto(
            id = product.id,
            name = product.name,
            description = product.description,
            images = product.images?.map {
                ImageDto(
                    it.id,
                    url = it.url
                )
            } as List<ImageDto>,
            categories = categories
        )
    }

    override fun findAllByIdWithImages(ids: List<Long>): List<ListProductDto> {
        return repo.findAllByIdWithImages(ids).map { product ->
            val categoryIds = categoryProductAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
                product.id!!.toString(),
                RelatedEntityType.PRODUCT
            ).map { it.category.categoryId }

            val categories = categoryRepository.findByCategoryIdIn(categoryIds)

            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map {
                    ImageDto(
                        it.id,
                        url = it.url
                    )
                } as List<ImageDto>,
                categories = categories
            )
        }
    }

    override fun deleteById(id: Long) {
        repo.deleteById(id)
    }
}
