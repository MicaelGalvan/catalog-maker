package com.catalog_maker.categories.application.handlers

import com.catalog_maker.categories.application.commands.ChangeCategoryFatherCommand
import com.catalog_maker.categories.domain.contracts.CategoryClosureRepository
import com.catalog_maker.categories.domain.models.CategoryClosure
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class ChangeCategoryFatherHandler(
    private val categoryClosureRepository: CategoryClosureRepository
) {
    @Transactional
    fun handle(command: ChangeCategoryFatherCommand) {
        categoryClosureRepository.deleteByDescendantCategoryId(command.categoryId)

        val newAncestors = categoryClosureRepository.findByDescendantCategoryId(command.newParentId)

        val newClosures = mutableListOf<CategoryClosure>()
        var closureId = UUID.randomUUID().toString()
        newClosures.add(CategoryClosure.create(closureId, command.categoryId, closureId, 0))

        newAncestors.forEach { ancestor ->
            closureId = UUID.randomUUID().toString()
            newClosures.add(
                CategoryClosure.create(
                    closureId,
                    ancestor.ancestorCategoryId,
                    command.categoryId,
                    ancestor.depth + 1
                )
            )
        }

        categoryClosureRepository.saveAll(newClosures)
    }
}
