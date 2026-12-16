
package com.smartbudget.dto.category;

import com.smartbudget.categories.CategoryType;

public record CategoryResponse(
        Long id,
        String name,
        CategoryType type
) {}
