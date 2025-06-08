package com.catalog_maker.products.application.handlers

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.categories.domain.models.Category
import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.domain.models.CategoryAssignment
import com.catalog_maker.products.application.commands.AssignCategoryToProductCommand
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.infrastructure.repositories.CategoryProductAssignmentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AssignCategoryToProductHandler(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val categoryAssignmentRepository: CategoryProductAssignmentRepository
) {
    @Transactional
    fun handle(command: AssignCategoryToProductCommand): CategoryAssignment {
        val product: ListProductDto? = productRepository.findById(command.productId)

        val category: Category = categoryRepository.findById(command.categoryId)
            .orElseThrow { IllegalArgumentException("Category not found") }

        val assignment = CategoryAssignment(
            category = category,
            relatedEntityId = product?.id.toString(),
            relatedEntityType = RelatedEntityType.PRODUCT
        )

        return categoryAssignmentRepository.save(assignment)
    }
}