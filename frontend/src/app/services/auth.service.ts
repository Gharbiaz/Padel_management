import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { LoginRequest, RegisterRequest, JwtResponse } from '../models/user.model';

const API_URL = 'http://localhost:8080/api/auth';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private currentUserSubject: BehaviorSubject<JwtResponse | null>;
    public currentUser: Observable<JwtResponse | null>;

    constructor(private http: HttpClient) {
        const storedUser = localStorage.getItem('currentUser');
        this.currentUserSubject = new BehaviorSubject<JwtResponse | null>(
            storedUser ? JSON.parse(storedUser) : null
        );
        this.currentUser = this.currentUserSubject.asObservable();
    }

    public get currentUserValue(): JwtResponse | null {
        return this.currentUserSubject.value;
    }

    login(credentials: LoginRequest): Observable<JwtResponse> {
        return this.http.post<JwtResponse>(`${API_URL}/login`, credentials)
            .pipe(
                tap(response => {
                    localStorage.setItem('currentUser', JSON.stringify(response));
                    this.currentUserSubject.next(response);
                })
            );
    }

    register(userData: RegisterRequest): Observable<any> {
        return this.http.post(`${API_URL}/register`, userData);
    }

    logout(): void {
        localStorage.removeItem('currentUser');
        this.currentUserSubject.next(null);
    }

    isLoggedIn(): boolean {
        return !!this.currentUserValue;
    }

    isAdmin(): boolean {
        const user = this.currentUserValue;
        return user ? user.role === 'ROLE_ADMIN' : false;
    }

    getToken(): string | null {
        const user = this.currentUserValue;
        return user ? user.token : null;
    }
}
