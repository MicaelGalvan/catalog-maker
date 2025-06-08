package com.catalog_maker.products.infrastructure.services

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryHierarchyQueryService
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.categories.domain.models.Category
import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.CategoryAssignment
import com.catalog_maker.products.domain.models.Product
import com.catalog_maker.products.infrastructure.repositories.CategoryProductAssignmentRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class ProductCategoryService(
    private val categoryAssignmentRepository: CategoryProductAssignmentRepository,
    private val categoryRepository: CategoryRepository,
    private val productRepository: ProductRepository,
    private val categoryHierarchyQueryService: CategoryHierarchyQueryService,

    ) {

    fun assignCategoryToProduct(product: Product, category: Category): CategoryAssignment {
        val assignment = CategoryAssignment(
            category = category,
            relatedEntityId = product.id!!.toString(),
            relatedEntityType = RelatedEntityType.PRODUCT
        )
        return categoryAssignmentRepository.save(assignment)
    }

    fun getCategoriesForProduct(product: Product): List<Category> {
        return categoryAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
            product.id!!.toString(),
            RelatedEntityType.PRODUCT
        ).map { it.category }
    }


    fun getProductsByCategoryAndDescendants(rootCategoryId: Long): List<ListProductDto> {
        val rootCategory = categoryRepository.findById(rootCategoryId)
            .orElseThrow { IllegalArgumentException("Category not found") }

        val descendantCategoryIds = categoryHierarchyQueryService
            .getDescendantCategoryIds(rootCategory.categoryId)

        val categories = categoryRepository.findByCategoryIdIn(descendantCategoryIds)
        val orderedCategories = categories.sortedBy { it.sortOrder }

        val assignments = categoryAssignmentRepository.findByCategoryIdInAndRelatedEntityType(
            orderedCategories.mapNotNull { it.id },
            RelatedEntityType.PRODUCT
        )

        val productIds = assignments.mapNotNull { it.relatedEntityId.toLongOrNull() }.distinct()
        return productIds.mapNotNull { productRepository.findById(it) }
    }


    fun findProductsByName(name: String, pageable: Pageable): Page<ListProductDto> {
        return productRepository.findByNameContainingIgnoreCase(name,pageable)
    }

}