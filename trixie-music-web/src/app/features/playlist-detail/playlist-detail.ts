import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CatalogService, SongCard } from '../../core/services/catalog';
import { PlayerService } from '../../core/services/player';
import { PlayListDetail, PlaylistService } from '../../core/services/playlist';
import { SongRow } from '../../shared/components/song-row/song-row';

@Component({
  selector: 'app-playlist-detail',
  standalone: true,
  imports: [FormsModule, SongRow],
  templateUrl: './playlist-detail.html'
})
export class PlaylistDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly playlistService = inject(PlaylistService);
  private readonly catalogService = inject(CatalogService);
  readonly playerService = inject(PlayerService);

  isLoading = signal(true);
  playlist = signal<PlayListDetail | null>(null);

  isEditingName = signal(false);
  editName = signal('');
  isSavingName = signal(false);

  searchQuery = signal('');
  searchResults = signal<SongCard[]>([]);
  isSearchingSongs = signal(false);

  isDownloadingZip = signal(false);

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) this.loadPlaylist(id);
    });
  }

  private loadPlaylist(id: string): void {
    this.isLoading.set(true);
    this.isEditingName.set(false);
    this.searchQuery.set('');
    this.searchResults.set([]);

    this.playlistService.getPlayListDetail(id).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.playlist.set(res.data);
          this.editName.set(res.data.name);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  startEditName(): void {
    const current = this.playlist();
    if (!current || current.isFavorites) return;
    this.editName.set(current.name);
    this.isEditingName.set(true);
  }

  saveName(): void {
    const current = this.playlist();
    const trimmed = this.editName().trim();
    if (!current || !trimmed || trimmed === current.name) {
      this.isEditingName.set(false);
      return;
    }

    this.isSavingName.set(true);
    this.playlistService.renamePlayList(current.id, trimmed).subscribe({
      next: (res) => {
        if (res.status === 'success') {
          this.playlist.update(p => p ? { ...p, name: trimmed } : null);
          this.catalogService.libraryUpdated$.next();
        }
        this.isSavingName.set(false);
        this.isEditingName.set(false);
      },
      error: () => this.isSavingName.set(false)
    });
  }

  deletePlaylist(): void {
    const current = this.playlist();
    if (!current || current.isFavorites) return;
    if (!confirm(`¿Eliminar la playlist "${current.name}"?`)) return;

    this.playlistService.deletePlayList(current.id).subscribe(res => {
      if (res.status === 'success') {
        this.catalogService.libraryUpdated$.next();
        this.router.navigate(['/']);
      }
    });
  }

  onSearchSongsToAdd(): void {
    const q = this.searchQuery().trim();
    if (!q) {
      this.searchResults.set([]);
      return;
    }
    this.isSearchingSongs.set(true);
    this.catalogService.searchSongs(q, 0).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          const existingIds = new Set((this.playlist()?.songs ?? []).map(s => s.id));
          this.searchResults.set(res.data.content.filter(s => !existingIds.has(s.id)));
        }
        this.isSearchingSongs.set(false);
      },
      error: () => this.isSearchingSongs.set(false)
    });
  }

  addSong(song: SongCard): void {
    const current = this.playlist();
    if (!current || current.isFavorites) return;

    this.playlistService.addSongToPlayList(current.id, song.id).subscribe(res => {
      if (res.status === 'success') {
        this.playlist.update(p => p ? { ...p, songs: [...p.songs, song] } : null);
        this.searchResults.update(list => list.filter(s => s.id !== song.id));
        this.catalogService.libraryUpdated$.next();
      }
    });
  }

  removeSong(song: SongCard): void {
    const current = this.playlist();
    if (!current || current.isFavorites) return;

    this.playlistService.removeSongFromPlayList(current.id, song.id).subscribe(res => {
      if (res.status === 'success') {
        this.playlist.update(p => p ? { ...p, songs: p.songs.filter(s => s.id !== song.id) } : null);
        this.catalogService.libraryUpdated$.next();
      }
    });
  }

  onSongLikeToggled(song: SongCard, isNowLiked: boolean): void {
    const current = this.playlist();
    if (current?.isFavorites && !isNowLiked) {
      this.playlist.update(p => p ? { ...p, songs: p.songs.filter(s => s.id !== song.id) } : null);
    }
  }

  getDownloadZipUrl(): string {
    const current = this.playlist();
    return current ? this.playlistService.getDownloadZipUrl(current.id) : '#';
  }

  downloadZip(): void {
    const current = this.playlist();
    if (!current || this.isDownloadingZip()) return;

    this.isDownloadingZip.set(true);
    this.playlistService.downloadPlayListZip(current.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `${current.name.replace(/[\\/:*?"<>|]/g, '_')}.zip`;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
        this.isDownloadingZip.set(false);
      },
      error: () => this.isDownloadingZip.set(false)
    });
  }
}
