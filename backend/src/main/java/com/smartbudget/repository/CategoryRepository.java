package com.smartbudget.repository;

import com.smartbudget.categories.Category;
import com.smartbudget.categories.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserIsNull();
    List<Category> findByUser_Id(Long userId);
    List<Category> findByUserIsNullAndType(CategoryType type);

    List<Category> findByUser_IdAndType(Long userId, CategoryType type);

    boolean existsByUser_IdAndNameIgnoreCase(Long userId, String name);



}
