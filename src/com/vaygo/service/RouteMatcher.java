package com.vaygo.service;

import com.vaygo.model.Ride;
import com.vaygo.model.RideMatchResult;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Smart Route Matching & Ride Compatibility Algorithm (Features 5.A and 5.D).
 */
public class RouteMatcher {

    /**
     * Matches and scores candidate rides against a passenger's desired pickup and destination.
     */
    public static List<RideMatchResult> matchRides(List<Ride> availableRides,
                                                  String passengerPickup,
                                                  String passengerDrop,
                                                  Timestamp preferredTime) {
        List<RideMatchResult> results = new ArrayList<>();
        if (passengerPickup == null || passengerDrop == null || availableRides == null) {
            return results;
        }

        String pSrc = passengerPickup.trim().toLowerCase();
        String pDst = passengerDrop.trim().toLowerCase();

        for (Ride ride : availableRides) {
            if (ride.getAvailableSeats() <= 0) continue;

            List<String> routeStops = buildRouteStops(ride);
            int pickupIdx = findBestStopIndex(routeStops, pSrc);
            int dropIdx = findBestStopIndex(routeStops, pDst);

            double overlapScore = 0.0;
            String matchType = "NONE";
            String explanation = "";

            if (pickupIdx != -1 && dropIdx != -1 && pickupIdx < dropIdx) {
                // Perfect directional segment match!
                // e.g. Driver: Rajpura(0) -> Zirakpur(1) -> Chandigarh(2)
                // Passenger: Zirakpur(1) -> Chandigarh(2)
                int totalSegments = Math.max(1, routeStops.size() - 1);
                int sharedSegments = dropIdx - pickupIdx;
                overlapScore = ((double) sharedSegments / totalSegments) * 100.0;

                if (pickupIdx == 0 && dropIdx == routeStops.size() - 1) {
                    matchType = "EXACT_DIRECT_MATCH";
                    explanation = "Direct route match from source to destination!";
                } else if (pickupIdx == 0) {
                    matchType = "WAYPOINT_DROP";
                    explanation = "Ride picks up at start and drops at intermediate waypoint: " + routeStops.get(dropIdx);
                } else if (dropIdx == routeStops.size() - 1) {
                    matchType = "WAYPOINT_PICKUP";
                    explanation = "Ride passes via your pickup point (" + routeStops.get(pickupIdx) + ") directly to destination!";
                } else {
                    matchType = "INTERMEDIATE_SEGMENT";
                    explanation = "Overlapping corridor: " + routeStops.get(pickupIdx) + " -> " + routeStops.get(dropIdx);
                }
            } else if (pickupIdx != -1 || dropIdx != -1) {
                // Partial overlap
                overlapScore = 45.0;
                matchType = "PARTIAL_MATCH";
                explanation = "Route partially aligns near " + (pickupIdx != -1 ? routeStops.get(pickupIdx) : routeStops.get(dropIdx));
            } else {
                // Check string fuzzy contains
                String allRouteText = (ride.getSourceLocation() + " " +
                        (ride.getViaWaypoints() != null ? ride.getViaWaypoints() : "") + " " +
                        ride.getDestinationLocation()).toLowerCase();
                
                boolean srcClose = allRouteText.contains(pSrc) || containsAnyWord(allRouteText, pSrc);
                boolean dstClose = allRouteText.contains(pDst) || containsAnyWord(allRouteText, pDst);

                if (srcClose && dstClose) {
                    overlapScore = 60.0;
                    matchType = "CORRIDOR_MATCH";
                    explanation = "Near commute corridor match";
                } else if (srcClose || dstClose) {
                    overlapScore = 30.0;
                    matchType = "NEARBY_MATCH";
                    explanation = "Passes near one of your locations";
                }
            }

            if (overlapScore > 0) {
                // Calculate time difference in minutes
                long timeDiffMinutes = 0;
                if (preferredTime != null && ride.getDepartureTime() != null) {
                    long diffMillis = Math.abs(ride.getDepartureTime().getTime() - preferredTime.getTime());
                    timeDiffMinutes = diffMillis / (60 * 1000);
                }

                // Time score component: 100% if within 15 mins, scales down if further
                double timeScore = Math.max(0.0, 100.0 - (timeDiffMinutes * 0.4));

                // Seat bonus: full seats bonus
                double seatScore = Math.min(100.0, (ride.getAvailableSeats() / (double) ride.getTotalSeats()) * 100.0);

                // Driver Trust Score bonus
                double trustBonus = (ride.getDriverTrustScore() / 5.0) * 100.0;

                // Weighted total Compatibility Score:
                // 55% Route overlap + 20% Time match + 15% Trust + 10% Seat availability
                double compatibilityScore = (overlapScore * 0.55) +
                        (timeScore * 0.20) +
                        (trustBonus * 0.15) +
                        (seatScore * 0.10);

                compatibilityScore = Math.min(100.0, Math.max(10.0, Math.round(compatibilityScore * 10.0) / 10.0));

                results.add(new RideMatchResult(
                        ride,
                        compatibilityScore,
                        overlapScore,
                        timeDiffMinutes,
                        matchType,
                        explanation
                ));
            }
        }

        // Rank by highest compatibility score first
        Collections.sort(results);
        return results;
    }

    private static List<String> buildRouteStops(Ride ride) {
        List<String> stops = new ArrayList<>();
        if (ride.getSourceLocation() != null) {
            stops.add(ride.getSourceLocation().trim().toLowerCase());
        }
        if (ride.getViaWaypoints() != null && !ride.getViaWaypoints().trim().isEmpty()) {
            String[] parts = ride.getViaWaypoints().split("[,;\\->]+");
            for (String p : parts) {
                String trimmed = p.trim().toLowerCase();
                if (!trimmed.isEmpty()) {
                    stops.add(trimmed);
                }
            }
        }
        if (ride.getDestinationLocation() != null) {
            stops.add(ride.getDestinationLocation().trim().toLowerCase());
        }
        return stops;
    }

    private static int findBestStopIndex(List<String> stops, String target) {
        for (int i = 0; i < stops.size(); i++) {
            String stop = stops.get(i);
            if (stop.equalsIgnoreCase(target) || stop.contains(target) || target.contains(stop)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean containsAnyWord(String text, String target) {
        String[] words = target.split("\\s+");
        for (String w : words) {
            if (w.length() >= 3 && text.contains(w)) {
                return true;
            }
        }
        return false;
    }
}
