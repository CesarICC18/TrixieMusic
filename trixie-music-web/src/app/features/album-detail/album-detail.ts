import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { AlbumPublicDetail, CatalogService, SongCard } from '../../core/services/catalog';
import { PlayerService } from '../../core/services/player';
import { SongRow } from '../../shared/components/song-row/song-row';

@Component({
  selector: 'app-album-detail',
  standalone: true,
  imports: [RouterLink, SongRow],
  templateUrl: './album-detail.html'
})
export class AlbumDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly catalogService = inject(CatalogService);
  readonly playerService = inject(PlayerService);

  isLoading = signal(true);
  album = signal<AlbumPublicDetail | null>(null);
  songs = signal<SongCard[]>([]);
  isFav = signal(false);

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) this.loadAlbum(id);
    });
  }

  private loadAlbum(id: string): void {
    this.isLoading.set(true);

    forkJoin({
      songsRes: this.catalogService.getSongsByAlbum(id).pipe(catchError(() => of(null))),
      favsRes: this.catalogService.getMyFavoriteAlbums(0).pipe(catchError(() => of(null))),
      searchRes: this.catalogService.searchAlbums('', 0).pipe(catchError(() => of(null)))
    }).subscribe(({ songsRes, favsRes, searchRes }) => {
      const songList = songsRes?.status === 'success' && songsRes.data ? songsRes.data : [];
      this.songs.set(songList);

      const favList = favsRes?.status === 'success' && favsRes.data ? favsRes.data.content : [];
      const allList = searchRes?.status === 'success' && searchRes.data ? searchRes.data.content : [];

      const foundCard = favList.find(a => a.id === id) ?? allList.find(a => a.id === id);
      const isFavorite = favList.some(a => a.id === id) ||
        Boolean((foundCard as any)?.favorite ?? foundCard?.isFavorite);

      this.isFav.set(isFavorite);

      if (foundCard) {
        this.album.set({
          id: foundCard.id,
          name: foundCard.name,
          coverRoute: foundCard.coverRoute,
          artistId: foundCard.artistId,
          artistName: foundCard.artistName,
          isFavorite,
          categories: foundCard.categories ?? []
        });
      } else if (songList.length > 0) {
        const first = songList[0];
        this.album.set({
          id,
          name: first.albumName ?? 'Álbum',
          coverRoute: first.coverRoute,
          artistId: first.artistId,
          artistName: first.artistName,
          isFavorite,
          categories: []
        });
      } else {
        this.album.set(null);
      }

      this.isLoading.set(false);
    });
  }

  toggleFavorite(): void {
    const current = this.album();
    if (!current) return;

    const optimistic = !this.isFav();
    this.isFav.set(optimistic);

    this.catalogService.toggleFavoriteAlbum(current.id).subscribe({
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
