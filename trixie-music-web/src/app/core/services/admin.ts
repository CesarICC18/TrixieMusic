import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { JSendResponse, PageResponse } from '../models/common.model';
import { AdminDashboardStats, ZeroPlaySong,
    CategoryAdmin, UserPersonalStats, UserAdminItem,
    AuditLogItem, SongAdminDetail, AlbumAdmin, SongAdminItem,
    ArtistAdmin, CategorySelect
 } from '../models/admin.model';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;

  getSystemDashboardStats(): Observable<JSendResponse<AdminDashboardStats>> {
    return this.http.get<JSendResponse<AdminDashboardStats>>(`${this.api}/analytics/admin/dashboard`);
  }

  getZeroPlaySongs(page = 0): Observable<JSendResponse<PageResponse<ZeroPlaySong>>> {
    const params = new HttpParams().set('page', page);
    return this.http.get<JSendResponse<PageResponse<ZeroPlaySong>>>(`${this.api}/analytics/admin/zero-play-songs`, { params });
  }

  getAllCategoriesAdmin(search = '', active: boolean | null = null, page = 0): Observable<JSendResponse<PageResponse<CategoryAdmin>>> {
    let params = new HttpParams().set('page', page);
    if (search.trim()) params = params.set('search', search.trim());
    if (active !== null) params = params.set('active', active);
    return this.http.get<JSendResponse<PageResponse<CategoryAdmin>>>(`${this.api}/categories/admin`, { params });
  }

  createCategory(name: string): Observable<JSendResponse<CategoryAdmin>> {
    return this.http.post<JSendResponse<CategoryAdmin>>(`${this.api}/categories/admin`, { name });
  }

  updateCategory(id: string, name: string): Observable<JSendResponse<CategoryAdmin>> {
    return this.http.put<JSendResponse<CategoryAdmin>>(`${this.api}/categories/admin/${id}`, { name });
  }

  toggleCategoryStatus(id: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/categories/admin/${id}/toggle-status`, {});
  }

  getAllUsersAdmin(search = '', active: boolean | null = null, roleName = '', page = 0): Observable<JSendResponse<PageResponse<UserAdminItem>>> {
    let params = new HttpParams().set('page', page);
    if (search.trim()) params = params.set('search', search.trim());
    if (active !== null) params = params.set('active', active);
    if (roleName.trim()) params = params.set('roleName', roleName.trim());
    return this.http.get<JSendResponse<PageResponse<UserAdminItem>>>(`${this.api}/users/admin`, { params });
  }

  toggleUserStatus(id: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/users/admin/${id}/toggle-status`, {});
  }

  updateUserRoles(id: string, roleNames: string[]): Observable<JSendResponse<string>> {
    return this.http.put<JSendResponse<string>>(`${this.api}/users/admin/${id}/roles`, roleNames);
  }

  getUserPersonalStatsAdmin(userId: string): Observable<JSendResponse<UserPersonalStats>> {
    return this.http.get<JSendResponse<UserPersonalStats>>(`${this.api}/analytics/admin/users/${userId}`);
  }

  getAuditLogs(filters: {
    search?: string;
    action?: string;
    entity?: string;
    status?: string;
    startDate?: string;
    endDate?: string;
    page?: number;
  }): Observable<JSendResponse<PageResponse<AuditLogItem>>> {
    let params = new HttpParams().set('page', filters.page ?? 0);
    if (filters.search?.trim()) params = params.set('search', filters.search.trim());
    if (filters.action) params = params.set('action', filters.action);
    if (filters.entity) params = params.set('entity', filters.entity);
    if (filters.status) params = params.set('status', filters.status);
    if (filters.startDate) params = params.set('startDate', `${filters.startDate}T00:00:00`);
    if (filters.endDate) params = params.set('endDate', `${filters.endDate}T23:59:59`);

    return this.http.get<JSendResponse<PageResponse<AuditLogItem>>>(`${this.api}/audit-logs`, { params });
  }

  getAlbumsByArtistAdmin(
    artistId: string,
    search = '',
    active: boolean | null = null,
    categoryIds: string[] = [],
    page = 0
  ): Observable<JSendResponse<PageResponse<AlbumAdmin>>> {
    let params = new HttpParams().set('page', page);
    if (search.trim()) params = params.set('search', search.trim());
    if (active !== null) params = params.set('active', active);
    categoryIds.forEach(id => params = params.append('categoryIds', id));
    return this.http.get<JSendResponse<PageResponse<AlbumAdmin>>>(`${this.api}/albums/admin/artist/${artistId}`, { params });
  }

  autocompleteAlbumsByArtist(artistId: string, query = ''): Observable<JSendResponse<AlbumAdmin[]>> {
    let params = new HttpParams();
    if (query.trim()) params = params.set('query', query.trim());
    return this.http.get<JSendResponse<AlbumAdmin[]>>(`${this.api}/albums/artist/${artistId}/autocomplete`, { params });
  }

  createAlbum(formData: FormData): Observable<JSendResponse<AlbumAdmin>> {
    return this.http.post<JSendResponse<AlbumAdmin>>(`${this.api}/albums/admin`, formData);
  }

  updateAlbum(id: string, formData: FormData): Observable<JSendResponse<AlbumAdmin>> {
    return this.http.put<JSendResponse<AlbumAdmin>>(`${this.api}/albums/admin/${id}`, formData);
  }

  toggleAlbumStatus(id: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/albums/admin/${id}/toggle-status`, {});
  }

  getSongsByAlbumAdmin(albumId: string): Observable<JSendResponse<SongAdminItem[]>> {
    return this.http.get<JSendResponse<SongAdminItem[]>>(`${this.api}/songs/admin/album/${albumId}`);
  }

  getSinglesByArtistAdmin(
    artistId: string,
    search = '',
    active: boolean | null = null,
    categoryIds: string[] = [],
    page = 0
  ): Observable<JSendResponse<PageResponse<SongAdminItem>>> {
    let params = new HttpParams().set('page', page);
    if (search.trim()) params = params.set('search', search.trim());
    if (active !== null) params = params.set('active', active);
    categoryIds.forEach(id => params = params.append('categoryIds', id));
    return this.http.get<JSendResponse<PageResponse<SongAdminItem>>>(`${this.api}/songs/admin/artist/${artistId}/singles`, { params });
  }

  getSongAdminDetail(id: string): Observable<JSendResponse<SongAdminDetail>> {
    return this.http.get<JSendResponse<SongAdminDetail>>(`${this.api}/songs/admin/${id}`);
  }

  createSong(formData: FormData): Observable<JSendResponse<SongAdminDetail>> {
    return this.http.post<JSendResponse<SongAdminDetail>>(`${this.api}/songs/admin`, formData);
  }

  updateSong(id: string, formData: FormData): Observable<JSendResponse<SongAdminDetail>> {
    return this.http.put<JSendResponse<SongAdminDetail>>(`${this.api}/songs/admin/${id}`, formData);
  }

  toggleSongStatus(id: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/songs/admin/${id}/toggle-status`, {});
  }

  deleteSong(id: string): Observable<JSendResponse<string>> {
    return this.http.delete<JSendResponse<string>>(`${this.api}/songs/admin/${id}`);
  }

  assignSongToAlbum(songId: string, albumId: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/songs/admin/${songId}/assign-album/${albumId}`, {});
  }

  removeSongFromAlbum(songId: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/songs/admin/${songId}/remove-album`, {});
  }

  getActiveCategoriesForSelect(search = ''): Observable<JSendResponse<CategorySelect[]>> {
    let params = new HttpParams();
    if (search.trim()) params = params.set('search', search.trim());
    return this.http.get<JSendResponse<CategorySelect[]>>(`${this.api}/categories/select`, { params });
  }

  getArtistAdminHeader(id: string): Observable<JSendResponse<ArtistAdmin>> {
    return this.http.get<JSendResponse<ArtistAdmin>>(`${this.api}/artists/admin/${id}`);
  }

  createArtist(formData: FormData): Observable<JSendResponse<ArtistAdmin>> {
    return this.http.post<JSendResponse<ArtistAdmin>>(`${this.api}/artists/admin`, formData);
  }

  updateArtist(id: string, formData: FormData): Observable<JSendResponse<ArtistAdmin>> {
    return this.http.put<JSendResponse<ArtistAdmin>>(`${this.api}/artists/admin/${id}`, formData);
  }

  toggleArtistStatus(id: string): Observable<JSendResponse<string>> {
    return this.http.patch<JSendResponse<string>>(`${this.api}/artists/admin/${id}/toggle-status`, {});
  }

  getAllArtistsAdmin(search = '', active: boolean | null = null, page = 0): Observable<JSendResponse<PageResponse<ArtistAdmin>>> {
    let params = new HttpParams().set('page', page);
    if (search.trim()) params = params.set('search', search.trim());
    if (active !== null) params = params.set('active', active);
    return this.http.get<JSendResponse<PageResponse<ArtistAdmin>>>(`${this.api}/artists/admin`, { params });
  }
}
