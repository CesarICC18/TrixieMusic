import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JSendResponse, PageResponse } from '../models/common.model';
import { PlayListCard } from '../models/playlist.model';

export interface SongCard {
  id: string;
  name: string;
  coverRoute: string | null;
  durationSeconds: number;
  playCount: number;
  artistId: string;
  artistName: string;
  albumId: string | null;
  albumName: string | null;
  isLiked: boolean;
  categories: string[];
}

export interface AlbumPublicDetail {
  id: string;
  name: string;
  coverRoute: string | null;
  artistId: string;
  artistName: string;
  favorite?: boolean;
  isFavorite?: boolean;
  categories: string[];
}

export interface ArtistCard {
  id: string;
  name: string;
  imageRoute: string | null;
  isFavorite: boolean;
}

export interface ArtistPublicHeader {
  id: string;
  name: string;
  imageRoute: string | null;
  favorite?: boolean;
  isFavorite?: boolean;
  topSongs: SongCard[];
  topAlbums: AlbumCard[];
}

export interface AlbumCard {
  id: string;
  name: string;
  coverRoute: string | null;
  artistId: string;
  artistName: string;
  isFavorite: boolean;
  categories: string[];
}

export interface SongSelect {
  id: string;
  name: string;
  artistName: string;
  coverRoute: string | null;
}

export interface ArtistSelect {
  id: string;
  name: string;
  pfpRoute: string | null;
}

export interface HomeRecommendations {
  personalized: boolean;
  featuredArtists: ArtistCard[];
  recommendedAlbums: AlbumCard[];
  recommendedSongs: SongCard[];
}

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;
  libraryUpdated$ = new Subject<void>();

  getImageUrl(route: string | null | undefined): string | null {
    if (!route) return null;
    if (route.startsWith('http')) return route;
    const clean = route.startsWith('/') ? route.slice(1) : route;
    if (clean.startsWith('images/')) {
      return `${this.api}/media/${clean}`;
    }
    return `${this.api}/media/images/${clean}`;
  }

  getHomeRecommendations(): Observable<JSendResponse<HomeRecommendations>> {
    return this.http.get<JSendResponse<HomeRecommendations>>(`${this.api}/recommendations/home`);
  }

  getMyFavoriteArtists(page = 0): Observable<JSendResponse<PageResponse<ArtistCard>>> {
    const params = new HttpParams().set('page', page);
    return this.http.get<JSendResponse<PageResponse<ArtistCard>>>(`${this.api}/artists/favorites`, { params });
  }

  getMyFavoriteAlbums(page = 0): Observable<JSendResponse<PageResponse<AlbumCard>>> {
    const params = new HttpParams().set('page', page);
    return this.http.get<JSendResponse<PageResponse<AlbumCard>>>(`${this.api}/albums/favorites`, { params });
  }

  getFavoritesPlayList(): Observable<JSendResponse<PlayListCard>> {
    return this.http.get<JSendResponse<PlayListCard>>(`${this.api}/playlists/favorites`);
  }

  getMyCustomPlayLists(page = 0): Observable<JSendResponse<PageResponse<PlayListCard>>> {
    const params = new HttpParams().set('page', page);
    return this.http.get<JSendResponse<PageResponse<PlayListCard>>>(`${this.api}/playlists`, { params });
  }

  getAlbumPublicDetail(albumId: string): Observable<JSendResponse<AlbumPublicDetail>> {
    return this.http.get<JSendResponse<AlbumPublicDetail>>(`${this.api}/albums/${albumId}`);
  }

  getSongsByAlbum(albumId: string): Observable<JSendResponse<SongCard[]>> {
    return this.http.get<JSendResponse<SongCard[]>>(`${this.api}/songs/album/${albumId}`);
  }

  autocompleteSongs(query: string): Observable<JSendResponse<SongSelect[]>> {
    const params = new HttpParams().set('query', query.trim());
    return this.http.get<JSendResponse<SongSelect[]>>(`${this.api}/songs/autocomplete`, { params });
  }

  autocompleteArtists(query: string): Observable<JSendResponse<ArtistSelect[]>> {
    const params = new HttpParams().set('query', query.trim());
    return this.http.get<JSendResponse<ArtistSelect[]>>(`${this.api}/artists/autocomplete`, { params });
  }

  searchSongs(query = '', page = 0): Observable<JSendResponse<PageResponse<SongCard>>> {
    let params = new HttpParams().set('page', page);
    if (query.trim()) params = params.set('query', query.trim());
    return this.http.get<JSendResponse<PageResponse<SongCard>>>(`${this.api}/songs/search`, { params });
  }

  searchArtists(query = '', page = 0): Observable<JSendResponse<PageResponse<ArtistCard>>> {
    let params = new HttpParams().set('page', page);
    if (query.trim()) params = params.set('query', query.trim());
    return this.http.get<JSendResponse<PageResponse<ArtistCard>>>(`${this.api}/artists/search`, { params });
  }

  searchAlbums(query = '', page = 0): Observable<JSendResponse<PageResponse<AlbumCard>>> {
    let params = new HttpParams().set('page', page);
    if (query.trim()) params = params.set('query', query.trim());
    return this.http.get<JSendResponse<PageResponse<AlbumCard>>>(`${this.api}/albums/search`, { params });
  }

  toggleFavoriteArtist(artistId: string): Observable<JSendResponse<boolean>> {
    return this.http.post<JSendResponse<boolean>>(`${this.api}/artists/${artistId}/favorite`, {});
  }

  toggleFavoriteAlbum(albumId: string): Observable<JSendResponse<boolean>> {
    return this.http.post<JSendResponse<boolean>>(`${this.api}/albums/${albumId}/favorite`, {});
  }

  toggleLikeSong(songId: string): Observable<JSendResponse<boolean>> {
    return this.http.post<JSendResponse<boolean>>(`${this.api}/songs/${songId}/like`, {});
  }

  getArtistPublicHeader(artistId: string): Observable<JSendResponse<ArtistPublicHeader>> {
    return this.http.get<JSendResponse<ArtistPublicHeader>>(`${this.api}/artists/${artistId}`);
  }

  getArtistPublicAlbums(artistId: string, page = 0): Observable<JSendResponse<PageResponse<AlbumCard>>> {
    const params = new HttpParams().set('page', page);
    return this.http.get<JSendResponse<PageResponse<AlbumCard>>>(`${this.api}/albums/artist/${artistId}`, { params });
  }

  getArtistPublicSingles(artistId: string, page = 0): Observable<JSendResponse<PageResponse<SongCard>>> {
    const params = new HttpParams().set('page', page);
    return this.http.get<JSendResponse<PageResponse<SongCard>>>(`${this.api}/songs/artist/${artistId}/singles`, { params });
  }
}