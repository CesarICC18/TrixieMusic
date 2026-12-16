import { Component, EventEmitter, OnDestroy, OnInit, Output, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subject, Subscription, catchError, debounceTime, distinctUntilChanged, forkJoin, of } from 'rxjs';
import { AuthService } from '../../../core/services/auth';
import { ArtistSelect, CatalogService, SongSelect } from '../../../core/services/catalog';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css'
})
export class Navbar implements OnInit, OnDestroy {
  @Output() toggleSidebar = new EventEmitter<void>();

  readonly authService = inject(AuthService);
  private readonly catalogService = inject(CatalogService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  searchQuery = signal('');
  showDropdown = signal(false);
  isSearching = signal(false);
  suggestedSongs = signal<SongSelect[]>([]);
  suggestedArtists = signal<ArtistSelect[]>([]);

  private searchInput$ = new Subject<string>();
  private sub = new Subscription();

  ngOnInit(): void {
    this.sub.add(
      this.route.queryParamMap.subscribe(params => {
        const q = params.get('q') ?? '';
        this.searchQuery.set(q);
      })
    );

    this.sub.add(
      this.searchInput$.pipe(
        debounceTime(250),
        distinctUntilChanged()
      ).subscribe(term => {
        const clean = term.trim();
        if (!clean) {
          this.suggestedSongs.set([]);
          this.suggestedArtists.set([]);
          this.isSearching.set(false);
          return;
        }

        this.isSearching.set(true);
        forkJoin({
          songs: this.catalogService.autocompleteSongs(clean).pipe(catchError(() => of(null))),
          artists: this.catalogService.autocompleteArtists(clean).pipe(catchError(() => of(null)))
        }).subscribe(({ songs, artists }) => {
          this.suggestedSongs.set(songs?.status === 'success' ? songs.data.slice(0, 4) : []);
          this.suggestedArtists.set(artists?.status === 'success' ? artists.data.slice(0, 3) : []);
          this.isSearching.set(false);
        });
      })
    );
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();
  }

  onInput(value: string): void {
    this.searchQuery.set(value);
    this.showDropdown.set(true);
    this.searchInput$.next(value);
  }

  submitSearch(scope: 'all' | 'songs' | 'artists' | 'albums' = 'all', overrideQuery?: string): void {
    const q = (overrideQuery ?? this.searchQuery()).trim();
    this.showDropdown.set(false);
    this.router.navigate(['/search'], {
      queryParams: {
        q: q || null,
        scope: scope !== 'all' ? scope : null
      }
    });
  }

  clearSearch(): void {
    this.searchQuery.set('');
    this.suggestedSongs.set([]);
    this.suggestedArtists.set([]);
    this.showDropdown.set(false);
    this.submitSearch('all', '');
  }

  closeDropdownDelayed(): void {
    setTimeout(() => this.showDropdown.set(false), 180);
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }

  onLogout(): void {
    this.authService.logout();
  }
}