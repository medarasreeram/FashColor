
package com.fashcolor.service;

import java.util.List;

import com.fashcolor.dao.CategoryDAO;
import com.fashcolor.dao.impl.CategoryDAOImpl;
import com.fashcolor.model.Category;

public class CategoryService {

    private final CategoryDAO categoryDAO;

    // Default constructor
    public CategoryService() {
        this.categoryDAO = new CategoryDAOImpl();
    }

    // Constructor for dependency injection
    public CategoryService(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    // Add a new category
    public boolean addCategory(Category category) {

        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }

        if (category.getCategoryName() == null ||
                category.getCategoryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }

        if (categoryNameExists(category.getCategoryName())) {
            throw new IllegalArgumentException(
                    "Category name already exists.");
        }

        return categoryDAO.addCategory(category);
    }

    // Get category by ID
    public Category getCategoryById(int categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        return categoryDAO.getCategoryById(categoryId);
    }

    // Get category by name
    public Category getCategoryByName(String categoryName) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }

        return categoryDAO.getCategoryByName(categoryName.trim());
    }

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    // Get active categories
    public List<Category> getActiveCategories() {
        return categoryDAO.getActiveCategories();
    }

    // Search categories
    public List<Category> searchCategories(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword is required.");
        }

        return categoryDAO.searchCategories(keyword.trim());
    }

    // Update category
    public boolean updateCategory(Category category) {

        if (category == null || category.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Invalid category details.");
        }

        if (category.getCategoryName() == null ||
                category.getCategoryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }

        if (categoryNameExistsForOtherCategory(
                category.getCategoryName(), category.getCategoryId())) {
            throw new IllegalArgumentException(
                    "Another category already uses this name.");
        }

        return categoryDAO.updateCategory(category);
    }

    // Update category status
    public boolean updateCategoryStatus(int categoryId, boolean active) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        return categoryDAO.updateCategoryStatus(categoryId, active);
    }

    // Check category name
    public boolean categoryNameExists(String categoryName) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }

        return categoryDAO.categoryNameExists(categoryName.trim());
    }

    // Check duplicate name excluding current category
    public boolean categoryNameExistsForOtherCategory(
            String categoryName, int categoryId) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        return categoryDAO.categoryNameExistsForOtherCategory(
                categoryName.trim(), categoryId);
    }

    // Check whether products exist in category
    public boolean hasProducts(int categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        return categoryDAO.hasProducts(categoryId);
    }

    // Delete category
    public boolean deleteCategory(int categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        if (categoryDAO.hasProducts(categoryId)) {
            throw new IllegalArgumentException(
                    "Cannot delete category because products are associated with it.");
        }

        return categoryDAO.deleteCategory(categoryId);
    }
}
