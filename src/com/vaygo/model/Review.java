package com.vaygo.model;

import java.sql.Timestamp;

/**
 * Review model for user ratings and community trust score calculation.
 */
public class Review {
    private int reviewId;
    private int rideId;
    private int reviewerId;
    private int revieweeId;
    private int rating; // 1 to 5
    private String comment;
    private Timestamp createdAt;

    // View fields
    private String reviewerName;
    private String revieweeName;

    public Review() {}

    public Review(int reviewId, int rideId, int reviewerId, int revieweeId, int rating, String comment) {
        this.reviewId = reviewId;
        this.rideId = rideId;
        this.reviewerId = reviewerId;
        this.revieweeId = revieweeId;
        this.rating = rating;
        this.comment = comment;
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getRideId() {
        return rideId;
    }

    public void setRideId(int rideId) {
        this.rideId = rideId;
    }

    public int getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }

    public int getRevieweeId() {
        return revieweeId;
    }

    public void setRevieweeId(int revieweeId) {
        this.revieweeId = revieweeId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = Math.max(1, Math.min(5, rating));
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getRevieweeName() {
        return revieweeName;
    }

    public void setRevieweeName(String revieweeName) {
        this.revieweeName = revieweeName;
    }

    @Override
    public String toString() {
        return String.format("⭐ %d/5: %s", rating, comment);
    }
}
