package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.application.commands.UpdateCategoryAttributesCommand
import com.catalog_maker.categories.domain.contracts.CategoryAttributeRepository
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.categories.domain.models.CategoryAttribute
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UpdateCategoryAttributesHandler(
    private val categoryRepository: CategoryRepository,
    private val categoryAttributeRepository: CategoryAttributeRepository
) {
    @Transactional
    fun handle(command: UpdateCategoryAttributesCommand) {
        val category = categoryRepository.findByCategoryId(command.categoryId)

        // Delete old attributes
        categoryAttributeRepository.deleteByCategoryId(command.categoryId)

        // Insert new attributes
        val newAttributes = command.attributes.map { (key, value) ->
            CategoryAttribute(category = category, attributeName = key, attributeValue = value)
        }
        categoryAttributeRepository.saveAll(newAttributes)
    }
}
