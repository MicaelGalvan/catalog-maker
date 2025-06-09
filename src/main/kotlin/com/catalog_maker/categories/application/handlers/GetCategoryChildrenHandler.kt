package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.api.dtos.CategoryNode
import com.catalog_maker.categories.application.commands.GetCategoryChildrenCommand
import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import org.springframework.stereotype.Service

@Service
class GetCategoryHierarchyHandler(
    private val categoryRepository: CategoryRepository,
    private val categoryClosureRepository: CategoryClosureRepository
) {
    fun handle(command: GetCategoryChildrenCommand): CategoryNode? {
        val closures = categoryClosureRepository.findByAncestorCategoryId(command.categoryId)

        val categories = categoryRepository.findByCategoryIdIn(closures.map { it.descendantCategoryId }).associateBy { it.categoryId }

        val categoryTree = mutableMapOf<String, CategoryNode>()

        categories.forEach { (_, category) ->
            categoryTree[category.categoryId] = CategoryNode(
                id = category.categoryId,
                name = category.name,
                sortOrder = category.sortOrder,
                children = mutableListOf()
            )
        }

        closures.forEach { closure ->
            val parent = categoryTree[closure.ancestorCategoryId]
            val child = categoryTree[closure.descendantCategoryId]

            if (parent != null && child != null && closure.depth == 1) {
                parent.children.add(child)
            }
        }

        val rootCategory = categories[command.categoryId] ?: return null
        return categoryTree[rootCategory.categoryId]
    }
}