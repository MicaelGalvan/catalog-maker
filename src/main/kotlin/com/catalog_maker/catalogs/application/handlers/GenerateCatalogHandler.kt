package com.catalog_maker.catalogs.application.handlers

import com.catalog_maker.catalogs.domain.contracts.CatalogService
import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.catalog_maker.catalogs.domain.models.CatalogProduct
import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryHierarchyQueryService
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.infrastructure.repositories.CategoryProductAssignmentRepository
import org.springframework.stereotype.Component
import java.io.ByteArrayOutputStream

@Component
class GenerateCatalogHandler(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val categoryAssignmentRepository: CategoryProductAssignmentRepository,
    private val categoryHierarchyQueryService: CategoryHierarchyQueryService,
    private val catalogService: CatalogService
) {
    fun handle(): ByteArrayOutputStream {
        val allCategories = categoryRepository.findAll()
        val sortedCategories = allCategories.sortedBy { it.sortOrder }

        val sections = sortedCategories.mapNotNull { category ->
            // Obtener categorías hijas también (closure)
            val descendantIds = categoryHierarchyQueryService.getDescendantCategoryIds(category.categoryId)
            val relatedCategories = allCategories.filter { it.categoryId in descendantIds }

            val categoryIds = listOf(category.id!!) + relatedCategories.mapNotNull { it.id }

            val assignments = categoryAssignmentRepository.findByCategoryIdInAndRelatedEntityType(
                categoryIds,
                RelatedEntityType.PRODUCT
            )
            println("assignments")
            println(assignments)

            val productIds = assignments.mapNotNull { it.relatedEntityId.toLongOrNull() }.distinct()
            println("productIds")
            println(productIds)
            val products = productRepository.findAllByIdWithImages(productIds)
            println("products")
            println(products)

            if (products.isEmpty()) return@mapNotNull null

            val catalogProducts = products.map { product ->
                CatalogProduct(
                    name = product.name,
                    description = product.description,
                    imageUrl = product.images.firstOrNull()?.url ?: ""
                )
            }
            println("catalogProducts")
            println(catalogProducts)
            CatalogCategorySection(
                categoryName = category.name,
                order = category.sortOrder,
                products = catalogProducts
            )
        }

        return catalogService.generatePdf(sections)
    }
}
