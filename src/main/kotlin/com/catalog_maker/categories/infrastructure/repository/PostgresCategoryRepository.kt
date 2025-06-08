package com.catalog_maker.categories.infrastructure.repository


import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.categories.domain.models.Category
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import java.util.*

@Service
class PostgresCategoryRepository(
    private val repository: JpaCategoryRepository
) : CategoryRepository {

    override fun findByCategoryId(categoryId: String): Category {
        return repository.findByCategoryId(categoryId)
    }

    override fun findByCategoryIdIn(categoryIds: List<String>): List<Category> {
        return repository.findByCategoryIdIn(categoryIds)
    }

    override fun findById(id: Long): Optional<Category> {
        return repository.findById(id)
    }

    override fun findAll(): List<Category> {
        return repository.findAll()
    }

    override fun deleteAllByCategoryIdIn(categoryIds: Set<String>) {
        return repository.deleteAllByCategoryIdIn(categoryIds)
    }

    override fun findRootCategories(): List<Category> {
        return repository.findRootCategories()
    }

    override fun delete(category: Category) {
        repository.delete(category)
    }

    override fun save(category: Category): Category {
        return repository.save(category)
    }

    override fun findAllWithAttributes(): List<Category> {
        return repository.findAllWithAttributes()
    }
}