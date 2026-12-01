
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import com.fashcolor.model.Product;
import com.fashcolor.model.ProductVariant;
import com.fashcolor.model.User;
import com.fashcolor.service.ProductService;
import com.fashcolor.service.ProductVariantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/inventory")
public class AdminInventoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductService productService;
    private ProductVariantService productVariantService;

    @Override
    public void init() throws ServletException {
        productService = new ProductService();
        productVariantService = new ProductVariantService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        loadInventory(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        HttpSession session = request.getSession();

        try {

            String action = request.getParameter("action");

            if (!"updateVariantStock".equals(action)) {
                throw new IllegalArgumentException(
                        "Invalid inventory action.");
            }

            int variantId = Integer.parseInt(
                    request.getParameter("variantId"));

            int stockQuantity = Integer.parseInt(
                    request.getParameter("stockQuantity"));

            if (variantId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid variant ID.");
            }

            if (stockQuantity < 0 || stockQuantity > 1000000) {
                throw new IllegalArgumentException(
                        "Stock quantity must be between 0 and 1000000.");
            }

            ProductVariant variant =
                    productVariantService.getVariantById(variantId);

            if (variant == null) {
                throw new IllegalArgumentException(
                        "Product variant not found.");
            }

            boolean updated =
                    productVariantService.updateVariantStock(
                            variantId, stockQuantity);

            if (updated) {

                session.setAttribute(
                        "adminInventorySuccess",
                        "Variant stock updated successfully. "
                        + "Parent product stock was synchronized."
                );

            } else {

                session.setAttribute(
                        "adminInventoryError",
                        "Unable to update variant stock."
                );
            }

        } catch (NumberFormatException e) {

            session.setAttribute(
                    "adminInventoryError",
                    "Please enter a valid variant ID and stock quantity."
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "adminInventoryError",
                    e.getMessage()
            );

        } catch (Exception e) {

            e.printStackTrace();

            session.setAttribute(
                    "adminInventoryError",
                    "An unexpected error occurred while updating inventory."
            );
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/inventory"
        );
    }

    private void loadInventory(HttpServletRequest request,
                               HttpServletResponse response)
            throws ServletException, IOException {

        List<Product> products = productService.getAllProducts();

        if (products == null) {
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load products."
            );
            return;
        }

        int lowStockCount = 0;
        int outOfStockCount = 0;
        int totalVariants = 0;
        int lowStockVariants = 0;
        int outOfStockVariants = 0;

        for (Product product : products) {

            List<ProductVariant> variants =
                    productVariantService.getVariantsByProductId(
                            product.getProductId());

            product.setVariants(variants);

            if (variants != null && !variants.isEmpty()) {

                totalVariants += variants.size();

                for (ProductVariant variant : variants) {

                    if (variant.getStockQuantity() <= 0) {
                        outOfStockVariants++;
                    } else if (variant.getStockQuantity() <= 5) {
                        lowStockVariants++;
                    }
                }

            } else {

                if (product.getStockQuantity() <= 0) {
                    outOfStockCount++;
                } else if (product.getStockQuantity() <= 5) {
                    lowStockCount++;
                }
            }
        }

        request.setAttribute("products", products);
        request.setAttribute("totalProducts", products.size());
        request.setAttribute("lowStockCount", lowStockCount);
        request.setAttribute("outOfStockCount", outOfStockCount);
        request.setAttribute("totalVariants", totalVariants);
        request.setAttribute("lowStockVariants", lowStockVariants);
        request.setAttribute("outOfStockVariants", outOfStockVariants);

        HttpSession session = request.getSession();

        request.setAttribute(
                "successMessage",
                session.getAttribute("adminInventorySuccess")
        );

        request.setAttribute(
                "errorMessage",
                session.getAttribute("adminInventoryError")
        );

        session.removeAttribute("adminInventorySuccess");
        session.removeAttribute("adminInventoryError");

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/inventory.jsp"
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp"
        ).forward(request, response);
    }

    private boolean isAdmin(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return false;
        }

        User user = (User) session.getAttribute("loggedInUser");

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access required."
            );

            return false;
        }

        return true;
    }
}
