package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.application.commands.DeleteCategoryCommand
import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import org.springframework.stereotype.Service

@Service
class DeleteCategoryHandler(
    private val categoryRepository: CategoryRepository, private val categoryClosureRepository: CategoryClosureRepository
) {
    fun handle(command: DeleteCategoryCommand) {
        val descendantClosures = categoryClosureRepository.findByAncestorCategoryId(command.categoryId)
        val categoryIds = descendantClosures.map { it.descendantCategoryId }.toSet()

        categoryClosureRepository.deleteByAncestorCategoryId(command.categoryId)
        categoryRepository.deleteAllByCategoryIdIn(categoryIds)
    }
}