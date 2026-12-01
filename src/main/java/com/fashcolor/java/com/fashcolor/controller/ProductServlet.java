
package com.fashcolor.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.model.Product;
import com.fashcolor.service.ProductService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductService productService;

    private static final int PAGE_SIZE = 12;

    @Override
    public void init() throws ServletException {
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Read search and filter parameters
        String keyword = request.getParameter("q");
        String brand = request.getParameter("brand");

        Integer categoryId = parseInteger(
                request.getParameter("categoryId")
        );

        BigDecimal minPrice = parseDecimal(
                request.getParameter("minPrice")
        );

        BigDecimal maxPrice = parseDecimal(
                request.getParameter("maxPrice")
        );

        Boolean inStock = parseBoolean(
                request.getParameter("inStock")
        );

        String sortBy = request.getParameter("sortBy");
        String sortDirection = request.getParameter("sortDirection");

        // Set default sorting
        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = "created";
        }

        if (sortDirection == null || sortDirection.trim().isEmpty()) {
            sortDirection = "DESC";
        }

        // Read pagination parameter
        Integer requestedPage = parseInteger(
                request.getParameter("page")
        );

        int pageNumber = requestedPage == null
                ? 1
                : Math.max(requestedPage, 1);

        // Get filtered product count
        int totalProducts = productService.getFilteredProductCount(
                keyword,
                categoryId,
                brand,
                minPrice,
                maxPrice,
                inStock
        );

        // Calculate total pages
        int totalPages = (int) Math.ceil(
                (double) totalProducts / PAGE_SIZE
        );

        // Prevent requesting a page beyond the available pages
        if (totalPages > 0 && pageNumber > totalPages) {
            pageNumber = totalPages;
        }

        // Fetch products
        List<Product> products = productService.filterProducts(
                keyword,
                categoryId,
                brand,
                minPrice,
                maxPrice,
                inStock,
                sortBy,
                sortDirection,
                pageNumber,
                PAGE_SIZE
        );

        // Send data to JSP
        request.setAttribute("products", products);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("currentPage", pageNumber);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", PAGE_SIZE);

        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("brand", brand);
        request.setAttribute("minPrice", minPrice);
        request.setAttribute("maxPrice", maxPrice);
        request.setAttribute("inStock", inStock);
        request.setAttribute("sortBy", sortBy);
        request.setAttribute("sortDirection", sortDirection);

        // Send price range and brand data
        request.setAttribute(
                "minimumPrice",
                productService.getMinimumProductPrice()
        );

        request.setAttribute(
                "maximumPrice",
                productService.getMaximumProductPrice()
        );

        request.setAttribute(
                "brands",
                productService.getAllBrands()
        );

        // Set the page to display inside the shared layout
        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/products/products.jsp"
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp"
        ).forward(request, response);
    }

    // Convert request parameter to Integer safely
    private Integer parseInteger(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Convert request parameter to BigDecimal safely
    private BigDecimal parseDecimal(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            BigDecimal number = new BigDecimal(value.trim());

            if (number.compareTo(BigDecimal.ZERO) < 0) {
                return null;
            }

            return number;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Convert request parameter to Boolean safely
    private Boolean parseBoolean(String value) {

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }

        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        return null;
    }
}
