package com.rsb.ride.repository;

import com.rsb.ride.entity.RideAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RideAssignmentRepository extends JpaRepository<RideAssignment, UUID> {
    boolean existsByRideId(String rideId);
}
