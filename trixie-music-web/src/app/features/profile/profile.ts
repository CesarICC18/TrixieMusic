import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth';
import { CatalogService } from '../../core/services/catalog';
import { ProfileService } from '../../core/services/profile';
import { ImageCropperModal } from '../../shared/components/image-cropper-modal/image-cropper-modal';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule, ImageCropperModal],
  templateUrl: './profile.html'
})
export class Profile implements OnInit {
  private readonly profileService = inject(ProfileService);
  private readonly authService = inject(AuthService);
  private readonly catalogService = inject(CatalogService);

  isLoading = signal(true);
  isSaving = signal(false);
  isDeletingPhoto = signal(false);

  username = signal('');
  email = signal('');
  currentPfpRoute = signal<string | null>(null);

  imageChangedEvent = signal<Event | null>(null);
  croppedPhotoFile = signal<File | null>(null);
  previewUrl = signal<string | null>(null);

  successMsg = signal('');
  errorMsg = signal('');

  ngOnInit(): void {
    this.loadProfile();
  }

  private loadProfile(): void {
    this.isLoading.set(true);
    this.profileService.getMyProfile().subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.username.set(res.data.username);
          this.email.set(res.data.email);
          this.currentPfpRoute.set(res.data.pfpRoute);

          this.authService.currentUser.update(user =>
            user
              ? { ...user, username: res.data.username, email: res.data.email, pfpRoute: res.data.pfpRoute }
              : null
          );
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.imageChangedEvent.set(event);
    }
  }

  onImageCropped(result: { file: File; previewUrl: string }): void {
    this.croppedPhotoFile.set(result.file);
    this.previewUrl.set(result.previewUrl);
    this.imageChangedEvent.set(null);
  }

  onCropCancelled(): void {
    this.imageChangedEvent.set(null);
  }

  clearPendingPhoto(): void {
    this.croppedPhotoFile.set(null);
    this.previewUrl.set(null);
  }

  deleteCurrentPhoto(): void {
    if (!this.currentPfpRoute() || this.isDeletingPhoto()) return;
    if (!confirm('¿Quitar tu foto de perfil actual?')) return;

    this.isDeletingPhoto.set(true);
    this.errorMsg.set('');
    this.successMsg.set('');

    this.profileService.deleteMyProfilePicture().subscribe({
      next: (res) => {
        if (res.status === 'success') {
          this.currentPfpRoute.set(null);
          this.clearPendingPhoto();
          this.authService.currentUser.update(user =>
            user ? { ...user, pfpRoute: null } : null
          );
          this.successMsg.set('Foto de perfil eliminada.');
        }
        this.isDeletingPhoto.set(false);
      },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'No se pudo eliminar la foto.');
        this.isDeletingPhoto.set(false);
      }
    });
  }

  saveProfile(): void {
    this.errorMsg.set('');
    this.successMsg.set('');

    const u = this.username().trim();
    const e = this.email().trim();

    if (u.length < 3 || u.length > 15) {
      this.errorMsg.set('El nombre de usuario debe tener entre 3 y 15 caracteres.');
      return;
    }
    if (!e) {
      this.errorMsg.set('El correo electrónico es obligatorio.');
      return;
    }

    this.isSaving.set(true);
    this.profileService.updateMyProfile(u, e, this.croppedPhotoFile()).subscribe({
      next: (res) => {
        if (res.status === 'success') {
          this.clearPendingPhoto();
          this.loadProfile();
          this.successMsg.set('Perfil actualizado correctamente.');
        }
        this.isSaving.set(false);
      },
      error: (err) => {
        const dataErrors = err?.error?.data;
        if (dataErrors && typeof dataErrors === 'object') {
          this.errorMsg.set(Object.values(dataErrors).join(' · '));
        } else {
          this.errorMsg.set(err?.error?.message || 'Error al actualizar el perfil.');
        }
        this.isSaving.set(false);
      }
    });
  }

  getAvatarDisplayUrl(): string | null {
    return this.previewUrl() ?? this.catalogService.getImageUrl(this.currentPfpRoute());
  }
}
