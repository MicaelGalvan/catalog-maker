package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.api.dtos.CategoryNode
import com.catalog_maker.categories.application.handlers.GetCategoryHierarchyHandler
import com.catalog_maker.categories.application.commands.GetCategoryChildrenCommand
import kotlinx.coroutines.runBlocking
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/categories")
class GetCategoryChildrenAction(
    private val getCategoryHierarchyHandler: GetCategoryHierarchyHandler,
) {
    @GetMapping("/{categoryId}/children")
    fun execute(@PathVariable categoryId: String): ResponseEntity<CategoryNode> = runBlocking {
        val command = GetCategoryChildrenCommand(categoryId)
        val hierarchy = getCategoryHierarchyHandler.handle(command)
        return@runBlocking ResponseEntity.ok(hierarchy)
    }
}