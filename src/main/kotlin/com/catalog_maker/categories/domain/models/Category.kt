package com.catalog_maker.categories.domain.models

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "categories")
data class Category(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val categoryId: String = UUID.randomUUID().toString(),

    var name: String,
    @Column(name = "sort_order")
    var sortOrder: Int = 100,

    @OneToMany(mappedBy = "category", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    val attributes: MutableList<CategoryAttribute> = mutableListOf()
)