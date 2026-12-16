import { Component, Input, OnChanges, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ArtistCard, CatalogService } from '../../../core/services/catalog';

@Component({
  selector: 'app-artist-card',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './artist-card.html'
})
export class ArtistCardComponent implements OnChanges {
  @Input({ required: true }) artist!: ArtistCard;
  private readonly catalogService = inject(CatalogService);

  isFav = signal(false);

  ngOnChanges(): void {
    const raw = this.artist as any;
    this.isFav.set(Boolean(raw?.favorite ?? raw?.isFavorite));
  }

  onToggleFavorite(event: Event): void {
    event.preventDefault();
    event.stopPropagation();

    const optimistic = !this.isFav();
    this.isFav.set(optimistic);
    this.artist.isFavorite = optimistic;

    this.catalogService.toggleFavoriteArtist(this.artist.id).subscribe({
      next: (res) => {
        if (res.status === 'success' && typeof res.data === 'boolean') {
          this.isFav.set(res.data);
          this.artist.isFavorite = res.data;
        }
        this.catalogService.libraryUpdated$.next();
      },
      error: () => {
        this.isFav.set(!optimistic);
        this.artist.isFavorite = !optimistic;
      }
    });
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }
}