import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_URL = 'http://localhost:8080/api/auth';

@Injectable({
    providedIn: 'root'
})
export class PasswordResetService {

    constructor(private http: HttpClient) { }

    /**
     * Demande de réinitialisation de mot de passe
     */
    requestReset(email: string): Observable<any> {
        return this.http.post(`${API_URL}/forgot-password`, { email }, { responseType: 'text' });
    }

    /**
     * Valide un token de réinitialisation
     */
    validateToken(token: string): Observable<any> {
        return this.http.get(`${API_URL}/validate-token/${token}`, { responseType: 'text' });
    }

    /**
     * Réinitialise le mot de passe
     */
    resetPassword(token: string, newPassword: string): Observable<any> {
        return this.http.post(`${API_URL}/reset-password`, {
            token,
            newPassword
        }, { responseType: 'text' });
    }
}
