import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { AlbumCard, ArtistPublicHeader, CatalogService, SongCard } from '../../core/services/catalog';
import { PlayerService } from '../../core/services/player';
import { AlbumCardComponent } from '../../shared/components/album-card/album-card';
import { SongRow } from '../../shared/components/song-row/song-row';

@Component({
  selector: 'app-artist-profile',
  standalone: true,
  imports: [SongRow, AlbumCardComponent],
  templateUrl: './artist-profile.html'
})
export class ArtistProfile implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly catalogService = inject(CatalogService);
  readonly playerService = inject(PlayerService);

  isLoading = signal(true);
  artist = signal<ArtistPublicHeader | null>(null);
  isFav = signal(false);
  expandedAlbumId = signal<string | null>(null);

  albums = signal<AlbumCard[]>([]);
  albumsPage = signal(0);
  albumsTotalPages = signal(0);

  singles = signal<SongCard[]>([]);
  singlesPage = signal(0);
  singlesTotalPages = signal(0);

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) this.loadArtist(id);
    });
  }

  private loadArtist(id: string): void {
    this.isLoading.set(true);
    this.expandedAlbumId.set(null);

    this.catalogService.getArtistPublicHeader(id).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.artist.set(res.data);
          const raw = res.data as any;
          this.isFav.set(Boolean(raw.favorite ?? raw.isFavorite));
          this.albums.set(res.data.topAlbums ?? []);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });

    this.loadAlbums(id, 0);
    this.loadSingles(id, 0);
  }

  loadAlbums(artistId: string, page: number): void {
    this.catalogService.getArtistPublicAlbums(artistId, page).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.albums.set(res.data.content);
        this.albumsPage.set(res.data.number);
        this.albumsTotalPages.set(res.data.totalPages);
      }
    });
  }

  loadSingles(artistId: string, page: number): void {
    this.catalogService.getArtistPublicSingles(artistId, page).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.singles.set(res.data.content);
        this.singlesPage.set(res.data.number);
        this.singlesTotalPages.set(res.data.totalPages);
      }
    });
  }

  toggleFavorite(): void {
    const current = this.artist();
    if (!current) return;

    const optimistic = !this.isFav();
    this.isFav.set(optimistic);

    this.catalogService.toggleFavoriteArtist(current.id).subscribe({
      next: (res) => {
        if (res.status === 'success' && typeof res.data === 'boolean') {
          this.isFav.set(res.data);
        }
        this.catalogService.libraryUpdated$.next();
      },
      error: () => this.isFav.set(!optimistic)
    });
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }
}