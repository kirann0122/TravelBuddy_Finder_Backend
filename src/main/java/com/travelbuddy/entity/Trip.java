package com.travelbuddy.entity;

import com.travelbuddy.entity.enums.TripStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "trips", indexes = {
        @Index(name = "idx_trips_status_start", columnList = "status,startDate"),
        @Index(name = "idx_trips_host", columnList = "host_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 150)
    private String destination;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private Integer budgetMin;

    @Column(nullable = false)
    private Integer budgetMax;

    /** Total group size including the host. */
    @Column(nullable = false)
    private int capacity;

    @Column(length = 60)
    private String category;

    @Column(length = 3000)
    private String description;

    @Column(length = 500)
    private String imageUrl;
    private String imagePublicId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripStatus status = TripStatus.PUBLISHED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "host_id")
    private User host;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "trip_interests", joinColumns = @JoinColumn(name = "trip_id"))
    @Column(name = "interest", length = 60)
    private Set<String> interests = new LinkedHashSet<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.REMOVE)
    private List<JoinRequest> joinRequests = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.REMOVE)
    private List<SavedTrip> savedTrips = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.REMOVE)
    private List<Review> reviews = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;
}
