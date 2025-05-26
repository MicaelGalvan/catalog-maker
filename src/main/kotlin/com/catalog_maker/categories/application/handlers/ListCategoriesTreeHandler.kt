package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.categories.domain.models.Category
import org.springframework.stereotype.Service

@Service
class ListCategoriesTreeHandler(
    private val categoryRepository: CategoryRepository
) {
    fun handle(): List<Category> {

        return categoryRepository.findRootCategories()
    }
}