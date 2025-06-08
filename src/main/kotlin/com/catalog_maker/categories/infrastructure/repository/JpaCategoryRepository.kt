package com.catalog_maker.categories.infrastructure.repository

import com.catalog_maker.categories.domain.models.Category
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional

interface JpaCategoryRepository : JpaRepository<Category, Long> {
    fun findByCategoryId(categoryId: String): Category
    fun findByCategoryIdIn(categoryIds: List<String>): List<Category>

    @Transactional
    fun deleteAllByCategoryIdIn(categoryIds: Set<String>)

    @Query(
        """
    SELECT c FROM Category c LEFT JOIN 
        CategoryClosure cc ON c.categoryId = cc.descendantCategoryId AND 
        cc.ancestorCategoryId <> cc.descendantCategoryId
    WHERE cc.descendantCategoryId IS NULL
    """
    )
    fun findRootCategories(): List<Category>

    @EntityGraph(attributePaths = ["attributes"])
    @Query("SELECT c FROM Category c")
    fun findAllWithAttributes() : List<Category>
}