import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AdminService } from '../../../core/services/admin';
import { CatalogService } from '../../../core/services/catalog';
import { ArtistAdmin } from '../../../core/models/admin.model';
import { ImageCroppedEvent } from 'ngx-image-cropper';
import { ImageCropperModal } from '../../../shared/components/image-cropper-modal/image-cropper-modal';

@Component({
  selector: 'app-catalog-artists',
  standalone: true,
  imports: [FormsModule, RouterLink, ImageCropperModal],
  templateUrl: './catalog-artists.html'
})
export class CatalogArtists implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly catalogService = inject(CatalogService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  artists = signal<ArtistAdmin[]>([]);
  isLoading = signal(true);

  searchQuery = signal('');
  activeFilter = signal<'all' | 'true' | 'false'>('all');
  page = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);

  editingArtist = signal<ArtistAdmin | null>(null);
  artistName = signal('');
  selectedFile = signal<File | null>(null);
  imagePreview = signal<string | null>(null);
  cropImageEvent = signal<Event | null>(null);

  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const q = params.get('search') ?? '';
      const activeParam = params.get('active');
      const p = Number(params.get('page') ?? '0');

      this.searchQuery.set(q);
      this.activeFilter.set(activeParam === 'true' || activeParam === 'false' ? activeParam : 'all');
      this.page.set(Number.isNaN(p) ? 0 : Math.max(0, p));

      this.fetchArtists();
    });
  }

  private fetchArtists(): void {
    this.isLoading.set(true);
    const activeVal = this.activeFilter() === 'all' ? null : this.activeFilter() === 'true';

    this.adminService.getAllArtistsAdmin(this.searchQuery(), activeVal, this.page()).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.artists.set(res.data.content);
          this.totalPages.set(res.data.totalPages);
          this.totalElements.set(res.data.totalElements);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  updateQueryParams(targetPage = 0, resetFilters = false): void {
    const search = resetFilters ? '' : this.searchQuery().trim();
    const active = resetFilters ? 'all' : this.activeFilter();

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        search: search || null,
        active: active !== 'all' ? active : null,
        page: targetPage > 0 ? targetPage : null
      }
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.cropImageEvent.set(event);
    }
  }

  onCropCompleted(result: { file: File; previewUrl: string }): void {
    this.selectedFile.set(result.file);
    this.imagePreview.set(result.previewUrl);
    this.cropImageEvent.set(null);
  }

  startEdit(artist: ArtistAdmin): void {
    this.editingArtist.set(artist);
    this.artistName.set(artist.name);
    this.selectedFile.set(null);
    this.imagePreview.set(this.getImageUrl(artist.imageRoute));
    this.errorMessage.set(null);
    this.successMessage.set(null);
  }

  cancelEdit(): void {
    this.editingArtist.set(null);
    this.artistName.set('');
    this.selectedFile.set(null);
    this.imagePreview.set(null);
    this.errorMessage.set(null);
  }

  onSave(): void {
    const cleanName = this.artistName().trim();
    if (!cleanName) {
      this.errorMessage.set('El nombre del artista es obligatorio.');
      return;
    }

    const formData = new FormData();
    formData.append('name', cleanName);
    if (this.selectedFile()) {
      formData.append('image', this.selectedFile()!);
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const editing = this.editingArtist();
    const request$ = editing
      ? this.adminService.updateArtist(editing.id, formData)
      : this.adminService.createArtist(formData);

    request$.subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.status === 'success') {
          this.successMessage.set(editing ? 'Artista actualizado.' : 'Artista creado correctamente.');
          this.cancelEdit();
          if (editing) {
            this.fetchArtists();
          } else {
            this.updateQueryParams(0, true);
            this.fetchArtists();
          }
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err?.error?.data?.error || err?.error?.message || 'Error al guardar el artista.');
      }
    });
  }

  onToggleStatus(artist: ArtistAdmin): void {
    this.adminService.toggleArtistStatus(artist.id).subscribe({
      next: () => this.fetchArtists(),
      error: (err) => this.errorMessage.set(err?.error?.data?.error || 'No se pudo cambiar el estado.')
    });
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }
}
