package com.travelbuddy.entity;

import com.travelbuddy.entity.enums.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notif_user_created", columnList = "user_id,createdAt"))
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type = NotificationType.INFO;

    @Column(nullable = false, length = 300)
    private String message;

    /** Front-end route to open when the notification is clicked, e.g. /join-requests */
    @Column(length = 200)
    private String link;

    @Column(name = "is_seen", nullable = false)
    private boolean seen = false;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;
}
