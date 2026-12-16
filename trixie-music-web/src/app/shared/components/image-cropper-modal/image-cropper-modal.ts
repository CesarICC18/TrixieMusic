import { Component, EventEmitter, Input, Output, signal } from '@angular/core';
import { ImageCroppedEvent, ImageCropperComponent } from 'ngx-image-cropper';

@Component({
  selector: 'app-image-cropper-modal',
  standalone: true,
  imports: [ImageCropperComponent],
  templateUrl: './image-cropper-modal.html'
})
export class ImageCropperModal {
  @Input({ required: true }) imageEvent!: Event;
  @Input() roundCropper = false;
  @Input() title = 'Ajustar imagen';

  @Output() cropped = new EventEmitter<{ file: File; previewUrl: string }>();
  @Output() cancelled = new EventEmitter<void>();

  private croppedBlob = signal<Blob | null>(null);
  private previewUrl = signal<string | null>(null);

  onImageCropped(event: ImageCroppedEvent): void {
    if (event.blob && event.objectUrl) {
      this.croppedBlob.set(event.blob);
      this.previewUrl.set(event.objectUrl);
    }
  }

  confirmCrop(): void {
    const blob = this.croppedBlob();
    const preview = this.previewUrl();
    if (!blob || !preview) return;

    const file = new File([blob], 'cropped-image.webp', { type: blob.type || 'image/webp' });
    this.cropped.emit({ file, previewUrl: preview });
  }
}
