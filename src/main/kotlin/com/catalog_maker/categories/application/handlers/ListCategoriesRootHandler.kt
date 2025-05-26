package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.domain.models.Category
import com.catalog_maker.categories.application.commands.ListCategoriesRootCommand
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class ListCategoriesRootHandler(
    private val categoryRepository: CategoryRepository
) {
    fun handle(): List<Category> {
        return categoryRepository.findRootCategories()
    }
}