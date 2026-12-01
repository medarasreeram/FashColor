
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Review;

public interface ReviewDAO {

    // Add a new product review
    boolean addReview(Review review);

    // Find a review using its ID
    Review getReviewById(int reviewId);

    // Get all reviews for a product
    List<Review> getReviewsByProductId(int productId);

    // Get all reviews written by a user
    List<Review> getReviewsByUserId(int userId);

    // Get a particular user's review for a product
    Review getUserReviewForProduct(int userId, int productId);

    // Update an existing review
    boolean updateReview(Review review);

    // Delete a review using its ID
    boolean deleteReview(int reviewId);

    // Delete all reviews belonging to a product
    boolean deleteReviewsByProductId(int productId);

    // Check whether a user has already reviewed a product
    boolean hasUserReviewedProduct(int userId, int productId);

    // Get the average rating of a product
    double getAverageRating(int productId);

    // Get the total number of reviews for a product
    int getReviewCount(int productId);

    // Get reviews having a particular rating
    List<Review> getReviewsByRating(int productId, int rating);

    // Get the latest reviews for a product
    List<Review> getLatestReviews(int productId, int limit);

    // Check whether a review belongs to a user
    boolean reviewBelongsToUser(int userId, int reviewId);

}
