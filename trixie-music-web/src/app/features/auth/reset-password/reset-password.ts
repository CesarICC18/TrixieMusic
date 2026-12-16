import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './reset-password.html'
})
export class ResetPassword implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  token = signal('');
  newPassword = signal('');
  confirmPassword = signal('');
  showPassword = signal(false);

  isSubmitting = signal(false);
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    const urlToken = this.route.snapshot.queryParamMap.get('token') ?? '';
    this.token.set(urlToken);
    if (!urlToken) {
      this.errorMessage.set('Enlace inválido: falta el token de recuperación.');
    }
  }

  onSubmit(): void {
    if (!this.token()) {
      this.errorMessage.set('Token de recuperación ausente.');
      return;
    }
    if (!this.newPassword() || this.newPassword() !== this.confirmPassword()) {
      this.errorMessage.set('Las contraseñas no coinciden.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.authService.resetPassword(this.token(), this.newPassword()).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.status === 'success') {
          this.successMessage.set('Contraseña actualizada correctamente. Redirigiendo al login...');
          setTimeout(() => this.router.navigate(['/login']), 2000);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        const data = err?.error?.data;
        if (data && typeof data === 'object') {
          this.errorMessage.set(String(Object.values(data)[0]));
        } else {
          this.errorMessage.set(err?.error?.message || 'El enlace es inválido o ha expirado.');
        }
      }
    });
  }
}
