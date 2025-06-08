package com.catalog_maker.products.application.handlers

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.products.domain.models.CategoryAssignment
import com.catalog_maker.products.application.commands.AssignCategoryToProductCommand
import com.catalog_maker.products.infrastructure.repositories.CategoryProductAssignmentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AssignCategoryToProductHandler(
    private val categoryRepository: CategoryRepository,
    private val categoryAssignmentRepository: CategoryProductAssignmentRepository
) {
    @Transactional
    fun handle(command: AssignCategoryToProductCommand) {
        val productIdStr = command.productId.toString()

        // Obtener asignaciones actuales del producto
        val currentAssignments = categoryAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
            productIdStr,
            RelatedEntityType.PRODUCT
        )

        // Categorías que queremos mantener asignadas
        val newCategoryIds = command.categoryIds.toSet()

        // Eliminar asignaciones que NO están en newCategoryIds
        currentAssignments.filter { it.category.categoryId !in newCategoryIds }
            .forEach { categoryAssignmentRepository.delete(it) }

        // Obtener las categorías que faltan por asignar
        val currentCategoryIds = currentAssignments.map { it.category.categoryId }.toSet()
        val categoryIdsToAdd = newCategoryIds - currentCategoryIds

        // Buscar categorías nuevas y asignarlas
        val categoriesToAdd = categoryRepository.findByCategoryIdIn(categoryIdsToAdd.toList())
        categoriesToAdd.forEach { category ->
            val assignment = CategoryAssignment(
                category = category,
                relatedEntityId = productIdStr,
                relatedEntityType = RelatedEntityType.PRODUCT
            )
            categoryAssignmentRepository.save(assignment)
        }
    }
}
