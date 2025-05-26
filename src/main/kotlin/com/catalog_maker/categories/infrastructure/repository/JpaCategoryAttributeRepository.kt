package com.catalog_maker.categories.infrastructure.repository

import com.catalog_maker.categories.domain.models.CategoryAttribute
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface JpaCategoryAttributeRepository : JpaRepository<CategoryAttribute, Long> {
    fun findByCategoryCategoryId(categoryId: String): List<CategoryAttribute>
    fun deleteByCategoryCategoryId(categoryId: String)
}