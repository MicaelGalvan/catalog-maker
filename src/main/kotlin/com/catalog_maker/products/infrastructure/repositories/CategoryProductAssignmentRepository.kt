package com.catalog_maker.products.infrastructure.repositories

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.products.domain.models.CategoryAssignment
import com.catalog_maker.products.infrastructure.dto.AssignmentDTO
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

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
    ): List<CategoryAssignment>

    @Query("""
    SELECT new com.catalog_maker.products.infrastructure.dto.AssignmentDTO(
      ca.category.id,
      CAST(ca.relatedEntityId AS long),
      ca.entityOrder
    )
    FROM CategoryAssignment ca
    WHERE ca.relatedEntityType = :type
""")
    fun findAllProductAssignments(type: RelatedEntityType): List<AssignmentDTO>

}