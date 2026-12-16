
package com.smartbudget.controller;

import com.smartbudget.categories.Category;
import com.smartbudget.categories.CategoryService;
import com.smartbudget.categories.CategoryType;
import com.smartbudget.dto.category.CategoryResponse;
import com.smartbudget.user.User;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    private Authentication mockAuthentication(Long userId) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(user);

        return authentication;
    }

    // 1. Create category successfully
    @Test
    void shouldCreateCategorySuccessfully() throws Exception {

        Authentication authentication = mockAuthentication(1L);

        Category category = mock(Category.class);
        when(category.getId()).thenReturn(10L);
        when(category.getName()).thenReturn("Travel");
        when(category.getType()).thenReturn(CategoryType.EXPENSE);

        when(categoryService.createCategory(
                "Travel",
                CategoryType.EXPENSE,
                1L
        )).thenReturn(category);

        mockMvc.perform(post("/api/categories")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Travel",
                                    "type": "EXPENSE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Travel"))
                .andExpect(jsonPath("$.type").value("EXPENSE"));

        verify(categoryService).createCategory(
                "Travel",
                CategoryType.EXPENSE,
                1L
        );
    }

    // 2. Reject blank category name
    @Test
    void shouldRejectBlankCategoryName() throws Exception {

        Authentication authentication = mockAuthentication(1L);

        mockMvc.perform(post("/api/categories")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": " ",
                                    "type": "EXPENSE"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    // 3. Reject missing category type
    @Test
    void shouldRejectMissingCategoryType() throws Exception {

        Authentication authentication = mockAuthentication(1L);

        mockMvc.perform(post("/api/categories")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "name": "Travel"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    // 4. Get system categories
    @Test
    void shouldGetSystemCategoriesSuccessfully() throws Exception {

        Category category1 = mock(Category.class);
        when(category1.getId()).thenReturn(1L);
        when(category1.getName()).thenReturn("Food");
        when(category1.getType()).thenReturn(CategoryType.EXPENSE);

        Category category2 = mock(Category.class);
        when(category2.getId()).thenReturn(2L);
        when(category2.getName()).thenReturn("Salary");
        when(category2.getType()).thenReturn(CategoryType.INCOME);

        when(categoryService.getSystemCategories())
                .thenReturn(List.of(category1, category2));

        mockMvc.perform(get("/api/categories/system"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Food"))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"))
                .andExpect(jsonPath("$[1].name").value("Salary"))
                .andExpect(jsonPath("$[1].type").value("INCOME"));

        verify(categoryService).getSystemCategories();
    }

    // 5. Get current user's categories
    @Test
    void shouldGetUserCategoriesSuccessfully() throws Exception {

        Authentication authentication = mockAuthentication(1L);

        Category category = mock(Category.class);
        when(category.getId()).thenReturn(10L);
        when(category.getName()).thenReturn("Travel");
        when(category.getType()).thenReturn(CategoryType.EXPENSE);

        when(categoryService.getUserCategories(1L))
                .thenReturn(List.of(category));

        mockMvc.perform(get("/api/categories/mine")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Travel"))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"));

        verify(categoryService).getUserCategories(1L);
    }

    // 6. Return empty list when no system categories exist
    @Test
    void shouldReturnEmptyListWhenNoSystemCategoriesExist()
            throws Exception {

        when(categoryService.getSystemCategories())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/categories/system"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
