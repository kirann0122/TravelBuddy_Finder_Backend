package com.travelbuddy.entity;

import com.travelbuddy.entity.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 120)
    private String location;

    @Column(length = 600)
    private String bio;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_interests", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "interest", length = 60)
    private Set<String> interests = new LinkedHashSet<>();

    @Column(length = 500)
    private String avatarUrl;
    private String avatarPublicId;

    @Column(length = 500)
    private String coverUrl;
    private String coverPublicId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    /** false = suspended by an admin (cannot sign in). */
    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private double ratingAverage = 0.0;

    @Column(nullable = false)
    private int ratingCount = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;
}
