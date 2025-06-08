package com.catalog_maker.categories.domain.contracts

import com.catalog_maker.categories.domain.models.Category
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import java.util.*


interface CategoryRepository {
    fun findByCategoryId(categoryId: String): Category
    fun deleteAllByCategoryIdIn(categoryIds: Set<String>)
    fun findById(id: Long): Optional<Category>
    fun findAll(): List<Category>
    fun findRootCategories(): List<Category>
    fun save(category: Category): Category
    fun delete(category: Category)
    fun findByCategoryIdIn(categoryIds: List<String>): List<Category>
    fun findAllWithAttributes(): List<Category>
}