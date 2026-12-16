import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AdminService } from '../../../core/services/admin';
import { CategoryAdmin } from '../../../core/models/admin.model';

@Component({
  selector: 'app-categories',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './categories.html'
})
export class Categories implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  categories = signal<CategoryAdmin[]>([]);
  isLoading = signal(true);

  searchQuery = signal('');
  activeFilter = signal<'all' | 'true' | 'false'>('all');
  page = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);

  editingCategory = signal<CategoryAdmin | null>(null);
  categoryName = signal('');
  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const q = params.get('search') ?? '';
      const activeParam = params.get('active');
      const pageParam = Number(params.get('page') ?? '0');

      this.searchQuery.set(q);
      this.activeFilter.set(activeParam === 'true' || activeParam === 'false' ? activeParam : 'all');
      this.page.set(Number.isNaN(pageParam) || pageParam < 0 ? 0 : pageParam);

      this.fetchCategories();
    });
  }

  private fetchCategories(): void {
    this.isLoading.set(true);
    const activeVal = this.activeFilter() === 'all' ? null : this.activeFilter() === 'true';

    this.adminService.getAllCategoriesAdmin(this.searchQuery(), activeVal, this.page()).subscribe({
      next: (res) => {
        if (res.status === 'success' && res.data) {
          this.categories.set(res.data.content);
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

  onSearch(): void {
    this.updateQueryParams(0);
  }

  loadCategories(targetPage: number): void {
    this.updateQueryParams(targetPage);
  }

  startEdit(cat: CategoryAdmin): void {
    this.editingCategory.set(cat);
    this.categoryName.set(cat.name);
    this.errorMessage.set(null);
    this.successMessage.set(null);
  }

  cancelEdit(): void {
    this.editingCategory.set(null);
    this.categoryName.set('');
    this.errorMessage.set(null);
  }

  onSave(): void {
    const cleanName = this.categoryName().trim();
    if (!cleanName) {
      this.errorMessage.set('El nombre de la categoría es obligatorio.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const editing = this.editingCategory();
    const request$ = editing
      ? this.adminService.updateCategory(editing.id, cleanName)
      : this.adminService.createCategory(cleanName);

    request$.subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.status === 'success') {
          this.successMessage.set(editing ? 'Categoría actualizada.' : 'Categoría creada correctamente.');
          this.cancelEdit();
          if (editing) {
            this.fetchCategories();
          } else {
            this.updateQueryParams(0, true);
            this.fetchCategories();
          }
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err?.error?.data?.error || err?.error?.message || 'Error al guardar la categoría.');
      }
    });
  }

  onToggleStatus(cat: CategoryAdmin): void {
    this.adminService.toggleCategoryStatus(cat.id).subscribe({
      next: () => this.fetchCategories(),
      error: (err) => this.errorMessage.set(err?.error?.data?.error || 'No se pudo cambiar el estado.')
    });
  }
}
