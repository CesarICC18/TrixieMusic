import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink, Router } from '@angular/router';
import { AdminService } from '../../../core/services/admin';
import { CatalogService } from '../../../core/services/catalog';
import { AlbumAdmin, ArtistAdmin, CategorySelect, SongAdminItem } from '../../../core/models/admin.model';
import { ImageCropperModal } from '../../../shared/components/image-cropper-modal/image-cropper-modal';

@Component({
  selector: 'app-catalog-artist-detail',
  standalone: true,
  imports: [FormsModule, RouterLink, ImageCropperModal],
  templateUrl: './catalog-artist-detail.html'
})
export class CatalogArtistDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly adminService = inject(AdminService);
  private readonly catalogService = inject(CatalogService);
  private readonly router = inject(Router);

  cropTarget = signal<'album' | 'song' | null>(null);
  cropImageEvent = signal<Event | null>(null);

  artistId = signal('');
  artist = signal<ArtistAdmin | null>(null);
  categories = signal<CategorySelect[]>([]);
  artistAlbumsSelect = signal<AlbumAdmin[]>([]);

  activeTab = signal<'albums' | 'songs'>('albums');
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  albums = signal<AlbumAdmin[]>([]);
  albumsSearch = signal('');
  albumsActive = signal<'all' | 'true' | 'false'>('all');
  albumsPage = signal(0);
  albumsTotalPages = signal(0);
  albumsFilterCatIds = signal<string[]>([]);
  singlesFilterCatIds = signal<string[]>([]);

  editingAlbum = signal<AlbumAdmin | null>(null);
  albumName = signal('');
  albumCategoryIds = signal<string[]>([]);
  albumCoverFile = signal<File | null>(null);
  albumCoverPreview = signal<string | null>(null);
  savingAlbum = signal(false);

  expandedAlbumId = signal<string | null>(null);
  albumSongs = signal<SongAdminItem[]>([]);

  singles = signal<SongAdminItem[]>([]);
  singlesSearch = signal('');
  singlesActive = signal<'all' | 'true' | 'false'>('all');
  singlesPage = signal(0);
  singlesTotalPages = signal(0);

  editingSongId = signal<string | null>(null);
  songName = signal('');
  songAlbumId = signal<string>('');
  songCategoryIds = signal<string[]>([]);
  songAudioFile = signal<File | null>(null);
  songCoverFile = signal<File | null>(null);
  songCoverPreview = signal<string | null>(null);
  savingSong = signal(false);

  albumSingleSearch = signal('');
  availableSinglesForAlbum = signal<SongAdminItem[]>([]);

  searchSinglesForAlbum(): void {
    this.adminService.getSinglesByArtistAdmin(
      this.artistId(),
      this.albumSingleSearch(),
      null,
      [],
      0
    ).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.availableSinglesForAlbum.set(res.data.content);
      }
    });
  }

  openUploadForAlbum(albumId: string): void {
    this.cancelEditSong();
    this.songAlbumId.set(albumId);
    this.syncQueryParams({ tab: 'songs' });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.artistId.set(id);

    this.adminService.getArtistAdminHeader(id).subscribe(res => {
      if (res.status === 'success') this.artist.set(res.data);
    });

    this.adminService.getActiveCategoriesForSelect().subscribe(res => {
      if (res.status === 'success') this.categories.set(res.data);
    });

    this.loadAlbumsSelect();

    this.route.queryParamMap.subscribe(params => {
      const tab = params.get('tab');
      this.activeTab.set(tab === 'songs' ? 'songs' : 'albums');

      this.albumsSearch.set(params.get('aSearch') ?? '');
      const aAct = params.get('aActive');
      this.albumsActive.set(aAct === 'true' || aAct === 'false' ? aAct : 'all');
      const aP = Number(params.get('aPage') ?? '0');
      this.albumsPage.set(Number.isNaN(aP) ? 0 : Math.max(0, aP));
      this.albumsFilterCatIds.set(params.getAll('aCat'));
      this.singlesFilterCatIds.set(params.getAll('sCat'));

      this.singlesSearch.set(params.get('sSearch') ?? '');
      const sAct = params.get('sActive');
      this.singlesActive.set(sAct === 'true' || sAct === 'false' ? sAct : 'all');
      const sP = Number(params.get('sPage') ?? '0');
      this.singlesPage.set(Number.isNaN(sP) ? 0 : Math.max(0, sP));

      this.loadAlbums(this.albumsPage());
      this.loadSingles(this.singlesPage());
    });
  }

  toggleFilterCategory(target: 'albums' | 'songs', catId: string): void {
    if (target === 'albums') {
      this.albumsFilterCatIds.update(ids =>
        ids.includes(catId) ? ids.filter(id => id !== catId) : [...ids, catId]
      );
      this.syncQueryParams({ aPage: 0 });
    } else {
      this.singlesFilterCatIds.update(ids =>
        ids.includes(catId) ? ids.filter(id => id !== catId) : [...ids, catId]
      );
      this.syncQueryParams({ sPage: 0 });
    }
  }

  syncQueryParams(overrides?: {
    tab?: 'albums' | 'songs';
    aPage?: number;
    sPage?: number;
  }): void {
    const tab = overrides?.tab ?? this.activeTab();
    const aPage = overrides?.aPage ?? this.albumsPage();
    const sPage = overrides?.sPage ?? this.singlesPage();

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        tab: tab === 'songs' ? 'songs' : null,
        aSearch: this.albumsSearch().trim() || null,
        aActive: this.albumsActive() !== 'all' ? this.albumsActive() : null,
        aCat: this.albumsFilterCatIds().length ? this.albumsFilterCatIds() : null,
        aPage: aPage !== 0 ? aPage : null,
        sSearch: this.singlesSearch().trim() || null,
        sActive: this.singlesActive() !== 'all' ? this.singlesActive() : null,
        sCat: this.singlesFilterCatIds().length ? this.singlesFilterCatIds() : null,
        sPage: sPage !== 0 ? sPage : null
      }
    });
  }

  private loadAlbumsSelect(): void {
    this.adminService.autocompleteAlbumsByArtist(this.artistId()).subscribe(res => {
      if (res.status === 'success') this.artistAlbumsSelect.set(res.data);
    });
  }

  loadAlbums(targetPage = 0): void {
    const activeVal = this.albumsActive() === 'all' ? null : this.albumsActive() === 'true';
    this.adminService.getAlbumsByArtistAdmin(
      this.artistId(),
      this.albumsSearch(),
      activeVal,
      this.albumsFilterCatIds(),
      targetPage
    ).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.albums.set(res.data.content);
        this.albumsPage.set(res.data.number);
        this.albumsTotalPages.set(res.data.totalPages);
      }
    });
  }

  toggleCategorySelection(listSignal: typeof this.albumCategoryIds, catId: string): void {
    listSignal.update(ids => ids.includes(catId) ? ids.filter(id => id !== catId) : [...ids, catId]);
  }

  startEditAlbum(album: AlbumAdmin): void {
    this.editingAlbum.set(album);
    this.albumName.set(album.name);
    this.albumCategoryIds.set(album.categories.map(c => c.id));
    this.albumCoverFile.set(null);
    this.albumCoverPreview.set(this.getImageUrl(album.coverRoute));
    this.clearMessages();
  }

  cancelEditAlbum(): void {
    this.editingAlbum.set(null);
    this.albumName.set('');
    this.albumCategoryIds.set([]);
    this.albumCoverFile.set(null);
    this.albumCoverPreview.set(null);
  }

    saveAlbum(): void {
    const cleanName = this.albumName().trim();
    const editing = this.editingAlbum();
    if (!cleanName || this.albumCategoryIds().length === 0) {
      this.errorMessage.set('Completa el nombre del álbum y elige al menos una categoría.');
      return;
    }
    if (!editing && !this.albumCoverFile()) {
      this.errorMessage.set('La carátula es obligatoria al crear un álbum.');
      return;
    }

    const fd = new FormData();
    fd.append('name', cleanName);
    fd.append('artistId', this.artistId());
    this.albumCategoryIds().forEach(id => fd.append('categoryIds', id));
    if (this.albumCoverFile()) fd.append('cover', this.albumCoverFile()!);

    this.savingAlbum.set(true);
    this.clearMessages();

    const req$ = editing ? this.adminService.updateAlbum(editing.id, fd) : this.adminService.createAlbum(fd);
    req$.subscribe({
      next: () => {
        this.savingAlbum.set(false);
        this.successMessage.set(editing ? 'Álbum actualizado.' : 'Álbum creado correctamente.');
        this.cancelEditAlbum();
        this.loadAlbums(editing ? this.albumsPage() : 0);
        this.loadAlbumsSelect();
      },
      error: (err) => {
        this.savingAlbum.set(false);
        this.errorMessage.set(err?.error?.data?.error || err?.error?.message || 'Error al guardar el álbum.');
      }
    });
  }

  toggleAlbumStatus(album: AlbumAdmin): void {
    this.adminService.toggleAlbumStatus(album.id).subscribe(() => {
      this.loadAlbums(this.albumsPage());
      this.loadAlbumsSelect();
    });
  }

  toggleExpandAlbum(albumId: string): void {
    if (this.expandedAlbumId() === albumId) {
      this.albumSingleSearch.set('');
      this.searchSinglesForAlbum();
      this.expandedAlbumId.set(null);
      return;
    }
    this.expandedAlbumId.set(albumId);
    this.loadSongsOfAlbum(albumId);
  }

  private loadSongsOfAlbum(albumId: string): void {
    this.adminService.getSongsByAlbumAdmin(albumId).subscribe(res => {
      if (res.status === 'success') this.albumSongs.set(res.data);
    });
  }

  loadSingles(targetPage = 0): void {
    const activeVal = this.singlesActive() === 'all' ? null : this.singlesActive() === 'true';
    this.adminService.getSinglesByArtistAdmin(
      this.artistId(),
      this.singlesSearch(),
      activeVal,
      this.singlesFilterCatIds(),
      targetPage
    ).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.singles.set(res.data.content);
        this.singlesPage.set(res.data.number);
        this.singlesTotalPages.set(res.data.totalPages);
      }
    });
  }

  onSongAudioSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0] ?? null;
    this.songAudioFile.set(file);
  }

  startEditSong(songId: string): void {
    this.clearMessages();
    this.adminService.getSongAdminDetail(songId).subscribe(res => {
      if (res.status === 'success' && res.data) {
        const d = res.data;
        this.syncQueryParams({ tab: 'songs' });
        this.editingSongId.set(d.id);
        this.songName.set(d.name);
        this.songAlbumId.set(d.albumId ?? '');
        this.songCategoryIds.set(d.categoryIds);
        this.songAudioFile.set(null);
        this.songCoverFile.set(null);
        this.songCoverPreview.set(this.getImageUrl(d.coverRoute));
      }
    });
  }

  cancelEditSong(): void {
    this.editingSongId.set(null);
    this.songName.set('');
    this.songAlbumId.set('');
    this.songCategoryIds.set([]);
    this.songAudioFile.set(null);
    this.songCoverFile.set(null);
    this.songCoverPreview.set(null);
  }

  saveSong(): void {
    const cleanName = this.songName().trim();
    const editingId = this.editingSongId();
    if (!cleanName || this.songCategoryIds().length === 0) {
      this.errorMessage.set('Completa el título de la canción y elige al menos una categoría.');
      return;
    }
    if (!editingId && !this.songAudioFile()) {
      this.errorMessage.set('Debes seleccionar un archivo MP3 al subir una canción nueva.');
      return;
    }

        const fd = new FormData();
    fd.append('name', cleanName);
    fd.append('artistId', this.artistId());
    if (this.songAlbumId()) fd.append('albumId', this.songAlbumId());
    this.songCategoryIds().forEach(id => fd.append('categoryIds', id));
    if (this.songAudioFile()) fd.append('audioFile', this.songAudioFile()!);
    if (this.songCoverFile()) fd.append('cover', this.songCoverFile()!);

    this.savingSong.set(true);
    this.clearMessages();

    const req$ = editingId ? this.adminService.updateSong(editingId, fd) : this.adminService.createSong(fd);
    req$.subscribe({
      next: () => {
        this.savingSong.set(false);
        this.successMessage.set(editingId ? 'Canción actualizada.' : 'Canción subida correctamente.');
        this.cancelEditSong();
        this.loadSingles(0);
        if (this.expandedAlbumId()) this.loadSongsOfAlbum(this.expandedAlbumId()!);
      },
      error: (err) => {
        this.savingSong.set(false);
        this.errorMessage.set(err?.error?.data?.error || err?.error?.message || 'Error al guardar la canción.');
      }
    });
  }

  toggleSongStatus(songId: string): void {
    this.adminService.toggleSongStatus(songId).subscribe(() => {
      this.loadSingles(this.singlesPage());
      if (this.expandedAlbumId()) this.loadSongsOfAlbum(this.expandedAlbumId()!);
    });
  }

  onAlbumCoverSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.cropTarget.set('album');
      this.cropImageEvent.set(event);
    }
  }

  onSongCoverSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.cropTarget.set('song');
      this.cropImageEvent.set(event);
    }
  }

  onCropCompleted(result: { file: File; previewUrl: string }): void {
    if (this.cropTarget() === 'album') {
      this.albumCoverFile.set(result.file);
      this.albumCoverPreview.set(result.previewUrl);
    } else if (this.cropTarget() === 'song') {
      this.songCoverFile.set(result.file);
      this.songCoverPreview.set(result.previewUrl);
    }
    this.closeCropper();
  }

  closeCropper(): void {
    this.cropImageEvent.set(null);
    this.cropTarget.set(null);
  }

  assignSingleToAlbum(songId: string, albumId: string): void {
    if (!albumId) return;
    this.adminService.assignSongToAlbum(songId, albumId).subscribe(() => {
      this.successMessage.set('Canción movida al álbum.');
      this.loadSingles(this.singlesPage());
      this.searchSinglesForAlbum();
      if (this.expandedAlbumId() === albumId) this.loadSongsOfAlbum(albumId);
    });
  }

  removeSongFromAlbum(songId: string): void {
    this.adminService.removeSongFromAlbum(songId).subscribe(() => {
      this.successMessage.set('Canción desvinculada del álbum (ahora es Single).');
      if (this.expandedAlbumId()) this.loadSongsOfAlbum(this.expandedAlbumId()!);
      this.loadSingles(0);
    });
  }

  deleteSongPermanently(song: SongAdminItem): void {
    if (!confirm(`¿Eliminar definitivamente "${song.name}"? Esta acción borrará el MP3 y no se puede deshacer.`)) return;
    this.adminService.deleteSong(song.id).subscribe(() => {
      this.successMessage.set('Canción eliminada del sistema.');
      this.loadSingles(this.singlesPage());
      if (this.expandedAlbumId()) this.loadSongsOfAlbum(this.expandedAlbumId()!);
    });
  }

  formatDuration(sec: number): string {
    const m = Math.floor((sec || 0) / 60);
    const s = (sec || 0) % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }

  private clearMessages(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
  }
}
