import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { AlbumCard, ArtistCard, CatalogService, SongCard } from '../../core/services/catalog';
import { AlbumCardComponent } from '../../shared/components/album-card/album-card';
import { ArtistCardComponent } from '../../shared/components/artist-card/artist-card';
import { SongRow } from '../../shared/components/song-row/song-row';

@Component({
  selector: 'app-search',
  standalone: true,
  imports: [SongRow, ArtistCardComponent, AlbumCardComponent],
  templateUrl: './search.html'
})
export class Search implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly catalogService = inject(CatalogService);

  query = signal('');
  scope = signal<'all' | 'songs' | 'artists' | 'albums'>('all');
  page = signal(0);
  isLoading = signal(true);
  expandedAlbumId = signal<string | null>(null);

  songs = signal<SongCard[]>([]);
  songsTotalPages = signal(0);

  artists = signal<ArtistCard[]>([]);
  artistsTotalPages = signal(0);

  albums = signal<AlbumCard[]>([]);
  albumsTotalPages = signal(0);

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const q = params.get('q') ?? '';
      const sc = params.get('scope');
      const p = Number(params.get('page') ?? '0');

      this.query.set(q);
      this.scope.set(sc === 'songs' || sc === 'artists' || sc === 'albums' ? sc : 'all');
      this.page.set(Number.isNaN(p) ? 0 : Math.max(0, p));

      this.executeSearch();
    });
  }

  private executeSearch(): void {
    this.isLoading.set(true);
    this.expandedAlbumId.set(null);
    this.isLoading.set(true);
    const q = this.query();
    const sc = this.scope();
    const p = sc === 'all' ? 0 : this.page();

    forkJoin({
      songs: (sc === 'all' || sc === 'songs')
        ? this.catalogService.searchSongs(q, p).pipe(catchError(() => of(null)))
        : of(null),
      artists: (sc === 'all' || sc === 'artists')
        ? this.catalogService.searchArtists(q, p).pipe(catchError(() => of(null)))
        : of(null),
      albums: (sc === 'all' || sc === 'albums')
        ? this.catalogService.searchAlbums(q, p).pipe(catchError(() => of(null)))
        : of(null)
    }).subscribe(({ songs, artists, albums }) => {
      this.songs.set(songs?.status === 'success' && songs.data ? songs.data.content : []);
      this.songsTotalPages.set(songs?.data?.totalPages ?? 0);

      this.artists.set(artists?.status === 'success' && artists.data ? artists.data.content : []);
      this.artistsTotalPages.set(artists?.data?.totalPages ?? 0);

      this.albums.set(albums?.status === 'success' && albums.data ? albums.data.content : []);
      this.albumsTotalPages.set(albums?.data?.totalPages ?? 0);

      this.isLoading.set(false);
    });
  }

  changeScope(newScope: 'all' | 'songs' | 'artists' | 'albums', targetPage = 0): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        q: this.query().trim() || null,
        scope: newScope !== 'all' ? newScope : null,
        page: targetPage !== 0 ? targetPage : null
      }
    });
  }
}
