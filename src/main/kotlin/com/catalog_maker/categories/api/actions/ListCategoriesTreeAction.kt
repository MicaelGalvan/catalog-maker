package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.application.commands.ListCategoriesTreeCommand
import com.catalog_maker.categories.application.handlers.ListCategoriesTreeHandler
import com.catalog_maker.categories.domain.models.Category
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/categories")
class ListCategoriesTreeAction @Autowired constructor(
    private val listCategoriesTreeHandler: ListCategoriesTreeHandler
) {
    @GetMapping("/tree")
    fun execute(
    ): List<Category> {
        return listCategoriesTreeHandler.handle()
    }
}
