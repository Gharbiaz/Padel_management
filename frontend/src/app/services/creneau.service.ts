import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Creneau } from '../models/reservation.model';

const API_URL = 'http://localhost:8080/api/creneaux';

@Injectable({
    providedIn: 'root'
})
export class CreneauService {
    constructor(private http: HttpClient) { }

    getAllCreneaux(): Observable<Creneau[]> {
        return this.http.get<Creneau[]>(API_URL);
    }

    getCreneauById(id: number): Observable<Creneau> {
        return this.http.get<Creneau>(`${API_URL}/${id}`);
    }

    getCreneauxByTerrain(terrainId: number): Observable<Creneau[]> {
        return this.http.get<Creneau[]>(`${API_URL}/terrain/${terrainId}`);
    }

    getCreneauxDisponibles(): Observable<Creneau[]> {
        return this.http.get<Creneau[]>(`${API_URL}/disponibles`);
    }

    getCreneauxDisponiblesByTerrain(terrainId: number): Observable<Creneau[]> {
        return this.http.get<Creneau[]>(`${API_URL}/terrain/${terrainId}/disponibles`);
    }

    createCreneau(creneau: any): Observable<Creneau> {
        return this.http.post<Creneau>(API_URL, creneau);
    }

    updateCreneau(id: number, creneau: any): Observable<Creneau> {
        return this.http.put<Creneau>(`${API_URL}/${id}`, creneau);
    }

    deleteCreneau(id: number): Observable<any> {
        return this.http.delete(`${API_URL}/${id}`);
    }
}
