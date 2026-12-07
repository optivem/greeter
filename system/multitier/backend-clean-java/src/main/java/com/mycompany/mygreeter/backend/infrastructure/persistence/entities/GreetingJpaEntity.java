package com.mycompany.mygreeter.backend.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "greetings")
public class GreetingJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private long userId;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column(name = "greeted_at", nullable = false)
    private Instant greetedAt;

    protected GreetingJpaEntity() {
    }

    public GreetingJpaEntity(long userId, String userName, Instant greetedAt) {
        this.userId = userId;
        this.userName = userName;
        this.greetedAt = greetedAt;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public Instant getGreetedAt() {
        return greetedAt;
    }
}
