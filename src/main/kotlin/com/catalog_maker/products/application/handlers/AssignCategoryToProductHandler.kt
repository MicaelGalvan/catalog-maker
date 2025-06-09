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

        // Obtener asignaciones actuales
        val currentAssignments = categoryAssignmentRepository.findByRelatedEntityIdAndRelatedEntityType(
            productIdStr,
            RelatedEntityType.PRODUCT
        )

        val newAssignmentsMap = command.categories.associateBy { it.categoryId }

        // Eliminar asignaciones que ya no están
        currentAssignments
            .filter { it.category.categoryId !in newAssignmentsMap.keys }
            .forEach { categoryAssignmentRepository.delete(it) }

        val currentCategoryIds = currentAssignments.map { it.category.categoryId }.toSet()
        val newCategoryIds = newAssignmentsMap.keys

        // Agregar o actualizar
        val categoriesToHandle = categoryRepository.findByCategoryIdIn(newCategoryIds.toList())
        categoriesToHandle.forEach { category ->
            val dto = newAssignmentsMap[category.categoryId] ?: return@forEach
            val existing = currentAssignments.find { it.category.categoryId == category.categoryId }

            if (existing != null) {
                // Actualizar orden si ya existe
                existing.entityOrder = dto.entityOrder
                categoryAssignmentRepository.save(existing)
            } else {
                // Crear nuevo assignment
                val newAssignment = CategoryAssignment(
                    category = category,
                    relatedEntityId = productIdStr,
                    relatedEntityType = RelatedEntityType.PRODUCT,
                    entityOrder = dto.entityOrder
                )
                categoryAssignmentRepository.save(newAssignment)
            }
        }
    }
}
