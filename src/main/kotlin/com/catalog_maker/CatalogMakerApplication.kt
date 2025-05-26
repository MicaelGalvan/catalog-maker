package com.catalog_maker

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CatalogMakerApplication

fun main(args: Array<String>) {
    runApplication<CatalogMakerApplication>(*args)
}