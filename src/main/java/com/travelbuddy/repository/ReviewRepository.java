package com.travelbuddy.repository;

import com.travelbuddy.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = {"reviewer", "trip"})
    List<Review> findByRevieweeIdOrderByCreatedAtDesc(Long revieweeId);

    boolean existsByReviewerIdAndRevieweeIdAndTripId(Long reviewerId, Long revieweeId, Long tripId);

    long countByRevieweeId(Long revieweeId);

    @Query("select avg(r.rating) from Review r where r.reviewee.id = :userId")
    Double averageRating(@Param("userId") Long userId);
}
