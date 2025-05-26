package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.application.handlers.ListCategoriesRootHandler
import com.catalog_maker.categories.domain.models.Category
import com.catalog_maker.categories.application.commands.ListCategoriesRootCommand
import org.springframework.data.domain.Page
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/categories")
class ListCategoriesRootAction(
    private val listCategoriesHandler: ListCategoriesRootHandler
) {
    @GetMapping("/root")
    fun execute(    ): List<Category> {
        return listCategoriesHandler.handle()
    }
}
