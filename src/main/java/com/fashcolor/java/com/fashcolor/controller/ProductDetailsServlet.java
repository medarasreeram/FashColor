
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.fashcolor.model.Product;
import com.fashcolor.model.ProductVariant;
import com.fashcolor.model.ProductImage;

import com.fashcolor.service.ProductService;
import com.fashcolor.service.ProductVariantService;
import com.fashcolor.service.ProductImageService;

@WebServlet("/product")
public class ProductDetailsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductService productService;
    private ProductVariantService productVariantService;
    private ProductImageService productImageService;

    @Override
    public void init() throws ServletException {

        productService = new ProductService();
        productVariantService = new ProductVariantService();
        productImageService = new ProductImageService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idParameter = request.getParameter("id");

        if (idParameter == null || idParameter.isBlank()) {
            response.sendRedirect(
                    request.getContextPath() + "/products");
            return;
        }

        try {

            int productId = Integer.parseInt(idParameter);

            if (productId <= 0) {
                response.sendRedirect(
                        request.getContextPath() + "/products");
                return;
            }

            // Load product information
            Product product =
                    productService.getProductById(productId);

            if (product == null || !product.isActive()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Product not found.");
                return;
            }

            // Load product variants
            List<ProductVariant> variants =
                    productVariantService.getVariantsByProductId(
                            productId);

            // Load all product images
            List<ProductImage> images =
                    productImageService.getImagesByProductId(
                            productId);

            // Load primary product image
            ProductImage primaryImage =
                    productImageService.getPrimaryImage(
                            productId);

            // Send data to JSP
            request.setAttribute("product", product);
            request.setAttribute("variants", variants);
            request.setAttribute("images", images);
            request.setAttribute("primaryImage", primaryImage);

            // Set content page
            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/products/product-details.jsp");

            // Forward to shared layout
            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath() + "/products");
        }
    }
}
