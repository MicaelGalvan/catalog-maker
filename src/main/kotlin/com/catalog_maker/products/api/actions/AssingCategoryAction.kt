package com.catalog_maker.products.api.actions

import com.catalog_maker.products.domain.models.CategoryAssignment
import com.catalog_maker.products.application.commands.AssignCategoryToProductCommand
import com.catalog_maker.products.application.handlers.AssignCategoryToProductHandler
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class AssingCategoryAction(
    private val assignCategoryToProductHandler: AssignCategoryToProductHandler
) {

    @PostMapping("/{productId}/categories/{categoryId}")
    fun assignCategory(
        @PathVariable productId: Long,
        @PathVariable categoryId: Long
    ): ResponseEntity<CategoryAssignment> {
        val command = AssignCategoryToProductCommand(productId, categoryId)
        val assignment = assignCategoryToProductHandler.handle(command)
        return ResponseEntity.ok(assignment)
    }
}