package com.cdac.user.common;

public final class GeoPoints {
    private GeoPoints() {
    }

    public static Double lat(GeoPoint location) {
        return location == null ? null : location.getLatitude();
    }

    public static Double lng(GeoPoint location) {
        return location == null ? null : location.getLongitude();
    }

    public static GeoPoint of(Double lat, Double lng) {
        return lat == null && lng == null ? null : new GeoPoint(lat, lng);
    }
}
