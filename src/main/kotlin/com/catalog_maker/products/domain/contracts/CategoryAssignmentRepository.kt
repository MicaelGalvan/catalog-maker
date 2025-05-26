package com.catalog_maker.products.domain.contracts

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.products.domain.models.CategoryAssignment
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryAssignmentRepository : JpaRepository<CategoryAssignment, Long> {

    fun findByCategoryIdInAndRelatedEntityType(
        categoryIds: List<Long>,
        relatedEntityType: RelatedEntityType
    ): List<CategoryAssignment>
}
