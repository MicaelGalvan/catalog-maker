package com.catalog_maker.categories.domain.contracts

import com.catalog_maker.categories.domain.models.CategoryClosure
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest

interface CategoryClosureRepository {
    fun findByAncestorCategoryId(ancestorCategoryId: String): List<CategoryClosure>
    fun findByDescendantCategoryId(descendantCategoryId: String): List<CategoryClosure>
    fun deleteByDescendantCategoryId(descendantCategoryId: String)
    fun deleteByAncestorCategoryId(ancestorCategoryId: String)
    fun saveAll(closures: List<CategoryClosure>)
    fun findAll(): List<CategoryClosure>
    fun save(closure: CategoryClosure)
    fun findAllPairs(): List<CategoryClosure>
}
