import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AdminService } from '../../../core/services/admin';
import { CatalogService } from '../../../core/services/catalog';
import { AuthService } from '../../../core/services/auth';
import { UserAdminItem, UserPersonalStats } from '../../../core/models/admin.model';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './users.html'
})
export class Users implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly catalogService = inject(CatalogService);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  currentUserId = () => this.authService.currentUser()?.id ?? '';

  users = signal<UserAdminItem[]>([]);
  isLoading = signal(true);

  searchQuery = signal('');
  activeFilter = signal<'all' | 'true' | 'false'>('all');
  roleFilter = signal<'all' | 'ROLE_ADMIN' | 'ROLE_USER'>('all');
  page = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);

  selectedUser = signal<UserAdminItem | null>(null);
  selectedUserStats = signal<UserPersonalStats | null>(null);
  loadingStats = signal(false);

  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const q = params.get('search') ?? '';
      const activeParam = params.get('active');
      const roleParam = params.get('role');
      const pageParam = Number(params.get('page') ?? '0');

      this.searchQuery.set(q);
      this.activeFilter.set(activeParam === 'true' || activeParam === 'false' ? activeParam : 'all');
      this.roleFilter.set(roleParam === 'ROLE_ADMIN' || roleParam === 'ROLE_USER' ? roleParam : 'all');
      this.page.set(Number.isNaN(pageParam) || pageParam < 0 ? 0 : pageParam);

      this.fetchUsers();
    });
  }

  private fetchUsers(): void {
    this.isLoading.set(true);
    const activeVal = this.activeFilter() === 'all' ? null : this.activeFilter() === 'true';
    const roleVal = this.roleFilter() === 'all' ? '' : this.roleFilter();

    this.adminService.getAllUsersAdmin(this.searchQuery(), activeVal, roleVal, this.page()).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.users.set(res.data.content);
          this.totalPages.set(res.data.totalPages);
          this.totalElements.set(res.data.totalElements);
        }
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false)
    });
  }

  updateQueryParams(targetPage = 0): void {
    const search = this.searchQuery().trim();
    const active = this.activeFilter();
    const role = this.roleFilter();

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        search: search || null,
        active: active !== 'all' ? active : null,
        role: role !== 'all' ? role : null,
        page: targetPage > 0 ? targetPage : null
      }
    });
  }

  onToggleStatus(user: UserAdminItem): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.adminService.toggleUserStatus(user.id).subscribe({
      next: (res) => {
        this.successMessage.set(res.data || 'Estado actualizado.');
        this.fetchUsers();
      },
      error: (err) => this.errorMessage.set(err?.error?.data?.error || err?.error?.message || 'No se pudo cambiar el estado.')
    });
  }

  onToggleAdminRole(user: UserAdminItem): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const currentlyAdmin = user.roles.includes('ROLE_ADMIN');
    const newRoles = currentlyAdmin ? ['ROLE_USER'] : ['ROLE_USER', 'ROLE_ADMIN'];

    this.adminService.updateUserRoles(user.id, newRoles).subscribe({
      next: (res) => {
        this.successMessage.set(res.data || 'Roles actualizados.');
        this.fetchUsers();
      },
      error: (err) => this.errorMessage.set(err?.error?.data?.error || err?.error?.message || 'No se pudieron actualizar los roles.')
    });
  }

  viewUserStats(user: UserAdminItem): void {
    this.selectedUser.set(user);
    this.selectedUserStats.set(null);
    this.loadingStats.set(true);

    this.adminService.getUserPersonalStatsAdmin(user.id).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.selectedUserStats.set(res.data);
        }
        this.loadingStats.set(false);
      },
      error: () => this.loadingStats.set(false)
    });
  }

  closeUserStats(): void {
    this.selectedUser.set(null);
    this.selectedUserStats.set(null);
  }

  getImageUrl(route: string | null): string | null {
    return this.catalogService.getImageUrl(route);
  }
}
