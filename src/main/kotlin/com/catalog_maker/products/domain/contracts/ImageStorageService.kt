package com.catalog_maker.products.domain.contracts

import org.springframework.web.multipart.MultipartFile

interface ImageStorageService {
    /** Almacena la imagen y devuelve la URL pública */
    fun store(file: MultipartFile, productId: Long): String
}