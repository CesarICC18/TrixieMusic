import { Injectable, computed, inject, signal } from '@angular/core';
import { environment } from '../../../environments/environment';
import { CatalogService, SongCard } from './catalog';

@Injectable({ providedIn: 'root' })
export class PlayerService {
  private readonly catalogService = inject(CatalogService);
  private readonly api = environment.apiUrl;
  private readonly audio = new Audio();
  private readonly VOLUME_KEY = 'trixie_player_volume';

  queue = signal<SongCard[]>([]);
  currentIndex = signal<number>(-1);
  currentSong = computed<SongCard | null>(() => {
    const idx = this.currentIndex();
    const list = this.queue();
    return idx >= 0 && idx < list.length ? list[idx] : null;
  });

  isPlaying = signal(false);
  currentTime = signal(0);
  duration = signal(0);
  volume = signal(this.loadSavedVolume());
  isMuted = signal(false);
  isShuffle = signal(false);
  repeatMode = signal<'none' | 'all' | 'one'>('none');

  constructor() {
    this.audio.volume = this.volume();

    this.audio.addEventListener('timeupdate', () => {
      this.currentTime.set(Math.floor(this.audio.currentTime));
    });

    this.audio.addEventListener('loadedmetadata', () => {
      if (Number.isFinite(this.audio.duration)) {
        this.duration.set(Math.floor(this.audio.duration));
      }
    });

    this.audio.addEventListener('play', () => this.isPlaying.set(true));
    this.audio.addEventListener('pause', () => this.isPlaying.set(false));

    this.audio.addEventListener('ended', () => {
      if (this.repeatMode() === 'one') {
        this.audio.currentTime = 0;
        this.audio.play();
      } else {
        this.next(true);
      }
    });
  }

  playSong(song: SongCard, list?: SongCard[]): void {
    const newQueue = list && list.length ? list : [song];
    const idx = newQueue.findIndex(s => s.id === song.id);
    this.queue.set(newQueue);
    this.currentIndex.set(idx >= 0 ? idx : 0);
    this.loadAndPlay(song);
  }

  private loadAndPlay(song: SongCard): void {
    this.currentTime.set(0);
    this.duration.set(song.durationSeconds || 0);
    this.audio.src = `${this.api}/songs/${song.id}/stream`;
    this.audio.load();
    this.audio.play().catch(() => this.isPlaying.set(false));
  }

  togglePlay(): void {
    if (!this.currentSong()) return;
    if (this.audio.paused) {
      this.audio.play().catch(() => {});
    } else {
      this.audio.pause();
    }
  }

  seekTo(seconds: number): void {
    if (!this.currentSong()) return;
    this.audio.currentTime = seconds;
    this.currentTime.set(seconds);
  }

  private loadSavedVolume(): number {
    const saved = localStorage.getItem(this.VOLUME_KEY);
    if (saved !== null) {
      const parsed = Number(saved);
      if (!Number.isNaN(parsed)) return Math.max(0, Math.min(1, parsed));
    }
    return 0.85;
  }

  setVolume(val: number): void {
    const clamped = Math.max(0, Math.min(1, val));
    this.volume.set(clamped);
    this.audio.volume = clamped;
    localStorage.setItem(this.VOLUME_KEY, clamped.toString());
    if (clamped > 0 && this.isMuted()) {
      this.isMuted.set(false);
      this.audio.muted = false;
    }
  }

  toggleMute(): void {
    const nextMute = !this.isMuted();
    this.isMuted.set(nextMute);
    this.audio.muted = nextMute;
  }

  toggleShuffle(): void {
    this.isShuffle.update(v => !v);
  }

  cycleRepeat(): void {
    this.repeatMode.update(m => m === 'none' ? 'all' : m === 'all' ? 'one' : 'none');
  }

  next(autoEnded = false): void {
    const list = this.queue();
    if (!list.length) return;

    if (this.isShuffle() && list.length > 1) {
      let randIdx = Math.floor(Math.random() * list.length);
      if (randIdx === this.currentIndex()) randIdx = (randIdx + 1) % list.length;
      this.currentIndex.set(randIdx);
      this.loadAndPlay(list[randIdx]);
      return;
    }

    const nextIdx = this.currentIndex() + 1;
    if (nextIdx < list.length) {
      this.currentIndex.set(nextIdx);
      this.loadAndPlay(list[nextIdx]);
    } else if (this.repeatMode() === 'all' || !autoEnded) {
      this.currentIndex.set(0);
      this.loadAndPlay(list[0]);
    } else {
      this.isPlaying.set(false);
    }
  }

  previous(): void {
    const list = this.queue();
    if (!list.length) return;

    if (this.audio.currentTime > 3) {
      this.seekTo(0);
      return;
    }

    const prevIdx = this.currentIndex() - 1;
    if (prevIdx >= 0) {
      this.currentIndex.set(prevIdx);
      this.loadAndPlay(list[prevIdx]);
    } else if (this.repeatMode() === 'all') {
      const last = list.length - 1;
      this.currentIndex.set(last);
      this.loadAndPlay(list[last]);
    } else {
      this.seekTo(0);
    }
  }

  getCoverUrl(song: SongCard | null): string | null {
    return song ? this.catalogService.getImageUrl(song.coverRoute) : null;
  }

  formatTime(sec: number): string {
    const m = Math.floor((sec || 0) / 60);
    const s = Math.floor((sec || 0) % 60);
    return `${m}:${s.toString().padStart(2, '0')}`;
  }

  playShuffled(list: SongCard[]): void {
    if (!list.length) return;
    const shuffled = [...list];
    for (let i = shuffled.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
    }
    this.isShuffle.set(true);
    this.queue.set(shuffled);
    this.currentIndex.set(0);
    this.loadAndPlay(shuffled[0]);
  }
}