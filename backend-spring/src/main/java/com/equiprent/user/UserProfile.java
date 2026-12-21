package com.equiprent.user;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true,
            updatable = false
    )
    private User user;

    @Column(name = "profile_image_url", length = 2048)
    private String profileImageUrl;

    @Column(length = 500)
    private String bio;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String locality;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Required by JPA
    protected UserProfile() {
    }

    public UserProfile(
            User user,
            String profileImageUrl,
            String bio,
            String city,
            String locality) {

        this.user = Objects.requireNonNull(user);
        this.profileImageUrl = profileImageUrl;
        this.bio = bio;
        this.city = city;
        this.locality = locality;
    }

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = Instant.now();
    }

    public void updateDetails(String bio, String city, String locality) {
        this.bio=bio; this.city=city; this.locality=locality;
    }
    public void updateImage(String url) { this.profileImageUrl=url; }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public String getLocality() {
        return locality;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}