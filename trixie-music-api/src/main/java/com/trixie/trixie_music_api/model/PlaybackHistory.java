package com.trixie.trixie_music_api.model;

import com.trixie.trixie_music_api.util.UuidV7Generator;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "playback_history",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_user_song_history",
            columnNames = {"user_id", "song_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaybackHistory {
    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Builder.Default
    @Column(name = "play_count", nullable = false)
    private Long playCount = 0L;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;

    @Column(name = "last_played_at", nullable = false)
    private LocalDateTime lastPlayedAt;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UuidV7Generator.generate();
        }
        if (this.playCount == null) {
            this.playCount = 0L;
        }
        if (this.lastPlayedAt == null) {
            this.lastPlayedAt = LocalDateTime.now();
        }
    }
}