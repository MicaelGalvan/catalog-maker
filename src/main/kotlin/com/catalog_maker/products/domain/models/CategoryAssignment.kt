package com.catalog_maker.products.domain.models

import com.catalog_maker.categories.api.dtos.RelatedEntityType
import com.catalog_maker.categories.domain.models.Category
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "category_assignment")
data class CategoryAssignment(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val assignmentId: String = UUID.randomUUID().toString(),

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    val category: Category,

    val relatedEntityId: String,
    @Enumerated(EnumType.STRING)
    val relatedEntityType: RelatedEntityType,

    @Column(name = "entity_order")
    var entityOrder: Int = 0
)