package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.application.commands.UpdateCategoryCommand
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UpdateCategoryHandler(
    private val categoryRepository: CategoryRepository
) {
    @Transactional
    fun handle(command: UpdateCategoryCommand) {
        val category = categoryRepository.findByCategoryId(command.categoryId)

        category.name = command.name
        category.sortOrder = command.order
        categoryRepository.save(category)
    }
}
