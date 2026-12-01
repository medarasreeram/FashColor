
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Category;

public interface CategoryDAO {

    // Add a new category
    boolean addCategory(Category category);

    // Find a category using its ID
    Category getCategoryById(int categoryId);

    // Find a category using its name
    Category getCategoryByName(String categoryName);

    // Get all categories
    List<Category> getAllCategories();

    // Get only active categories
    List<Category> getActiveCategories();

    // Search categories using a keyword
    List<Category> searchCategories(String keyword);

    // Update category details
    boolean updateCategory(Category category);

    // Activate or deactivate a category
    boolean updateCategoryStatus(int categoryId, boolean active);

    // Check whether a category name already exists
    boolean categoryNameExists(String categoryName);

    // Check duplicate name while excluding the current category
    boolean categoryNameExistsForOtherCategory(
            String categoryName, int categoryId);

    // Check whether products are associated with a category
    boolean hasProducts(int categoryId);

    // Delete a category
    boolean deleteCategory(int categoryId);
}
