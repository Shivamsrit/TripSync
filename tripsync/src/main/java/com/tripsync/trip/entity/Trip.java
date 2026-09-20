package com.tripsync.trip.entity;

import com.tripsync.common.entity.BaseEntity;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "trips")
public class Trip extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,length = 150)
    private String tittle;

    @Column(nullable = false,length = 150)
    private String destination;

    @Column(length = 1000)
    private String description;

    @Column(name="start_date",nullable = false)
    private LocalDate startDate;

    @Column(name="end_date",nullable = false)
    private LocalDate endDate;

    @Column(precision = 12,scale = 2)//Precision = Total number of digits (before + after decimal). Scale = Number of digits after the decimal point.
    private BigDecimal budget;

    @Enumerated(EnumType.STRING)
    private TripStatus status = TripStatus.PLANNED;

    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
}

