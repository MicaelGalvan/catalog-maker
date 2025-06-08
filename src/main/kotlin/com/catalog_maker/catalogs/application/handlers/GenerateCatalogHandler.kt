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
        val categoryMap = allCategories.associateBy { it.categoryId }

        // Map<CategoryId, List<DescendantCategoryId>>
        val descendantsByCategoryId = sortedCategories.associate { category ->
            val descendantIds = categoryHierarchyQueryService.getDescendantCategoryIds(category.categoryId)
            category.categoryId to descendantIds
        }

        // Obtener TODOS los assignments una sola vez
        val allAssignments = categoryAssignmentRepository.findAllByRelatedEntityType(RelatedEntityType.PRODUCT)

        // Agrupar assignments por categoryId
        val assignmentsByCategoryId = allAssignments.groupBy { it.category.id }

        // Obtener todos los productIds únicos de todos los assignments
        val allProductIds = allAssignments.mapNotNull { it.relatedEntityId.toLongOrNull() }.distinct()

        // Cargar todos los productos con imágenes en una sola query
        val allProducts = productRepository.findAllByIdWithImages(allProductIds)
        val productsById = allProducts.associateBy { it.id }

        // Construir secciones
        val sections = sortedCategories.mapNotNull { category ->
            val descendantIds = descendantsByCategoryId[category.categoryId] ?: emptyList()
            val fullCategoryIds = listOf(category.id!!) + descendantIds.mapNotNull { categoryMap[it]?.id }

            // Obtener assignments de esas categorías
            val assignments = fullCategoryIds.flatMap { assignmentsByCategoryId[it] ?: emptyList() }

            // Obtener los productos
            val catalogProducts = assignments
                .mapNotNull { it.relatedEntityId.toLongOrNull() }
                .distinct()
                .mapNotNull { productsById[it] }
                .map { product ->
                    CatalogProduct(
                        name = product.name,
                        description = product.description,
                        imageUrl = product.images.firstOrNull()?.url ?: ""
                    )
                }

            if (catalogProducts.isEmpty()) return@mapNotNull null

            CatalogCategorySection(
                categoryName = category.name,
                order = category.sortOrder,
                products = catalogProducts
            )
        }

        return catalogService.generatePdf(sections)
    }
}
