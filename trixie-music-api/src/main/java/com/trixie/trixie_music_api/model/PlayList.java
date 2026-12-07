package com.trixie.trixie_music_api.model;

import com.trixie.trixie_music_api.util.UuidV7Generator;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "playlist")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayList {
    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Builder.Default
    @Column(name = "is_favorites", nullable = false)
    private Boolean isFavorites = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UuidV7Generator.generate();
        }
        if (this.isFavorites == null){
            this.isFavorites = false;
        }
    }
}