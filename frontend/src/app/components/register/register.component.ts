import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { RegisterRequest } from '../../models/user.model';

@Component({
    selector: 'app-register',
    templateUrl: './register.component.html',
    styleUrls: ['./register.component.css'],
    standalone: false
})
export class RegisterComponent {
    userData: RegisterRequest = {
        nom: '',
        email: '',
        password: '',
        telephone: ''
    };
    confirmPassword: string = '';
    errorMessage: string = '';
    successMessage: string = '';
    loading: boolean = false;
    showPassword: boolean = false;
    showConfirmPassword: boolean = false;

    getPasswordStrength(): { label: string, color: string, width: string } {
        const p = this.userData.password;
        if (!p) return { label: 'N/A', color: 'bg-secondary', width: '0%' };
        if (p.length < 4) return { label: 'Très faible', color: 'bg-danger', width: '25%' };
        if (p.length < 8) return { label: 'Faible', color: 'bg-warning', width: '50%' };
        if (/[A-Z]/.test(p) && /[0-9]/.test(p) && /[^A-Za-z0-9]/.test(p)) {
            return { label: 'Très fort', color: 'bg-success', width: '100%' };
        }
        return { label: 'Moyen', color: 'bg-info', width: '75%' };
    }

    constructor(
        private authService: AuthService,
        private router: Router,
        private toastService: ToastService
    ) { }

    onSubmit(): void {
        if (this.userData.password !== this.confirmPassword) {
            this.toastService.show('Les mots de passe ne correspondent pas', 'warning');
            return;
        }

        this.loading = true;
        this.errorMessage = '';
        this.successMessage = '';

        this.authService.register(this.userData).subscribe({
            next: (response) => {
                this.loading = false;
                this.toastService.show('Inscription réussie ! Redirection...', 'success');
                setTimeout(() => {
                    this.router.navigate(['/login']);
                }, 2000);
            },
            error: (error) => {
                this.loading = false;
                const msg = error.status === 0 ? 'Le serveur backend ne répond pas.' : (error.error || 'Une erreur est survenue');
                this.toastService.show(msg, 'danger');
                console.error('Register error:', error);
            }
        });
    }
}
