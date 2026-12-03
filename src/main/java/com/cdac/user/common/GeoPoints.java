package com.cdac.user.common;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

/**
 * Builds and reads the JTS points stored in PostGIS {@code geography(Point, 4326)} columns.
 * JTS (like PostGIS) puts longitude in X and latitude in Y: always go through these helpers
 * rather than calling {@code new Coordinate(...)} directly.
 */
public final class GeoPoints {

    /** WGS 84, the SRID of every location column. */
    public static final int SRID = 4326;

    private static final GeometryFactory FACTORY = new GeometryFactory(new PrecisionModel(), SRID);

    private GeoPoints() {
    }

    /** A point from latitude and longitude, or null if either is null (clears a location). */
    public static Point of(Double lat, Double lng) {
        if (lat == null || lng == null) {
            return null;
        }
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new IllegalArgumentException("lat must be in [-90, 90] and lng in [-180, 180]");
        }
        return FACTORY.createPoint(new Coordinate(lng, lat));
    }

    public static Double lat(Point p) {
        return p == null ? null : p.getY();
    }

    public static Double lng(Point p) {
        return p == null ? null : p.getX();
    }
}
