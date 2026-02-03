import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { LoginRequest } from '../../models/user.model';

@Component({
    selector: 'app-login',
    templateUrl: './login.component.html',
    styleUrls: ['./login.component.css'],
    standalone: false
})
export class LoginComponent {
    credentials: LoginRequest = {
        email: '',
        password: ''
    };
    errorMessage: string = '';
    loading: boolean = false;
    showPassword: boolean = false;

    constructor(
        private authService: AuthService,
        private router: Router,
        private toastService: ToastService
    ) { }

    onSubmit(): void {
        this.loading = true;
        this.errorMessage = '';

        this.authService.login(this.credentials).subscribe({
            next: (response: any) => {
                this.loading = false;
                this.toastService.show(`Bienvenue, ${response.nom || 'Utilisateur'}!`, 'success');
                if (response.role === 'ROLE_ADMIN') {
                    this.router.navigate(['/admin/dashboard']);
                } else {
                    this.router.navigate(['/']);
                }
            },
            error: (error) => {
                this.loading = false;
                const msg = error.status === 0 ? 'Le serveur backend ne répond pas.' : 'Email ou mot de passe incorrect';
                this.toastService.show(msg, 'danger');
                console.error('Login error:', error);
            }
        });
    }
}
