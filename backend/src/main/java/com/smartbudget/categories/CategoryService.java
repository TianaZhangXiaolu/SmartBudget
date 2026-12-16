package com.smartbudget.categories;

import com.smartbudget.repository.CategoryRepository;
import com.smartbudget.repository.UserRepository;
import com.smartbudget.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository){
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public Category createCategory(
            String name,
            CategoryType type,
            Long userId) {
        // find user by ID
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category exists"));
      // check whether category exists already
        if (categoryRepository.existsByUser_IdAndNameIgnoreCase(userId, name)) {
            throw new IllegalArgumentException("Category already exists");
        }
        // create Category entiry
        Category category = new Category(name, type, user);

        return categoryRepository.save(category);

    }

        // Get all system categories
        public List<Category> getSystemCategories(){
            return categoryRepository.findByUserIsNull();
        }
        // Get all categories belonging to a user
        public List<Category> getUserCategories(Long userId){
        return categoryRepository.findByUser_Id(userId);
        }

}


