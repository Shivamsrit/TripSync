package com.tripsync.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;

@MappedSuperclass //It is useful when multiple entity classes share common fields, such as id, createdAt, and updatedAt.
public class BaseEntity {
    @Column(name="created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at",nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist // Execute this method automatically just before inserting a new entity into the database.
    protected void oncCreate(){
        LocalDateTime now = LocalDateTime.now();
        createdAt=now;
        updatedAt=now;
    }

    @PreUpdate //It automatically executes a method before an existing entity is updated in the database.
    protected void onUpdate(){
        updatedAt=LocalDateTime.now();
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
