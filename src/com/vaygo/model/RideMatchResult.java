package com.vaygo.model;

/**
 * RideMatchResult encapsulates Smart Route Matching and Compatibility Score.
 * Ranks rides based on route overlap, pickup/drop similarity, and time difference.
 */
public class RideMatchResult implements Comparable<RideMatchResult> {
    private Ride ride;
    private double compatibilityScore; // 0 to 100%
    private double routeOverlapPercentage;
    private long departureDiffMinutes;
    private String matchType; // "DIRECT_MATCH", "WAYPOINT_PICKUP", "WAYPOINT_DROP", "INTERMEDIATE_SEGMENT", "APPROXIMATE"
    private String explanation;

    public RideMatchResult(Ride ride, double compatibilityScore, double routeOverlapPercentage,
                           long departureDiffMinutes, String matchType, String explanation) {
        this.ride = ride;
        this.compatibilityScore = compatibilityScore;
        this.routeOverlapPercentage = routeOverlapPercentage;
        this.departureDiffMinutes = departureDiffMinutes;
        this.matchType = matchType;
        this.explanation = explanation;
    }

    public Ride getRide() {
        return ride;
    }

    public void setRide(Ride ride) {
        this.ride = ride;
    }

    public double getCompatibilityScore() {
        return compatibilityScore;
    }

    public void setCompatibilityScore(double compatibilityScore) {
        this.compatibilityScore = compatibilityScore;
    }

    public double getRouteOverlapPercentage() {
        return routeOverlapPercentage;
    }

    public void setRouteOverlapPercentage(double routeOverlapPercentage) {
        this.routeOverlapPercentage = routeOverlapPercentage;
    }

    public long getDepartureDiffMinutes() {
        return departureDiffMinutes;
    }

    public void setDepartureDiffMinutes(long departureDiffMinutes) {
        this.departureDiffMinutes = departureDiffMinutes;
    }

    public String getMatchType() {
        return matchType;
    }

    public void setMatchType(String matchType) {
        this.matchType = matchType;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    @Override
    public int compareTo(RideMatchResult other) {
        // Descending order of compatibility score (higher score first)
        return Double.compare(other.compatibilityScore, this.compatibilityScore);
    }

    @Override
    public String toString() {
        return String.format("[%.1f%% Match] Ride #%d (%s -> %s) - %s",
                compatibilityScore, ride.getRideId(), ride.getSourceLocation(), ride.getDestinationLocation(), explanation);
    }
}
