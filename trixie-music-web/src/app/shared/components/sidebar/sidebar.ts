import { Component, computed, effect, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/services/auth';
import { CatalogService } from '../../../core/services/catalog';
import { AlbumCard, ArtistCard } from '../../../core/models/catalog.model';
import { PlayListCard } from '../../../core/models/playlist.model';
import { Input, Output } from '@angular/core';
import { EventEmitter } from '@angular/core';
import { PlaylistService } from '../../../core/services/playlist';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css'
})
export class Sidebar {
  private readonly authService = inject(AuthService);
  private readonly catalogService = inject(CatalogService);
  private readonly playlistService = inject(PlaylistService);
  private readonly router = inject(Router);

  @Input() mobileOpen = false;
  @Output() closeMobile = new EventEmitter<void>();

  isLoggedIn = this.authService.isLoggedIn;
  currentUser = this.authService.currentUser;

  avatarUrl = computed(() => this.catalogService.getImageUrl(this.currentUser()?.pfpRoute ?? null));

  favoriteArtists = signal<ArtistCard[]>([]);
  artistsPage = signal(0);
  artistsHasMore = signal(false);
  artistsExpanded = signal(false);
  visibleArtists = computed(() => this.artistsExpanded() ? this.favoriteArtists() : this.favoriteArtists().slice(0, 3));

  favoriteAlbums = signal<AlbumCard[]>([]);
  albumsPage = signal(0);
  albumsHasMore = signal(false);
  albumsExpanded = signal(false);
  visibleAlbums = computed(() => this.albumsExpanded() ? this.favoriteAlbums() : this.favoriteAlbums().slice(0, 3));

  favoritesPlaylist = signal<PlayListCard | null>(null);
  playlists = signal<PlayListCard[]>([]);
  playlistsPage = signal(0);
  playlistsHasMore = signal(false);
  playlistsExpanded = signal(false);
  visiblePlaylists = computed(() => this.playlistsExpanded() ? this.playlists() : this.playlists().slice(0, 3));

  constructor() {
    effect(() => {
      if (this.isLoggedIn()) {
        this.loadInitialLists();
      } else {
        this.favoriteArtists.set([]);
        this.favoriteAlbums.set([]);
        this.favoritesPlaylist.set(null);
        this.playlists.set([]);
      }
    });
  }

  ngOnInit(): void {
    this.catalogService.libraryUpdated$.subscribe(() => {
      if (this.isLoggedIn()) {
        this.loadInitialLists();
      }
    });
  }

  private loadInitialLists(): void {
    this.catalogService.getMyFavoriteArtists(0).subscribe(res => {
      if (res.status === 'success') {
        this.favoriteArtists.set(res.data.content);
        this.artistsPage.set(0);
        this.artistsHasMore.set(!res.data.last);
      }
    });

    this.catalogService.getMyFavoriteAlbums(0).subscribe(res => {
      if (res.status === 'success') {
        this.favoriteAlbums.set(res.data.content);
        this.albumsPage.set(0);
        this.albumsHasMore.set(!res.data.last);
      }
    });

    this.catalogService.getFavoritesPlayList().subscribe(res => {
      if (res.status === 'success') this.favoritesPlaylist.set(res.data);
    });

    this.catalogService.getMyCustomPlayLists(0).subscribe(res => {
      if (res.status === 'success') {
        this.playlists.set(res.data.content);
        this.playlistsPage.set(0);
        this.playlistsHasMore.set(!res.data.last);
      }
    });
  }

  toggleArtists(): void {
    if (!this.artistsExpanded() && this.artistsHasMore()) {
      const next = this.artistsPage() + 1;
      this.catalogService.getMyFavoriteArtists(next).subscribe(res => {
        if (res.status === 'success') {
          this.favoriteArtists.update(list => [...list, ...res.data.content]);
          this.artistsPage.set(next);
          this.artistsHasMore.set(!res.data.last);
        }
      });
    }
    this.artistsExpanded.update(v => !v);
  }

  toggleAlbums(): void {
    if (!this.albumsExpanded() && this.albumsHasMore()) {
      const next = this.albumsPage() + 1;
      this.catalogService.getMyFavoriteAlbums(next).subscribe(res => {
        if (res.status === 'success') {
          this.favoriteAlbums.update(list => [...list, ...res.data.content]);
          this.albumsPage.set(next);
          this.albumsHasMore.set(!res.data.last);
        }
      });
    }
    this.albumsExpanded.update(v => !v);
  }

  togglePlaylists(): void {
    if (!this.playlistsExpanded() && this.playlistsHasMore()) {
      const next = this.playlistsPage() + 1;
      this.catalogService.getMyCustomPlayLists(next).subscribe(res => {
        if (res.status === 'success') {
          this.playlists.update(list => [...list, ...res.data.content]);
          this.playlistsPage.set(next);
          this.playlistsHasMore.set(!res.data.last);
        }
      });
    }
    this.playlistsExpanded.update(v => !v);
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }

  logout(): void {
    this.authService.logout();
  }

  createNewPlaylist(): void {
    const name = prompt('Nombre de la nueva playlist:');
    if (!name || !name.trim()) return;
    this.playlistService.createPlayList(name.trim()).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.catalogService.libraryUpdated$.next();
        this.router.navigate(['/playlist', res.data.id]);
      }
    });
  }
}
