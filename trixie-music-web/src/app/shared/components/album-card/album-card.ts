import { Component, Input, OnChanges, inject, model, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AlbumCard, CatalogService, SongCard } from '../../../core/services/catalog';
import { PlayerService } from '../../../core/services/player';
import { SongRow } from '../song-row/song-row';

@Component({
  selector: 'app-album-card',
  standalone: true,
  imports: [RouterLink, SongRow],
  templateUrl: './album-card.html'
})
export class AlbumCardComponent implements OnChanges {
  @Input({ required: true }) album!: AlbumCard;
  @Input() showArtist = true;
  expanded = model(false);

  private readonly catalogService = inject(CatalogService);
  readonly playerService = inject(PlayerService);

  isFav = signal(false);
  isLoadingSongs = signal(false);
  songs = signal<SongCard[]>([]);
  private songsLoaded = false;

  ngOnChanges(): void {
    const raw = this.album as any;
    this.isFav.set(Boolean(raw?.favorite ?? raw?.isFavorite));

    if (this.expanded() && !this.songsLoaded) {
      this.fetchSongs();
    }
  }

  toggleExpand(event?: Event): void {
    event?.stopPropagation();
    const next = !this.expanded();
    this.expanded.set(next);
    if (next && !this.songsLoaded) {
      this.fetchSongs();
    }
  }

  private fetchSongs(): void {
    this.isLoadingSongs.set(true);
    this.catalogService.getSongsByAlbum(this.album.id).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.songs.set(res.data);
          this.songsLoaded = true;
        }
        this.isLoadingSongs.set(false);
      },
      error: () => this.isLoadingSongs.set(false)
    });
  }

  onToggleFavorite(event: Event): void {
    event.stopPropagation();

    const optimistic = !this.isFav();
    this.isFav.set(optimistic);
    (this.album as any).favorite = optimistic;
    this.album.isFavorite = optimistic;

    this.catalogService.toggleFavoriteAlbum(this.album.id).subscribe({
      next: (res) => {
        if (res.status === 'success' && typeof res.data === 'boolean') {
          this.isFav.set(res.data);
          (this.album as any).favorite = res.data;
          this.album.isFavorite = res.data;
        }
        this.catalogService.libraryUpdated$.next();
      },
      error: () => {
        this.isFav.set(!optimistic);
        (this.album as any).favorite = !optimistic;
        this.album.isFavorite = !optimistic;
      }
    });
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }
}