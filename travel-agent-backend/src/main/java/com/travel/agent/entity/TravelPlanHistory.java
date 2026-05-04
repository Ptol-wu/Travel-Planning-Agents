package com.travel.agent.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "travel_plan_history", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_user_status", columnList = "user_id, status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelPlanHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "departure", nullable = false, length = 100)
    private String departure;

    @Column(name = "destination", nullable = false, length = 100)
    private String destination;

    @Column(name = "travel_date", length = 20)
    private String travelDate;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @Column(name = "budget", nullable = false)
    private Double budget;

    @Column(name = "total_cost")
    private Double totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PlanStatus status = PlanStatus.PROCESSING;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Lob
    @Column(name = "result_data", columnDefinition = "LONGTEXT")
    private String resultData;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum PlanStatus {
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
