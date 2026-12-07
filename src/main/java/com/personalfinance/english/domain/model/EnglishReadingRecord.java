package com.personalfinance.english.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "english_reading_records")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnglishReadingRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "session_id")
    private UUID sessionId;

    @Column(name = "resource_id")
    private UUID resourceId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "source_text", nullable = false, columnDefinition = "TEXT")
    private String sourceText;

    @Column(name = "reading_purpose", nullable = false, length = 30)
    @Builder.Default
    private String readingPurpose = "GENERAL";

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "quiz_json", columnDefinition = "TEXT")
    private String quizJson;

    @Column(name = "comprehension_score")
    private Integer comprehensionScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
