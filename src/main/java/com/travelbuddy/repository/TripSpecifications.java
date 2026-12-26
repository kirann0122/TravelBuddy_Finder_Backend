package com.travelbuddy.repository;

import com.travelbuddy.dto.TripDtos.TripSearchCriteria;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.enums.TripStatus;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Builds the WHERE clause for the "Explore trips" search. */
public final class TripSpecifications {

    private TripSpecifications() {
    }

    public static Specification<Trip> exploreTrips(TripSearchCriteria c, Collection<Long> hiddenHostIds) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("status"), TripStatus.PUBLISHED));
            p.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("endDate"), LocalDate.now()));

            if (c.q() != null && !c.q().isBlank()) {
                String like = "%" + c.q().trim().toLowerCase() + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), like),
                        cb.like(cb.lower(root.<String>get("destination")), like),
                        cb.like(cb.lower(root.<String>get("category")), like),
                        cb.like(cb.lower(root.<String>get("description")), like)));
            }
            if (c.category() != null && !c.category().isBlank() && !"all".equalsIgnoreCase(c.category().trim())) {
                p.add(cb.equal(cb.lower(root.<String>get("category")), c.category().trim().toLowerCase()));
            }
            // budget ranges overlap: trip [min..max] intersects wanted [minBudget..maxBudget]
            Expression<Integer> low = cb.coalesce(root.<Integer>get("budgetMin"), root.<Integer>get("budgetMax"));
            if (c.maxBudget() != null) {
                p.add(cb.lessThanOrEqualTo(low, c.maxBudget()));
            }
            if (c.minBudget() != null) {
                p.add(cb.greaterThanOrEqualTo(root.<Integer>get("budgetMax"), c.minBudget()));
            }
            if (c.startFrom() != null) {
                p.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("startDate"), c.startFrom()));
            }
            if (hiddenHostIds != null && !hiddenHostIds.isEmpty()) {
                p.add(cb.not(root.get("host").get("id").in(hiddenHostIds)));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
