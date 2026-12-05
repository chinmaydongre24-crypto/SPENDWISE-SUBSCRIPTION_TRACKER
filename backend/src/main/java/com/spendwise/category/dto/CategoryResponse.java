package com.spendwise.category.dto;

import java.util.UUID;

import com.spendwise.category.entity.Category;

public record CategoryResponse(UUID id, String name, String color, String icon) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(), category.getName(), category.getColor(), category.getIcon());
    }
}
