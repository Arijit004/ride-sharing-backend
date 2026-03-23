package com.rsb.driver.repository;

import com.rsb.driver.entity.Driver;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverRepository extends JpaRepository<Driver, UUID> {

    Optional<Driver> findByEmail(String email);

    Optional<Driver> findByUserId(String userId);

    boolean existsByEmail(String email);

    @Query(value = """
        SELECT *
        FROM drivers
        WHERE status = 'ONLINE'
          AND location IS NOT NULL
        ORDER BY ST_DistanceSphere(
            location,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)
        )
        LIMIT 1
    """, nativeQuery = true)
    Optional<Driver> findTopAvailableByDistance(@Param("lat") double lat, @Param("lng") double lng);
}
