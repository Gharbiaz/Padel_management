import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PasswordResetService } from '../../services/password-reset.service';

@Component({
    selector: 'app-reset-password',
    templateUrl: './reset-password.component.html',
    styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent implements OnInit {
    token: string = '';
    newPassword: string = '';
    confirmPassword: string = '';
    loading: boolean = false;
    validatingToken: boolean = true;
    tokenValid: boolean = false;
    message: string = '';
    error: string = '';

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private passwordResetService: PasswordResetService
    ) { }

    ngOnInit(): void {
        this.token = this.route.snapshot.paramMap.get('token') || '';
        this.validateToken();
    }

    validateToken(): void {
        if (!this.token) {
            this.error = 'Token manquant';
            this.validatingToken = false;
            return;
        }

        this.passwordResetService.validateToken(this.token).subscribe({
            next: () => {
                this.tokenValid = true;
                this.validatingToken = false;
            },
            error: () => {
                this.error = 'Ce lien est invalide ou a expiré. Veuillez demander un nouveau lien.';
                this.tokenValid = false;
                this.validatingToken = false;
            }
        });
    }

    onSubmit(): void {
        this.error = '';

        if (!this.newPassword || !this.confirmPassword) {
            this.error = 'Veuillez remplir tous les champs';
            return;
        }

        if (this.newPassword.length < 6) {
            this.error = 'Le mot de passe doit contenir au moins 6 caractères';
            return;
        }

        if (this.newPassword !== this.confirmPassword) {
            this.error = 'Les mots de passe ne correspondent pas';
            return;
        }

        this.loading = true;

        this.passwordResetService.resetPassword(this.token, this.newPassword).subscribe({
            next: () => {
                this.loading = false;
                this.message = 'Mot de passe réinitialisé avec succès!';
                setTimeout(() => {
                    this.router.navigate(['/login']);
                }, 2000);
            },
            error: (error) => {
                this.loading = false;
                this.error = error.error || 'Erreur lors de la réinitialisation';
            }
        });
    }

    goToForgotPassword(): void {
        this.router.navigate(['/forgot-password']);
    }
}
