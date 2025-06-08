package com.catalog_maker.catalogs.application.handlers

import com.catalog_maker.catalogs.domain.contracts.CatalogService
import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.catalog_maker.catalogs.domain.models.CatalogProduct
import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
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
    private val categoryClosureRepository: CategoryClosureRepository,
    private val catalogService: CatalogService
) {
    fun handle(): ByteArrayOutputStream {
        // 1) Categorías + atributos
        val categories = categoryRepository.findAllWithAttributes()
        val sortedCategories = categories.sortedBy { it.sortOrder }
        val categoryByCatId = categories.associateBy { it.categoryId }

        // 2) Tabla de cierres completa → mapa ancestor → [descendants]
        val closures = categoryClosureRepository.findAllPairs()
        val descendantsByCatId = closures
            .groupBy { it.ancestorCategoryId }
            .mapValues { it.value.map { cc -> cc.descendantCategoryId } }

        // 3) Asignaciones de producto → DTO ligeros
        val assignmentDtos = categoryAssignmentRepository
            .findAllProductAssignments(RelatedEntityType.PRODUCT)
        val assignmentsByCatPk = assignmentDtos
            .groupBy { it.categoryId }

        // 4) Productos + imágenes
        val productIds = assignmentDtos.map { it.productId }.distinct()
        val products = productRepository.findAllByIdWithImages(productIds)
        val productsById = products.associateBy { it.id }

        // 5) Construir secciones en memoria
        val sections = sortedCategories.mapNotNull { cat ->
            // IDs internos de categoría + sus descendientes
            val descIds = descendantsByCatId[cat.categoryId].orEmpty()
            val allCatPk = listOf(cat.id!!) +
                    descIds.mapNotNull { categoryByCatId[it]?.id }

            // Todas las asignaciones para este “sub-árbol”
            val prods = allCatPk
                .flatMap { assignmentsByCatPk[it].orEmpty() }.mapNotNull { productsById[it.productId] }
                .distinctBy { it.id }
                .map { p ->
                    CatalogProduct(p.name, p.description, p.images.firstOrNull()?.url.orEmpty())
                }

            if (prods.isEmpty()) null
            else CatalogCategorySection(cat.name, cat.sortOrder, prods)
        }

        return catalogService.generatePdf(sections)
    }
}
