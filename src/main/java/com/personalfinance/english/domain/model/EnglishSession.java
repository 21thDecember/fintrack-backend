package com.personalfinance.english.domain.model;

import com.personalfinance.english.domain.enums.EnglishSessionMode;
import com.personalfinance.english.domain.enums.EnglishSkill;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "english_sessions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnglishSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EnglishSkill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private EnglishSessionMode mode = EnglishSessionMode.EXTENSIVE;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "goal_id")
    private UUID goalId;

    @Column(name = "resource_id")
    private UUID resourceId;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @Column(name = "duration_seconds", nullable = false)
    @Builder.Default
    private Integer durationSeconds = 0;

    @Column(name = "self_rating")
    private Integer selfRating;

    @Column(length = 20)
    private String difficulty;

    @Column(name = "outcome_notes", columnDefinition = "TEXT")
    private String outcomeNotes;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "STARTED"; // STARTED, COMPLETED, ABANDONED

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (createdAt == null) createdAt = now;
        if (startedAt == null) startedAt = now;
    }
}
