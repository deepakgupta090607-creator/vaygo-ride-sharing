package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.model.Review;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Review DAO for user feedback and trust scores.
 */
public class ReviewDAO {

    public int addReview(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (ride_id, reviewer_id, reviewee_id, rating, comment) VALUES (?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                review.getRideId(),
                review.getReviewerId(),
                review.getRevieweeId(),
                review.getRating(),
                review.getComment()
        );
        if (genId > 0) {
            review.setReviewId(genId);
            // Recalculate and update the reviewee's average trust score
            String updateTrust = "UPDATE users SET trust_score = ("
                    + "SELECT ROUND(AVG(rating), 2) FROM reviews WHERE reviewee_id = ?"
                    + ") WHERE user_id = ?";
            DBConnection.executeUpdate(updateTrust, review.getRevieweeId(), review.getRevieweeId());
        }
        return genId;
    }

    public List<Review> getReviewsForUser(int userId) throws SQLException {
        String sql = "SELECT r.*, u1.name AS reviewer_name, u2.name AS reviewee_name "
                + "FROM reviews r "
                + "JOIN users u1 ON r.reviewer_id = u1.user_id "
                + "JOIN users u2 ON r.reviewee_id = u2.user_id "
                + "WHERE r.reviewee_id = ? "
                + "ORDER BY r.review_id DESC";
        return DBConnection.queryList(sql, this::mapResultSetToReview, userId);
    }

    private Review mapResultSetToReview(ResultSet rs) throws SQLException {
        Review rev = new Review(
                rs.getInt("review_id"),
                rs.getInt("ride_id"),
                rs.getInt("reviewer_id"),
                rs.getInt("reviewee_id"),
                rs.getInt("rating"),
                rs.getString("comment")
        );
        rev.setCreatedAt(rs.getTimestamp("created_at"));
        rev.setReviewerName(rs.getString("reviewer_name"));
        rev.setRevieweeName(rs.getString("reviewee_name"));
        return rev;
    }
}
