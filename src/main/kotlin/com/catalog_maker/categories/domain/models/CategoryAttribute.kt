package com.catalog_maker.categories.domain.models

import jakarta.persistence.*

@Entity
@Table(name = "category_attributes")
data class CategoryAttribute(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    val category: Category,

    val attributeName: String,
    val attributeValue: String
)
