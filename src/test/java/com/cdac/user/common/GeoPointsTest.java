package com.cdac.user.common;

import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Point;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeoPointsTest {

    @Test
    void longitudeIsXAndLatitudeIsY() {
        Point p = GeoPoints.of(18.5204, 73.8567); // Pune
        assertThat(p.getX()).isEqualTo(73.8567);
        assertThat(p.getY()).isEqualTo(18.5204);
        assertThat(p.getSRID()).isEqualTo(4326);
        assertThat(GeoPoints.lat(p)).isEqualTo(18.5204);
        assertThat(GeoPoints.lng(p)).isEqualTo(73.8567);
    }

    @Test
    void nullClearsAndOutOfRangeIsRejected() {
        assertThat(GeoPoints.of(null, 73.0)).isNull();
        assertThatThrownBy(() -> GeoPoints.of(95.0, 73.0)).isInstanceOf(IllegalArgumentException.class);
    }
}
