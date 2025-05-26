package com.catalog_maker.categories.domain.contracts

import com.catalog_maker.categories.domain.models.CategoryAttribute

interface CategoryAttributeRepository {
    fun findByCategoryId(categoryId: String): List<CategoryAttribute>
    fun saveAll(attributes: List<CategoryAttribute>)
    fun deleteByCategoryId(categoryId: String)
}
