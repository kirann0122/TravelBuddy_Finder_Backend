package com.travelbuddy.repository;

import com.travelbuddy.entity.JoinRequest;
import com.travelbuddy.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {

    Optional<JoinRequest> findByTripIdAndRequesterId(Long tripId, Long requesterId);

    boolean existsByTripIdAndRequesterIdAndStatus(Long tripId, Long requesterId, RequestStatus status);

    long countByTripIdAndStatus(Long tripId, RequestStatus status);

    long countByTripHostIdAndStatus(Long hostId, RequestStatus status);

    long countByRequesterIdAndStatus(Long requesterId, RequestStatus status);

    @EntityGraph(attributePaths = {"trip", "trip.host", "requester"})
    List<JoinRequest> findByTripHostIdOrderByCreatedAtDesc(Long hostId);

    @EntityGraph(attributePaths = {"trip", "trip.host", "requester"})
    List<JoinRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    @EntityGraph(attributePaths = {"requester"})
    List<JoinRequest> findByTripIdAndStatus(Long tripId, RequestStatus status);

    @Query("select j.trip.id, count(j) from JoinRequest j where j.trip.id in :tripIds "
            + "and j.status = com.travelbuddy.entity.enums.RequestStatus.ACCEPTED group by j.trip.id")
    List<Object[]> countAcceptedByTripIds(@Param("tripIds") Collection<Long> tripIds);

    @Query("select j from JoinRequest j where j.requester.id = :userId and j.trip.id in :tripIds")
    List<JoinRequest> findByRequesterAndTrips(@Param("userId") Long userId, @Param("tripIds") Collection<Long> tripIds);
}
