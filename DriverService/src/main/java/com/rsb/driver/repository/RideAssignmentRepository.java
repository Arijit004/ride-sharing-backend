package com.rsb.driver.repository;

import com.rsb.driver.entity.RideAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RideAssignmentRepository extends JpaRepository<RideAssignment, UUID> {

    boolean existsByRideId(String rideId);
    Optional<RideAssignment> findByRideId(String rideId);
}

