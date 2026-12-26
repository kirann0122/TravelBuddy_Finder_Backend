package com.travelbuddy.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "saved_trips",
        uniqueConstraints = @UniqueConstraint(name = "uk_saved_user_trip", columnNames = {"user_id", "trip_id"}))
@Getter
@Setter
@NoArgsConstructor
public class SavedTrip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;
}
