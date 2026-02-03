import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { PasswordResetService } from '../../services/password-reset.service';

@Component({
    selector: 'app-forgot-password',
    templateUrl: './forgot-password.component.html',
    styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent {
    email: string = '';
    loading: boolean = false;
    message: string = '';
    error: string = '';

    constructor(
        private passwordResetService: PasswordResetService,
        private router: Router
    ) { }

    onSubmit(): void {
        if (!this.email) {
            this.error = 'Veuillez entrer votre adresse email';
            return;
        }

        this.loading = true;
        this.error = '';
        this.message = '';

        this.passwordResetService.requestReset(this.email).subscribe({
            next: (response) => {
                this.loading = false;
                this.message = 'Si cet email existe, vous recevrez un lien de réinitialisation.';
                this.email = '';
            },
            error: (error) => {
                this.loading = false;
                this.message = 'Si cet email existe, vous recevrez un lien de réinitialisation.';
            }
        });
    }

    backToLogin(): void {
        this.router.navigate(['/login']);
    }
}
