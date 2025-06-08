package com.catalog_maker.categories.infrastructure.repository

import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
import com.catalog_maker.categories.domain.models.CategoryClosure
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class PostgresCategoryClosureRepository(
    private val repository: JpaCategoryClosureRepository
) : CategoryClosureRepository {
    override fun findByAncestorCategoryId(ancestorCategoryId: String): List<CategoryClosure> {
        return repository.findByAncestorCategoryId(ancestorCategoryId)
    }

    override fun findByDescendantCategoryId(descendantCategoryId: String): List<CategoryClosure> {
        return repository.findByDescendantCategoryId(descendantCategoryId)
    }

    override fun deleteByDescendantCategoryId(descendantCategoryId: String) {
        return repository.deleteByDescendantCategoryId(descendantCategoryId)
    }

    override fun deleteByAncestorCategoryId(ancestorCategoryId: String) {
        return repository.deleteByAncestorCategoryId(ancestorCategoryId)
    }

    override fun saveAll(closures: List<CategoryClosure>) {
        repository.saveAll(closures)
    }

    override fun findAll(): List<CategoryClosure> {
        return repository.findAll()
    }


    override fun save(closure: CategoryClosure) {
        repository.save(closure)
    }

    override fun findAllPairs(): List<CategoryClosure> {
        return repository.findAllPairs()
    }
}