package com.catalog_maker.products.application.commands

import org.springframework.web.multipart.MultipartFile

data class CreateProductCommand(
    val name: String,
    val description: String? = "",
    val images: List<MultipartFile>
)
