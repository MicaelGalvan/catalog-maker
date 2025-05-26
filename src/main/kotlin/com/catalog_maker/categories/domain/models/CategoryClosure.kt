package com.catalog_maker.categories.domain.models

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "category_closure")
data class CategoryClosure(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val closureId: String = UUID.randomUUID().toString(),

    val ancestorCategoryId: String,
    val descendantCategoryId: String,

    val depth: Int
) {
    companion object {
        fun create(
            closureId: String,
            ancestorCategoryId: String,
            descendantCategoryId: String,
            depth: Int
        ): CategoryClosure {
            return CategoryClosure(
                closureId = closureId,
                ancestorCategoryId = ancestorCategoryId,
                descendantCategoryId = descendantCategoryId,
                depth = depth
            )
        }
    }
}