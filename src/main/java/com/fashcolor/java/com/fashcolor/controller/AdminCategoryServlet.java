
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import com.fashcolor.model.Category;
import com.fashcolor.model.User;
import com.fashcolor.service.CategoryService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        categoryService = new CategoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        String action = request.getParameter("action");

        if ("new".equalsIgnoreCase(action)) {
            showForm(request, response, null);
            return;
        }

        if ("edit".equalsIgnoreCase(action)) {
            Integer categoryId = parsePositiveInt(
                    request.getParameter("id"));

            if (categoryId == null) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid category ID.");
                return;
            }

            Category category =
                    categoryService.getCategoryById(categoryId);

            if (category == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Category not found.");
                return;
            }

            showForm(request, response, category);
            return;
        }

        List<Category> categories =
                categoryService.getAllCategories();

        request.setAttribute("categories", categories);
        request.setAttribute("totalCategories", categories.size());
        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/categories.jsp");

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if ("save".equalsIgnoreCase(action)) {
                saveCategory(request, response);
            } else if ("toggleStatus".equalsIgnoreCase(action)) {
                toggleStatus(request, response);
            } else if ("delete".equalsIgnoreCase(action)) {
                deleteCategory(request, response);
            } else {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid category action.");
            }
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute(
                    "adminCategoryError", e.getMessage());

            response.sendRedirect(
                    request.getContextPath() + "/admin/categories");
        }
    }

    private void saveCategory(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        Integer categoryId = parseNonNegativeInt(
                request.getParameter("categoryId"));

        String name = trim(request.getParameter("categoryName"));
        String description = trim(request.getParameter("description"));
        String imageUrl = trim(request.getParameter("imageUrl"));

        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name is required.");
        }

        boolean active = "true".equalsIgnoreCase(
                request.getParameter("active"));

        Category category = new Category();
        category.setCategoryName(name);
        category.setDescription(description);
        category.setImageUrl(imageUrl);
        category.setActive(active);

        if (categoryId != null && categoryId > 0) {
            category.setCategoryId(categoryId);

            if (!categoryService.updateCategory(category)) {
                throw new IllegalArgumentException(
                        "Unable to update category.");
            }

            request.getSession().setAttribute(
                    "adminCategorySuccess",
                    "Category updated successfully.");

        } else {
            if (!categoryService.addCategory(category)) {
                throw new IllegalArgumentException(
                        "Unable to add category.");
            }

            request.getSession().setAttribute(
                    "adminCategorySuccess",
                    "Category added successfully.");
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/categories");
    }

    private void toggleStatus(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        Integer categoryId = parsePositiveInt(
                request.getParameter("categoryId"));

        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Invalid category ID.");
        }

        Category category =
                categoryService.getCategoryById(categoryId);

        if (category == null) {
            throw new IllegalArgumentException(
                    "Category not found.");
        }

        boolean updated = categoryService.updateCategoryStatus(
                categoryId, !category.isActive());

        if (!updated) {
            throw new IllegalArgumentException(
                    "Unable to update category status.");
        }

        request.getSession().setAttribute(
                "adminCategorySuccess",
                "Category status updated successfully.");

        response.sendRedirect(
                request.getContextPath() + "/admin/categories");
    }

    private void deleteCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws IOException {

        Integer categoryId = parsePositiveInt(
                request.getParameter("categoryId"));

        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Invalid category ID.");
        }

        if (!categoryService.deleteCategory(categoryId)) {
            throw new IllegalArgumentException(
                    "Unable to delete category.");
        }

        request.getSession().setAttribute(
                "adminCategorySuccess",
                "Category deleted successfully.");

        response.sendRedirect(
                request.getContextPath() + "/admin/categories");
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          Category category)
            throws ServletException, IOException {

        request.setAttribute("category", category);
        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/category-form.jsp");

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp")
                .forward(request, response);
    }

    private boolean isAdmin(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("loggedInUser") instanceof User)) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return false;
        }

        User user = (User) session.getAttribute("loggedInUser");

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access required.");
            return false;
        }

        return true;
    }

    private Integer parsePositiveInt(String value) {
        Integer number = parseNonNegativeInt(value);
        return number != null && number > 0 ? number : null;
    }

    private Integer parseNonNegativeInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            int number = Integer.parseInt(value.trim());
            return number >= 0 ? number : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
