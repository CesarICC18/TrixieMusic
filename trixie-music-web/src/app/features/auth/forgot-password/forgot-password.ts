import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './forgot-password.html'
})
export class ForgotPassword {
  private readonly authService = inject(AuthService);

  email = signal('');
  isSubmitting = signal(false);
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  onSubmit(): void {
    if (!this.email().trim()) {
      this.errorMessage.set('Ingresa tu correo electrónico registrado.');
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.authService.forgotPassword(this.email().trim()).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.status === 'success') {
          this.successMessage.set(res.data || 'Si el correo existe, recibirás un enlace de recuperación.');
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err?.error?.message || 'No se pudo procesar la solicitud.');
      }
    });
  }
}
