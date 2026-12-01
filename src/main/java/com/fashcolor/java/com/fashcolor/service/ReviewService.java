
package com.fashcolor.service;

import java.util.List;

import com.fashcolor.dao.ReviewDAO;
import com.fashcolor.dao.impl.ReviewDAOImpl;
import com.fashcolor.model.Review;

public class ReviewService {

    private final ReviewDAO reviewDAO;

    // Default constructor
    public ReviewService() {
        this.reviewDAO = new ReviewDAOImpl();
    }

    // Constructor for dependency injection
    public ReviewService(ReviewDAO reviewDAO) {
        this.reviewDAO = reviewDAO;
    }

    // Add a new product review
    public boolean addReview(Review review) {

        validateReview(review);

        if (reviewDAO.hasUserReviewedProduct(
                review.getUserId(), review.getProductId())) {

            throw new IllegalArgumentException(
                    "You have already reviewed this product.");
        }

        return reviewDAO.addReview(review);
    }

    // Get review by ID
    public Review getReviewById(int reviewId) {

        validateReviewId(reviewId);

        return reviewDAO.getReviewById(reviewId);
    }

    // Get all reviews for a product
    public List<Review> getReviewsByProductId(int productId) {

        validateProductId(productId);

        return reviewDAO.getReviewsByProductId(productId);
    }

    // Get all reviews written by a user
    public List<Review> getReviewsByUserId(int userId) {

        validateUserId(userId);

        return reviewDAO.getReviewsByUserId(userId);
    }

    // Get a particular user's review for a product
    public Review getUserReviewForProduct(int userId, int productId) {

        validateUserId(userId);
        validateProductId(productId);

        return reviewDAO.getUserReviewForProduct(userId, productId);
    }

    // Update an existing review
    public boolean updateReview(Review review) {

        validateReview(review);

        if (review.getReviewId() <= 0) {
            throw new IllegalArgumentException("Invalid review ID.");
        }

        return reviewDAO.updateReview(review);
    }

    // Delete a review using its ID
    public boolean deleteReview(int reviewId) {

        validateReviewId(reviewId);

        return reviewDAO.deleteReview(reviewId);
    }

    // Delete all reviews belonging to a product
    public boolean deleteReviewsByProductId(int productId) {

        validateProductId(productId);

        return reviewDAO.deleteReviewsByProductId(productId);
    }

    // Check whether a user has already reviewed a product
    public boolean hasUserReviewedProduct(int userId, int productId) {

        validateUserId(userId);
        validateProductId(productId);

        return reviewDAO.hasUserReviewedProduct(userId, productId);
    }

    // Get the average rating of a product
    public double getAverageRating(int productId) {

        validateProductId(productId);

        return reviewDAO.getAverageRating(productId);
    }

    // Get the total number of reviews for a product
    public int getReviewCount(int productId) {

        validateProductId(productId);

        return reviewDAO.getReviewCount(productId);
    }

    // Get reviews having a particular rating
    public List<Review> getReviewsByRating(int productId, int rating) {

        validateProductId(productId);
        validateRating(rating);

        return reviewDAO.getReviewsByRating(productId, rating);
    }

    // Get the latest reviews for a product
    public List<Review> getLatestReviews(int productId, int limit) {

        validateProductId(productId);

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Review limit must be greater than zero.");
        }

        return reviewDAO.getLatestReviews(productId, limit);
    }

    // Check whether a review belongs to a user
    public boolean reviewBelongsToUser(int userId, int reviewId) {

        validateUserId(userId);
        validateReviewId(reviewId);

        return reviewDAO.reviewBelongsToUser(userId, reviewId);
    }

    // Validate review details
    private void validateReview(Review review) {

        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null.");
        }

        if (review.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (review.getProductId() <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }

        validateRating(review.getRating());
    }

    // Validate rating between 1 and 5
    private void validateRating(int rating) {

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }
    }

    // Validate user ID
    private void validateUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    // Validate product ID
    private void validateProductId(int productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }
    }

    // Validate review ID
    private void validateReviewId(int reviewId) {

        if (reviewId <= 0) {
            throw new IllegalArgumentException("Invalid review ID.");
        }
    }
}
