package com.smartbudget.service;

import com.smartbudget.categories.Category;
import com.smartbudget.categories.CategoryType;
import com.smartbudget.categories.CategoryService;
import com.smartbudget.repository.CategoryRepository;
import com.smartbudget.repository.UserRepository;

import com.smartbudget.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CategoryServiceTest {
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateCategorySuccessfully(){
        User user = new User(
                "testuser",
                "encodedPassword",
                "testuser@example.com"
        );
        User savedUser = userRepository.save(user);

        Category category = categoryService.createCategory(
                "train tickets",
                CategoryType.EXPENSE,
                savedUser.getId()
        );
        assertEquals("train tickets", category.getName());
        assertEquals(CategoryType.EXPENSE, category.getType());
        assertEquals(savedUser.getId(), category.getUser().getId());
    }
    @Test
    void shouldRejectDuplicateCategory(){
        User user = new User(
                "testuser1",
                "encodedPassword",
                "testuser@example.com"
        );
        User savedUser = userRepository.save(user);
        // the user cannot create 2 same categories
         categoryService.createCategory(
                "train tickets",
                 CategoryType.EXPENSE,
                savedUser.getId()
        );
        assertThrows(
                IllegalArgumentException.class,
                () ->{
                    categoryService.createCategory(
                            "train tickets",
                            CategoryType.EXPENSE,
                            savedUser.getId()
                    );

                }
        );
    }
    @Test
    void shouldAllowDifferentUsersSameCategoryName() {

        // Arrange: Create two different users
        User user = new User(
                "testuser2",
                "encodedPassword",
                "testuser2@example.com"
        );
        User savedUser = userRepository.save(user);

        User user1 = new User(
                "testuser3",
                "encodedPassword",
                "testuser3@example.com"
        );
        User savedUser1 = userRepository.save(user1);

        // Act: Both users create the same category
        Category categoryA = categoryService.createCategory(
                "train tickets",
                CategoryType.EXPENSE,
                savedUser.getId()
        );

        Category categoryB = categoryService.createCategory(
                "train tickets",
                CategoryType.EXPENSE,
                savedUser1.getId()
        );

        // Assert
        assertEquals(categoryA.getName(), categoryB.getName());
        assertEquals(savedUser.getId(), categoryA.getUser().getId());
        assertEquals(savedUser1.getId(), categoryB.getUser().getId());
    }
}
