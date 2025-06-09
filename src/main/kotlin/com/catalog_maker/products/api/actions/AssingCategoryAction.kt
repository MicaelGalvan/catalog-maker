package com.catalog_maker.products.api.actions

import com.catalog_maker.products.api.dtos.AssignCategoriesRequest
import com.catalog_maker.products.application.commands.AssignCategoryToProductCommand
import com.catalog_maker.products.application.handlers.AssignCategoryToProductHandler
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class AssingCategoryAction(
    private val assignCategoryToProductHandler: AssignCategoryToProductHandler
) {

    @PostMapping("/assign-categories")
    fun assignCategory(
        @RequestBody assignCategoriesRequest: AssignCategoriesRequest
    ): ResponseEntity<Unit> {
        val command = AssignCategoryToProductCommand(
            assignCategoriesRequest.productId,
            assignCategoriesRequest.categories
        )
        assignCategoryToProductHandler.handle(command)
        return ResponseEntity.ok().build()
    }
}