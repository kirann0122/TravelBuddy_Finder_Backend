package com.travelbuddy.entity;

import com.travelbuddy.entity.enums.ReportStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    /** Short title, e.g. "Inappropriate message". */
    @Column(nullable = false, length = 150)
    private String reason;

    @Column(length = 1500)
    private String description;

    /** Plain ids (no foreign key) so a report survives deletion of the reported trip. */
    private Long targetUserId;
    private Long targetTripId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.OPEN;

    @Column(length = 1000)
    private String adminNote;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    private Instant resolvedAt;
}
