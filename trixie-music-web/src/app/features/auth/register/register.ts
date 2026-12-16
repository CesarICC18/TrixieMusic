import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html'
})
export class Register {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  username = signal('');
  email = signal('');
  password = signal('');
  confirmPassword = signal('');
  showPassword = signal(false);
  showConfirmPassword = signal(false);

  selectedFile = signal<File | null>(null);
  avatarPreview = signal<string | null>(null);

  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    this.selectedFile.set(file);

    const reader = new FileReader();
    reader.onload = () => this.avatarPreview.set(reader.result as string);
    reader.readAsDataURL(file);
  }

  removeAvatar(): void {
    this.selectedFile.set(null);
    this.avatarPreview.set(null);
  }

  onSubmit(): void {
    if (!this.username().trim() || !this.email().trim() || !this.password()) {
      this.errorMessage.set('Completa tu nombre de usuario, correo y contraseña.');
      return;
    }

    if (this.password() !== this.confirmPassword()) {
      this.errorMessage.set('Las contraseñas no coinciden.');
      return;
    }

    const formData = new FormData();
    formData.append('username', this.username().trim());
    formData.append('email', this.email().trim());
    formData.append('password', this.password());

    if (this.selectedFile()) {
      formData.append('profilePicture', this.selectedFile()!);
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.authService.register(formData).subscribe({
      next: (res) => {
        this.isSubmitting.set(false);
        if (res.status === 'success') {
          this.router.navigate(['/']);
        }
      },
      error: (err) => {
        this.isSubmitting.set(false);
        const data = err?.error?.data;
        if (data && typeof data === 'object') {
          const firstError = Object.values(data)[0];
          this.errorMessage.set(String(firstError));
        } else {
          this.errorMessage.set(err?.error?.message || 'No se pudo completar el registro');
        }
      }
    });
  }
}
