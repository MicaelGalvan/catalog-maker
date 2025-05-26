package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.application.commands.CreateCategoryCommand
import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
import com.catalog_maker.categories.domain.contracts.CategoryRepository
import com.catalog_maker.categories.domain.models.Category
import com.catalog_maker.categories.domain.models.CategoryClosure
import org.springframework.stereotype.Service
import java.util.*

@Service
class CreateCategoryHandler(
    private val categoryRepository: CategoryRepository, private val categoryClosureRepository: CategoryClosureRepository
) {
    fun handle(command: CreateCategoryCommand): Category {
        val category = categoryRepository.save(Category(name = command.name, sortOrder = command.order))
        val categoryId = category.categoryId

        val closures = mutableListOf<CategoryClosure>()

        // Siempre agregamos la relación de sí mismo con profundidad 0
        closures.add(CategoryClosure.create(UUID.randomUUID().toString(), categoryId, categoryId, 0))

        if (command.parentId != null) {
            val parentClosures = categoryClosureRepository.findByDescendantCategoryId(command.parentId)
            // Agregamos las relaciones con los ancestros del padre
            parentClosures.forEach { ancestor ->
                closures.add(
                    CategoryClosure.create(
                        UUID.randomUUID().toString(),
                        ancestor.ancestorCategoryId,
                        categoryId,
                        ancestor.depth + 1
                    )
                )
            }
        }


        categoryClosureRepository.saveAll(closures)
        return category
    }
}
