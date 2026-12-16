
package com.smartbudget.dto.project;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        String currency
) {}
