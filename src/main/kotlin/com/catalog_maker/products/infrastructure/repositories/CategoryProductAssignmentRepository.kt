package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.products.domain.models.CategoryAssignment
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryProductAssignmentRepository : JpaRepository<CategoryAssignment, Long> {
    fun findByRelatedEntityIdAndRelatedEntityType(
        relatedEntityId: String,
        relatedEntityType: RelatedEntityType
    ): List<CategoryAssignment>

    fun findByCategoryIdInAndRelatedEntityType(
        categoryIds: List<Long>,
        relatedEntityType: RelatedEntityType
    ): List<CategoryAssignment>

    fun findAllByRelatedEntityType(relatedEntityType: RelatedEntityType): List<CategoryAssignment>

    fun findByRelatedEntityIdInAndRelatedEntityType(
        relatedEntityIds: List<String>,
        relatedEntityType: RelatedEntityType
    ) : List<CategoryAssignment>
}