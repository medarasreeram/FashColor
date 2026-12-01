
package com.fashcolor.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.model.Category;
import com.fashcolor.model.Product;
import com.fashcolor.model.User;
import com.fashcolor.service.CategoryService;
import com.fashcolor.service.ProductService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductService productService;
    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        productService = new ProductService();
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
            showProductForm(request, response, null);
            return;
        }

        if ("edit".equalsIgnoreCase(action)) {
            Integer productId = parsePositiveInt(
                    request.getParameter("id"));

            if (productId == null) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid product ID.");
                return;
            }

            Product product = productService.getProductById(productId);

            if (product == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Product not found.");
                return;
            }

            showProductForm(request, response, product);
            return;
        }

        List<Product> products = productService.getAllProducts();

        request.setAttribute("products", products);
        request.setAttribute("totalProducts",
                productService.getTotalProductCount());

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/products.jsp");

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
                saveProduct(request, response);
                return;
            }

            if ("toggleStatus".equalsIgnoreCase(action)) {
                toggleProductStatus(request, response);
                return;
            }

            if ("delete".equalsIgnoreCase(action)) {
                deleteProduct(request, response);
                return;
            }

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid admin product action.");

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "adminProductError", e.getMessage());

            response.sendRedirect(
                    request.getContextPath() + "/admin/products");
        }
    }

    private void saveProduct(HttpServletRequest request,
                             HttpServletResponse response)
            throws IOException {

        Integer productId = parseNonNegativeInt(
                request.getParameter("productId"));

        Integer categoryId = parsePositiveInt(
                request.getParameter("categoryId"));

        String productName = trim(request.getParameter("productName"));
        String brand = trim(request.getParameter("brand"));
        String description = trim(request.getParameter("description"));
        String sku = trim(request.getParameter("sku"));
        String priceText = trim(request.getParameter("price"));
        String stockText = trim(request.getParameter("stockQuantity"));

        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Please select a valid category.");
        }

        if (productName == null || productName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (sku == null || sku.isEmpty()) {
            throw new IllegalArgumentException(
                    "Product SKU is required.");
        }

        BigDecimal price;

        try {
            price = new BigDecimal(priceText);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Please enter a valid product price.");
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Product price must be greater than zero.");
        }

        Integer stock = parseNonNegativeInt(stockText);

        if (stock == null) {
            throw new IllegalArgumentException(
                    "Please enter a valid stock quantity.");
        }

        boolean active = "true".equalsIgnoreCase(
                request.getParameter("active"));

        Product product = new Product();

        product.setCategoryId(categoryId);
        product.setProductName(productName);
        product.setBrand(brand);
        product.setDescription(description);
        product.setSku(sku);
        product.setPrice(price);
        product.setStockQuantity(stock);
        product.setActive(active);

        if (productId != null && productId > 0) {

            product.setProductId(productId);

            if (!productService.updateProduct(product)) {
                throw new IllegalArgumentException(
                        "Unable to update product.");
            }

            request.getSession().setAttribute(
                    "adminProductSuccess",
                    "Product updated successfully.");

        } else {

            if (!productService.addProduct(product)) {
                throw new IllegalArgumentException(
                        "Unable to add product.");
            }

            request.getSession().setAttribute(
                    "adminProductSuccess",
                    "Product added successfully.");
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/products");
    }

    private void toggleProductStatus(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        Integer productId = parsePositiveInt(
                request.getParameter("productId"));

        if (productId == null) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        Product product = productService.getProductById(productId);

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found.");
        }

        boolean updated = productService.updateProductStatus(
                productId, !product.isActive());

        if (!updated) {
            throw new IllegalArgumentException(
                    "Unable to update product status.");
        }

        request.getSession().setAttribute(
                "adminProductSuccess",
                "Product status updated successfully.");

        response.sendRedirect(
                request.getContextPath() + "/admin/products");
    }

    private void deleteProduct(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        Integer productId = parsePositiveInt(
                request.getParameter("productId"));

        if (productId == null) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        boolean deleted = productService.deleteProduct(productId);

        if (!deleted) {
            throw new IllegalArgumentException(
                    "Unable to delete product. It may be linked to existing records.");
        }

        request.getSession().setAttribute(
                "adminProductSuccess",
                "Product deleted successfully.");

        response.sendRedirect(
                request.getContextPath() + "/admin/products");
    }

    private void showProductForm(
            HttpServletRequest request,
            HttpServletResponse response,
            Product product)
            throws ServletException, IOException {

        List<Category> categories =
                categoryService.getActiveCategories();

        request.setAttribute("categories", categories);
        request.setAttribute("product", product);

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/product-form.jsp");

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp")
                .forward(request, response);
    }

    private boolean isAdmin(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("loggedInUser") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login");
            return false;
        }

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        User user = (User) loggedInUser;

        if (user.getRole() == null ||
                !"ADMIN".equalsIgnoreCase(user.getRole())) {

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
