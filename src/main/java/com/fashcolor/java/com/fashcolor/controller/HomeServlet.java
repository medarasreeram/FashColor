
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import com.fashcolor.model.Product;
import com.fashcolor.service.ProductService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductService productService;

    @Override
    public void init() throws ServletException {
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Get active products with primary images already attached
        List<Product> activeProducts =
                productService.getActiveProducts();

        // Limit homepage products to 8
        if (activeProducts != null && activeProducts.size() > 8) {
            activeProducts = activeProducts.subList(0, 8);
        }

        // Send featured products to homepage
        request.setAttribute("featuredProducts", activeProducts);

        // Set homepage JSP
        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/home.jsp"
        );

        // Forward to shared layout
        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp"
        ).forward(request, response);
    }
}
