package com.mycompany.mygreeter.backend.core.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** One greeting served: who was greeted (JSONPlaceholder user id and name) and when. */
@Entity
@Table(name = "greetings")
public class Greeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private long userId;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column(name = "greeted_at", nullable = false)
    private Instant greetedAt;

    protected Greeting() {
    }

    public Greeting(long userId, String userName, Instant greetedAt) {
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
