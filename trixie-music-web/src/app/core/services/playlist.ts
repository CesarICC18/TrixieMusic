import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JSendResponse, PageResponse } from '../models/common.model';
import { SongCard } from './catalog';
import { map } from 'rxjs';

export interface PlayListCard {
  id: string;
  name: string;
  isFavorites?: boolean;
  favorites?: boolean;
  songCount?: number;
}

export interface PlayListDetail {
  id: string;
  name: string;
  isFavorites?: boolean;
  favorites?: boolean;
  songs: SongCard[];
}

export interface PlayListSongItemDto {
  songId: string;
  name: string;
  coverRoute: string | null;
  durationSeconds: number;
  position: number;
  artistId: string;
  artistName: string;
  albumId: string | null;
  albumName: string | null;
  liked?: boolean;
  isLiked?: boolean;
}

export interface PlayListDetail {
  id: string;
  name: string;
  isFavorites?: boolean;
  favorites?: boolean;
  songs: SongCard[];
}

@Injectable({ providedIn: 'root' })
export class PlaylistService {
  private readonly http = inject(HttpClient);
  private readonly api = `${environment.apiUrl}/playlists`;

  getFavoritesPlayList(): Observable<JSendResponse<PlayListCard>> {
    return this.http.get<JSendResponse<PlayListCard>>(`${this.api}/favorites`);
  }

  getMyCustomPlayLists(page = 0, search = ''): Observable<JSendResponse<PageResponse<PlayListCard>>> {
    let params = new HttpParams().set('page', page);
    if (search.trim()) params = params.set('search', search.trim());
    return this.http.get<JSendResponse<PageResponse<PlayListCard>>>(this.api, { params });
  }

  createPlayList(name: string): Observable<JSendResponse<PlayListCard>> {
    return this.http.post<JSendResponse<PlayListCard>>(this.api, { name });
  }

  renamePlayList(id: string, name: string): Observable<JSendResponse<PlayListCard>> {
    return this.http.put<JSendResponse<PlayListCard>>(`${this.api}/${id}`, { name });
  }

  deletePlayList(id: string): Observable<JSendResponse<string>> {
    return this.http.delete<JSendResponse<string>>(`${this.api}/${id}`);
  }

  addSongToPlayList(playListId: string, songId: string): Observable<JSendResponse<string>> {
    return this.http.post<JSendResponse<string>>(`${this.api}/${playListId}/songs/${songId}`, {});
  }

  removeSongFromPlayList(playListId: string, songId: string): Observable<JSendResponse<string>> {
    return this.http.delete<JSendResponse<string>>(`${this.api}/${playListId}/songs/${songId}`);
  }

  getDownloadZipUrl(id: string): string {
    return `${this.api}/${id}/download-zip`;
  }

  downloadPlayListZip(id: string): Observable<Blob> {
    return this.http.get(`${this.api}/${id}/download-zip`, {
      responseType: 'blob'
    });
  }

  getPlayListDetail(id: string): Observable<JSendResponse<PlayListDetail>> {
    return this.http.get<JSendResponse<any>>(`${this.api}/${id}`).pipe(
      map(res => {
        if (res.status === 'success' && res.data) {
          const rawSongs: PlayListSongItemDto[] = res.data.songs ?? [];
          const mappedSongs: SongCard[] = rawSongs.map(s => ({
            id: s.songId,
            name: s.name,
            coverRoute: s.coverRoute,
            durationSeconds: s.durationSeconds,
            playCount: 0,
            artistId: s.artistId,
            artistName: s.artistName,
            albumId: s.albumId,
            albumName: s.albumName,
            isLiked: Boolean(s.liked ?? s.isLiked),
            categories: []
          }));
          return {
            ...res,
            data: {
              id: res.data.id,
              name: res.data.name,
              isFavorites: Boolean(res.data.isFavorites ?? res.data.favorites),
              songs: mappedSongs
            }
          };
        }
        return res;
      })
    );
  }
}