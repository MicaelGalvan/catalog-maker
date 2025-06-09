package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.products.api.dtos.ImageDto
import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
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
            if(product?.id == null) return null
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
        val productsPage = repo.findAll(pageable)
        val products = productsPage.content

        // Obtener IDs de los productos
        val productIds = products.mapNotNull { it.id?.toString() }

        // Cargar imágenes en batch si no se hace ya con un fetch join
        val imagesMap = products.associateBy { it.id }.mapValues { (_, product) ->
            product.images?.map { ImageDto(it.id, it.url) } ?: emptyList()
        }

        // Obtener asignaciones de categoría en lote
        val assignments = categoryProductAssignmentRepository
            .findByRelatedEntityIdInAndRelatedEntityType(productIds, RelatedEntityType.PRODUCT)

        // Agrupar IDs de categoría por producto
        val categoryIdsByProductId = assignments.groupBy { it.relatedEntityId }
            .mapValues { entry -> entry.value.map { it.category.categoryId } }

        // Obtener todas las categorías involucradas
        val allCategoryIds = assignments.map { it.category.categoryId }.distinct()
        val categoriesById = categoryRepository.findByCategoryIdIn(allCategoryIds)
            .associateBy { it.categoryId }

        // Mapear productos a DTOs
        val dtos = products.map { product ->
            val productId = product.id?.toString()
            val categoryIds = categoryIdsByProductId[productId].orEmpty()
            val categories = categoryIds.mapNotNull { categoriesById[it] }

            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = imagesMap[product.id] ?: emptyList(),
                categories = categories
            )
        }

        return PageImpl(dtos, pageable, productsPage.totalElements)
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
        return repo.findAllByIdWithImages(ids.toList()).map { product ->
            ListProductDto(
                id = product.id,
                name = product.name,
                description = product.description,
                images = product.images?.map {
                    ImageDto(
                        it.id,
                        url = it.url
                    )
                } as List<ImageDto>
            )
        }
    }

    override fun deleteById(id: Long) {
        repo.deleteById(id)
    }
}
