import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AdminService } from '../../../core/services/admin';
import { AuditLogItem } from '../../../core/models/admin.model';

@Component({
  selector: 'app-audit',
  standalone: true,
  imports: [FormsModule, DatePipe],
  templateUrl: './audit.html'
})
export class Audit implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  logs = signal<AuditLogItem[]>([]);
  isLoading = signal(true);

  searchQuery = signal('');
  actionFilter = signal('');
  entityFilter = signal('');
  statusFilter = signal('');
  startDate = signal('');
  endDate = signal('');

  page = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      this.searchQuery.set(params.get('search') ?? '');
      this.actionFilter.set(params.get('action') ?? '');
      this.entityFilter.set(params.get('entity') ?? '');
      this.statusFilter.set(params.get('status') ?? '');
      this.startDate.set(params.get('startDate') ?? '');
      this.endDate.set(params.get('endDate') ?? '');

      const p = Number(params.get('page') ?? '0');
      this.page.set(Number.isNaN(p) ? 0 : Math.max(0, p));

      this.fetchLogs();
    });
  }

  private fetchLogs(): void {
    this.isLoading.set(true);
    this.adminService.getAuditLogs({
      search: this.searchQuery(),
      action: this.actionFilter(),
      entity: this.entityFilter(),
      status: this.statusFilter(),
      startDate: this.startDate(),
      endDate: this.endDate(),
      page: this.page()
    }).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.logs.set(res.data.content);
          this.totalPages.set(res.data.totalPages);
          this.totalElements.set(res.data.totalElements);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  applyFilters(targetPage = 0): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        search: this.searchQuery().trim() || null,
        action: this.actionFilter() || null,
        entity: this.entityFilter() || null,
        status: this.statusFilter() || null,
        startDate: this.startDate() || null,
        endDate: this.endDate() || null,
        page: targetPage > 0 ? targetPage : null
      }
    });
  }

  clearFilters(): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {}
    });
  }
}
