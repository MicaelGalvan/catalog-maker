package com.catalog_maker.categories.domain.contracts

interface CategoryHierarchyQueryService  {
    fun getDescendantCategoryIds(categoryId: String): List<String>
}