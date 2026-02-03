import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Terrain } from '../models/reservation.model';

const API_URL = 'http://localhost:8080/api/terrains';

@Injectable({
    providedIn: 'root'
})
export class TerrainService {
    constructor(private http: HttpClient) { }

    getAllTerrains(): Observable<Terrain[]> {
        return this.http.get<Terrain[]>(API_URL);
    }

    getActiveTerrains(): Observable<Terrain[]> {
        return this.http.get<Terrain[]>(`${API_URL}/active`);
    }

    getTerrainById(id: number): Observable<Terrain> {
        return this.http.get<Terrain>(`${API_URL}/${id}`);
    }

    createTerrain(terrain: Terrain): Observable<Terrain> {
        return this.http.post<Terrain>(API_URL, terrain);
    }

    updateTerrain(id: number, terrain: Terrain): Observable<Terrain> {
        return this.http.put<Terrain>(`${API_URL}/${id}`, terrain);
    }

    deleteTerrain(id: number): Observable<any> {
        return this.http.delete(`${API_URL}/${id}`);
    }
}
