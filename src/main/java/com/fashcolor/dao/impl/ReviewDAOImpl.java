
package com.fashcolor.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.ReviewDAO;
import com.fashcolor.model.Review;
import com.fashcolor.util.DBConnection;

public class ReviewDAOImpl implements ReviewDAO {

    // Add a new product review
    @Override
    public boolean addReview(Review review) {

        if (review.getRating() < 1 || review.getRating() > 5) {
            return false;
        }

        String sql = "INSERT INTO reviews "
                + "(user_id, product_id, rating, comment) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, review.getUserId());
            ps.setInt(2, review.getProductId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get review by ID
    @Override
    public Review getReviewById(int reviewId) {

        String sql = "SELECT * FROM reviews WHERE review_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reviewId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapReview(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get all reviews for a product
    @Override
    public List<Review> getReviewsByProductId(int productId) {

        List<Review> reviews = new ArrayList<>();

        String sql = "SELECT * FROM reviews "
                + "WHERE product_id = ? ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    // Get all reviews written by a user
    @Override
    public List<Review> getReviewsByUserId(int userId) {

        List<Review> reviews = new ArrayList<>();

        String sql = "SELECT * FROM reviews "
                + "WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    // Get a user's review for a particular product
    @Override
    public Review getUserReviewForProduct(int userId, int productId) {

        String sql = "SELECT * FROM reviews "
                + "WHERE user_id = ? AND product_id = ? LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapReview(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update an existing review
    @Override
    public boolean updateReview(Review review) {

        if (review.getRating() < 1 || review.getRating() > 5) {
            return false;
        }

        String sql = "UPDATE reviews SET rating = ?, comment = ? "
                + "WHERE review_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, review.getRating());
            ps.setString(2, review.getComment());
            ps.setInt(3, review.getReviewId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Delete review by ID
    @Override
    public boolean deleteReview(int reviewId) {

        String sql = "DELETE FROM reviews WHERE review_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reviewId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Delete all reviews for a product
    @Override
    public boolean deleteReviewsByProductId(int productId) {

        String sql = "DELETE FROM reviews WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() >= 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Check whether a user has reviewed a product
    @Override
    public boolean hasUserReviewedProduct(int userId, int productId) {

        String sql = "SELECT COUNT(*) FROM reviews "
                + "WHERE user_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Calculate average rating for a product
    @Override
    public double getAverageRating(int productId) {

        String sql = "SELECT COALESCE(AVG(rating), 0) "
                + "FROM reviews WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    // Get total number of reviews for a product
    @Override
    public int getReviewCount(int productId) {

        String sql = "SELECT COUNT(*) FROM reviews WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Get reviews by rating
    @Override
    public List<Review> getReviewsByRating(int productId, int rating) {

        List<Review> reviews = new ArrayList<>();

        if (rating < 1 || rating > 5) {
            return reviews;
        }

        String sql = "SELECT * FROM reviews "
                + "WHERE product_id = ? AND rating = ? "
                + "ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, rating);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    // Get latest reviews for a product
    @Override
    public List<Review> getLatestReviews(int productId, int limit) {

        List<Review> reviews = new ArrayList<>();

        if (limit <= 0) {
            return reviews;
        }

        String sql = "SELECT * FROM reviews "
                + "WHERE product_id = ? "
                + "ORDER BY created_at DESC LIMIT ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    // Check whether a review belongs to a user
    @Override
    public boolean reviewBelongsToUser(int userId, int reviewId) {

        String sql = "SELECT COUNT(*) FROM reviews "
                + "WHERE user_id = ? AND review_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, reviewId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Convert database result into Review object
    private Review mapReview(ResultSet rs) throws SQLException {

        Review review = new Review();

        review.setReviewId(rs.getInt("review_id"));
        review.setUserId(rs.getInt("user_id"));
        review.setProductId(rs.getInt("product_id"));
        review.setRating(rs.getInt("rating"));
        review.setComment(rs.getString("comment"));

        if (rs.getTimestamp("created_at") != null) {
            review.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            review.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return review;
    }
}
