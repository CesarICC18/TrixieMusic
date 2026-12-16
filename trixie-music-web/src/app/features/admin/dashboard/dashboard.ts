import { Component, ElementRef, OnDestroy, OnInit, ViewChild, computed, inject, signal } from '@angular/core';
import { Chart, registerables } from 'chart.js';
import { AdminService } from '../../../core/services/admin';
import { AdminDashboardStats, ZeroPlaySong } from '../../../core/models/admin.model';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [],
  templateUrl: './dashboard.html'
})
export class Dashboard implements OnInit, OnDestroy {
  private readonly adminService = inject(AdminService);

  @ViewChild('topSongsCanvas') topSongsCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('categoriesCanvas') categoriesCanvas?: ElementRef<HTMLCanvasElement>;

  private topSongsChart?: Chart;
  private categoriesChart?: Chart;

  isLoading = signal(true);
  stats = signal<AdminDashboardStats | null>(null);

  zeroPlaySongs = signal<ZeroPlaySong[]>([]);
  zeroPage = signal(0);
  zeroTotalPages = signal(0);
  zeroTotalElements = signal(0);

  diskUsedPercent = computed(() => {
    const s = this.stats();
    if (!s || s.diskTotalGb <= 0) return 0;
    return Math.min(100, Math.round((s.diskUsedGb / s.diskTotalGb) * 100));
  });

  ngOnInit(): void {
    this.loadDashboard();
    this.loadZeroPlaySongs(0);
  }

  ngOnDestroy(): void {
    this.topSongsChart?.destroy();
    this.categoriesChart?.destroy();
  }

  loadDashboard(): void {
    this.isLoading.set(true);
    this.adminService.getSystemDashboardStats().subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.stats.set(res.data);
          setTimeout(() => this.renderCharts(res.data), 0);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  loadZeroPlaySongs(page: number): void {
    this.adminService.getZeroPlaySongs(page).subscribe(res => {
      if (res.status === 'success' && res.data) {
        this.zeroPlaySongs.set(res.data.content);
        this.zeroPage.set(res.data.number);
        this.zeroTotalPages.set(res.data.totalPages);
        this.zeroTotalElements.set(res.data.totalElements);
      }
    });
  }

    hasTopSongs = computed(() =>
    (this.stats()?.top10Songs ?? []).some(s => s.playCount > 0)
  );

  hasCategorySongs = computed(() =>
    (this.stats()?.categoryDistribution ?? []).some(c => c.songCount > 0)
  );

  private renderCharts(data: AdminDashboardStats): void {
    this.topSongsChart?.destroy();
    this.categoriesChart?.destroy();

    const activeTopSongs = (data.top10Songs ?? []).filter(s => s.playCount > 0);
    if (this.topSongsCanvas && activeTopSongs.length > 0) {
      this.topSongsChart = new Chart(this.topSongsCanvas.nativeElement, {
        type: 'bar',
        data: {
          labels: activeTopSongs.map(s => s.name),
          datasets: [{
            label: 'Reproducciones',
            data: activeTopSongs.map(s => s.playCount),
            backgroundColor: '#6cb4ee',
            borderRadius: 6
          }]
        },
        options: {
          indexAxis: 'y',
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: {
            x: { ticks: { color: '#9aa7bd', precision: 0 }, grid: { color: 'rgba(169,185,214,0.1)' } },
            y: { ticks: { color: '#e4ecf7' }, grid: { display: false } }
          }
        }
      });
    }

    const activeCategories = (data.categoryDistribution ?? []).filter(c => c.songCount > 0);
    if (this.categoriesCanvas && activeCategories.length > 0) {
      this.categoriesChart = new Chart(this.categoriesCanvas.nativeElement, {
        type: 'doughnut',
        data: {
          labels: activeCategories.map(c => c.categoryName),
          datasets: [{
            data: activeCategories.map(c => c.songCount),
            backgroundColor: ['#6cb4ee', '#9f86d6', '#78cbbd', '#e8db8b', '#e58c96', '#7b9acc'],
            borderWidth: 0
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { position: 'bottom', labels: { color: '#e4ecf7', padding: 14 } }
          }
        }
      });
    }
  }
}
