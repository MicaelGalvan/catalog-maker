package com.catalog_maker.categories.infrastructure.repository

import com.catalog_maker.categories.domain.models.CategoryClosure
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional

interface JpaCategoryClosureRepository : JpaRepository<CategoryClosure, Long> {
    fun findByAncestorCategoryId(ancestorCategoryId: String): List<CategoryClosure>
    fun findByDescendantCategoryId(descendantCategoryId: String): List<CategoryClosure>

    fun deleteByDescendantCategoryId(descendantCategoryId: String)

    @Transactional
    fun deleteByAncestorCategoryId(ancestorCategoryId: String)

    @Query("SELECT cc FROM CategoryClosure cc")
    fun findAllPairs(): List<CategoryClosure>
}