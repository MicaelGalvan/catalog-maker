package com.catalog_maker.products.domain.models

import com.fasterxml.jackson.annotation.JsonBackReference
import jakarta.persistence.*


@Entity
@Table(name = "images")
class Image(
    @Id @GeneratedValue
    val id: Long? = null,

    @Column(nullable = false)
    var url: String,

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    var product: Product? = null
)