package com.travelbuddy.repository;

import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.enums.RequestStatus;
import com.travelbuddy.entity.enums.TripStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long>, JpaSpecificationExecutor<Trip> {

    @Override
    @EntityGraph(attributePaths = "host")
    Page<Trip> findAll(Specification<Trip> spec, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Trip t where t.id = :id")
    Optional<Trip> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "host")
    List<Trip> findByHostIdOrderByCreatedAtDesc(Long hostId);

    @EntityGraph(attributePaths = "host")
    List<Trip> findByHostIdAndStatusAndEndDateGreaterThanEqualOrderByStartDateAsc(Long hostId, TripStatus status,
                                                                                 LocalDate today);

    @Query("select t from Trip t join fetch t.host join t.joinRequests j "
            + "where j.requester.id = :userId and j.status = :status order by t.startDate asc")
    List<Trip> findJoinedTrips(@Param("userId") Long userId, @Param("status") RequestStatus status);

    long countByHostIdAndStatusNot(Long hostId, TripStatus status);

    long countByStatus(TripStatus status);

    @Query("select count(distinct lower(t.destination)) from Trip t where t.status <> "
            + "com.travelbuddy.entity.enums.TripStatus.DRAFT and (t.host.id = :userId or t.id in "
            + "(select j.trip.id from JoinRequest j where j.requester.id = :userId and j.status = "
            + "com.travelbuddy.entity.enums.RequestStatus.ACCEPTED))")
    long countDistinctPlaces(@Param("userId") Long userId);
}
