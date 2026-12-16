import { Component, OnInit, inject, signal } from '@angular/core';
import { AlbumCard, ArtistCard, CatalogService, SongCard } from '../../core/services/catalog';
import { PlayerService } from '../../core/services/player';
import { AlbumCardComponent } from '../../shared/components/album-card/album-card';
import { ArtistCardComponent } from '../../shared/components/artist-card/artist-card';
import { SongRow } from '../../shared/components/song-row/song-row';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [ArtistCardComponent, AlbumCardComponent, SongRow],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home implements OnInit {
  private readonly catalogService = inject(CatalogService);
  readonly playerService = inject(PlayerService);

  isLoading = signal(true);
  isPersonalized = signal(false);

  featuredArtists = signal<ArtistCard[]>([]);
  recommendedAlbums = signal<AlbumCard[]>([]);
  recommendedSongs = signal<SongCard[]>([]);

  expandedAlbumId = signal<string | null>(null);
  loadingAlbumSongs = signal(false);
  albumSongsMap = signal<Record<string, SongCard[]>>({});

  ngOnInit(): void {
    this.loadHomeData();
  }

  loadHomeData(): void {
    this.isLoading.set(true);
    this.catalogService.getHomeRecommendations().subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.isPersonalized.set(res.data.personalized);
          this.featuredArtists.set(res.data.featuredArtists);
          this.recommendedAlbums.set(res.data.recommendedAlbums);
          this.recommendedSongs.set(res.data.recommendedSongs);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  toggleAlbum(albumId: string): void {
    if (this.expandedAlbumId() === albumId) {
      this.expandedAlbumId.set(null);
      return;
    }

    this.expandedAlbumId.set(albumId);

    if (!this.albumSongsMap()[albumId]) {
      this.loadingAlbumSongs.set(true);
      this.catalogService.getSongsByAlbum(albumId).subscribe({
        next: (res) => {
          if (res.status === 'success' && res.data) {
            this.albumSongsMap.update(map => ({ ...map, [albumId]: res.data }));
          }
          this.loadingAlbumSongs.set(false);
        },
        error: () => this.loadingAlbumSongs.set(false)
      });
    }
  }

  onToggleExpandedAlbumFavorite(album: AlbumCard, event: Event): void {
    event.stopPropagation();
    this.catalogService.toggleFavoriteAlbum(album.id).subscribe(res => {
      if (res.status === 'success') {
        album.isFavorite = res.data;
        this.catalogService.libraryUpdated$.next();
      }
    });
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }
}