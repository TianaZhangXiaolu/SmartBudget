
package com.smartbudget.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        String description,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$",
                message = "Currency must contain exactly 3 letters")
        String currency

) {}
