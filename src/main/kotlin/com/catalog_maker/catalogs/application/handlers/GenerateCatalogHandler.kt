package com.catalog_maker.catalogs.application.handlers

import com.catalog_maker.catalogs.domain.contracts.CatalogService
import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.catalog_maker.catalogs.domain.models.CatalogProduct
import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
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
        // 1) Categorías y cierres
        val categories = categoryRepository.findAllWithAttributes()
            .sortedBy { it.sortOrder }
        val closures = categoryClosureRepository.findAllPairs()
        val descendantsByCat = closures.groupBy { it.ancestorCategoryId }
            .mapValues { it.value.map { cc -> cc.descendantCategoryId } }

        // 2) Asignaciones y productos
        val assignments = categoryAssignmentRepository
            .findAllProductAssignments(RelatedEntityType.PRODUCT)
        val assignmentsByCat = assignments.groupBy { it.categoryId }
        val productIds = assignments.asSequence().map { it.productId }.toSet()
        val products = productRepository.findAllByIdWithImages(productIds.toList())
        val productsById = products.associateBy { it.id }

        // 3) Construir secciones con secuencias
        val sections = categories.asSequence()
            .mapNotNull { cat ->
                val allCatIds = listOfNotNull(cat.id) +
                        (descendantsByCat[cat.categoryId] ?: emptyList())
                            .mapNotNull { cid -> categories.find { it.categoryId == cid }?.id }

                val prods = allCatIds.asSequence()
                    .flatMap { assignmentsByCat[it].orEmpty().asSequence() }
                    .sortedBy { it.entityOrder }
                    .mapNotNull { productsById[it.productId] }
                    .distinctBy { it.id }
                    .map { p -> CatalogProduct(p.name, p.description, p.images.firstOrNull()?.url.orEmpty()) }
                    .toList()

                if (prods.isEmpty()) null else CatalogCategorySection(cat.name, cat.sortOrder, prods)
            }
            .toList()

        return catalogService.generatePdf(sections)
    }
}
