package com.catalog_maker.categories.infrastructure.repository


import com.catalog_maker.categories.domain.contracts.CategoryAttributeRepository
import com.catalog_maker.categories.domain.models.CategoryAttribute
import org.springframework.stereotype.Repository

@Repository
class PostgresCategoryAttributeRepository(
    private val jpaRepository: JpaCategoryAttributeRepository
) : CategoryAttributeRepository {

    override fun findByCategoryId(categoryId: String): List<CategoryAttribute> {
        return jpaRepository.findByCategoryCategoryId(categoryId)
    }

    override fun saveAll(attributes: List<CategoryAttribute>) {
        jpaRepository.saveAll(attributes)
    }

    override fun deleteByCategoryId(categoryId: String) {
        jpaRepository.deleteByCategoryCategoryId(categoryId)
    }
}
