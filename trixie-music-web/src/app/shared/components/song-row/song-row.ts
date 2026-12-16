import { HttpClient } from '@angular/common/http';
import { Component, EventEmitter, Input, OnChanges, Output, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../../../environments/environment';
import { CatalogService, SongCard } from '../../../core/services/catalog';
import { PlayerService } from '../../../core/services/player';

@Component({
  selector: 'app-song-row',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './song-row.html'
})
export class SongRow implements OnChanges {
  @Input({ required: true }) song!: SongCard;
  @Input() queue: SongCard[] = [];
  @Input() showCover = true;
  @Input() trackNumber?: number;

  @Output() likedToggled = new EventEmitter<boolean>();

  private readonly http = inject(HttpClient);
  private readonly catalogService = inject(CatalogService);
  readonly playerService = inject(PlayerService);

  isSongLiked = signal(false);
  isDownloading = signal(false);

  ngOnChanges(): void {
    const raw = this.song as any;
    this.isSongLiked.set(Boolean(raw?.liked ?? raw?.isLiked));
  }

  onPlay(): void {
    this.playerService.playSong(this.song, this.queue.length ? this.queue : [this.song]);
  }

  onToggleLike(event: Event): void {
    event.stopPropagation();

    const optimistic = !this.isSongLiked();
    this.isSongLiked.set(optimistic);
    this.song.isLiked = optimistic;

    this.catalogService.toggleLikeSong(this.song.id).subscribe({
      next: (res) => {
        if (res.status === 'success' && typeof res.data === 'boolean') {
          this.isSongLiked.set(res.data);
          this.song.isLiked = res.data;
          this.likedToggled.emit(res.data);
        }
        this.catalogService.libraryUpdated$.next();
      },
      error: () => {
        this.isSongLiked.set(!optimistic);
        this.song.isLiked = !optimistic;
      }
    });
  }

  onDownload(event: Event): void {
    event.stopPropagation();
    if (this.isDownloading()) return;

    this.isDownloading.set(true);
    this.http.get(`${environment.apiUrl}/songs/${this.song.id}/download`, {
      responseType: 'blob'
    }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        const safeName = `${this.song.artistName} - ${this.song.name}`.replace(/[\\/:*?"<>|]/g, '_');
        a.download = `${safeName}.mp3`;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
        this.isDownloading.set(false);
      },
      error: () => this.isDownloading.set(false)
    });
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }

  formatDuration(sec: number): string {
    const m = Math.floor((sec || 0) / 60);
    const s = (sec || 0) % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  }
}
