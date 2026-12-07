package com.personalfinance.english.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "english_vocabulary_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnglishVocabularyItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 255)
    private String term;

    @Column(name = "normalized_term", nullable = false, length = 255)
    private String normalizedTerm;

    @Column(name = "item_type", nullable = false, length = 30)
    @Builder.Default
    private String itemType = "WORD"; // WORD, PHRASE, COLLOCATION, IDIOM, SENTENCE_PATTERN

    @Column(name = "pronunciation_text", length = 150)
    private String pronunciationText;

    @Column(name = "definition_english", columnDefinition = "TEXT")
    private String definitionEnglish;

    @Column(name = "meaning_vietnamese", columnDefinition = "TEXT")
    private String meaningVietnamese;

    @Column(name = "example_sentence", columnDefinition = "TEXT")
    private String exampleSentence;

    @Column(name = "learner_example", columnDefinition = "TEXT")
    private String learnerExample;

    @Column(name = "part_of_speech", length = 50)
    private String partOfSpeech;

    @Column(columnDefinition = "TEXT")
    private String collocations;

    @Column(name = "word_family", columnDefinition = "TEXT")
    private String wordFamily;

    @Column(columnDefinition = "TEXT")
    private String synonyms;

    @Column(name = "source_resource_id")
    private UUID sourceResourceId;

    @Column(name = "source_session_id")
    private UUID sourceSessionId;

    @Column(length = 500)
    private String tags;

    @Column(length = 20)
    private String level;

    @Column(nullable = false)
    @Builder.Default
    private Integer confidence = 1;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, MASTERED, ARCHIVED

    @Column(name = "next_review_at", nullable = false)
    private OffsetDateTime nextReviewAt;

    @Column(name = "interval_days", nullable = false)
    @Builder.Default
    private Integer intervalDays = 0;

    @Column(name = "review_count", nullable = false)
    @Builder.Default
    private Integer reviewCount = 0;

    @Column(name = "lapse_count", nullable = false)
    @Builder.Default
    private Integer lapseCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (nextReviewAt == null) nextReviewAt = now;
        if (normalizedTerm == null && term != null) {
            normalizedTerm = term.trim().toLowerCase();
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
        if (term != null) {
            normalizedTerm = term.trim().toLowerCase();
        }
    }
}
