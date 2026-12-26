package com.travelbuddy.repository;

import com.travelbuddy.entity.SavedTrip;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SavedTripRepository extends JpaRepository<SavedTrip, Long> {

    Optional<SavedTrip> findByUserIdAndTripId(Long userId, Long tripId);

    boolean existsByUserIdAndTripId(Long userId, Long tripId);

    long countByUserId(Long userId);

    @EntityGraph(attributePaths = {"trip", "trip.host"})
    List<SavedTrip> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select s.trip.id from SavedTrip s where s.user.id = :userId and s.trip.id in :tripIds")
    List<Long> findSavedTripIds(@Param("userId") Long userId, @Param("tripIds") Collection<Long> tripIds);
}
