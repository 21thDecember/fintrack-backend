package com.personalfinance.english.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "english_vocabulary_review_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnglishVocabularyReviewEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "vocabulary_item_id", nullable = false)
    private UUID vocabularyItemId;

    @Column(name = "session_id")
    private UUID sessionId;

    @Column(name = "review_mode", nullable = false, length = 30)
    @Builder.Default
    private String reviewMode = "EN_TO_MEANING";

    @Column(nullable = false, length = 20)
    private String result; // AGAIN, HARD, GOOD, EASY

    @Column(name = "reviewed_at", nullable = false)
    private OffsetDateTime reviewedAt;

    @Column(name = "next_review_at", nullable = false)
    private OffsetDateTime nextReviewAt;

    @PrePersist
    public void prePersist() {
        if (reviewedAt == null) reviewedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
