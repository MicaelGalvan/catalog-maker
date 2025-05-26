package com.catalog_maker.categories.infrastructure.repository

import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
import com.catalog_maker.categories.domain.contracts.CategoryHierarchyQueryService
import org.springframework.stereotype.Service

@Service
class CategoryHierarchyQueryServiceImpl(
    private val categoryClosureRepository: CategoryClosureRepository
) : CategoryHierarchyQueryService {

    override fun getDescendantCategoryIds(categoryId: String): List<String> {
        val closures = categoryClosureRepository.findByAncestorCategoryId(categoryId)
        return closures.map { it.descendantCategoryId }
    }
}
