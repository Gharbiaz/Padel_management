import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Reservation } from '../models/reservation.model';

const API_URL = 'http://localhost:8080/api/reservations';

@Injectable({
    providedIn: 'root'
})
export class ReservationService {
    constructor(private http: HttpClient) { }

    getAllReservations(): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(API_URL);
    }

    getReservationById(id: number): Observable<Reservation> {
        return this.http.get<Reservation>(`${API_URL}/${id}`);
    }

    getReservationsByUtilisateur(utilisateurId: number): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${API_URL}/utilisateur/${utilisateurId}`);
    }

    getReservationsByStatut(statut: string): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${API_URL}/statut/${statut}`);
    }

    getReservationsByTerrain(terrainId: number): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${API_URL}/terrain/${terrainId}`);
    }

    createReservation(reservation: any): Observable<Reservation> {
        return this.http.post<Reservation>(API_URL, reservation);
    }

    updateReservationStatut(id: number, statut: string): Observable<Reservation> {
        const payload = { statut: statut };
        return this.http.put<Reservation>(`${API_URL}/${id}/statut`, payload);
    }

    deleteReservation(id: number): Observable<any> {
        return this.http.delete(`${API_URL}/${id}`);
    }
}
