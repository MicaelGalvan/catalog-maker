package com.catalog_maker.products.domain.models

import com.catalog_maker.categories.domain.models.Category
import jakarta.persistence.*


@Entity
@Table(name = "products")
class Product(
    @Id @GeneratedValue val id: Long? = null,

    @Column(nullable = false) var name: String,

    @Column(length = 1000) var description: String,


    @OneToMany(
        mappedBy = "product",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    val images: MutableList<Image>? = mutableListOf(),



) {
    fun addImage(img: Image) {
        images?.plusAssign(img.apply { product = this@Product })
    }
}

