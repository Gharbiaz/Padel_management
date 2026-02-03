import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_URL = 'http://localhost:8080/api/statistics';

export interface Statistics {
    totalReservations: number;
    pendingReservations: number;
    approvedReservations: number;
    rejectedReservations: number;
    cancelledReservations: number;
    totalUsers: number;
    totalCourts: number;
    totalTimeSlots: number;
    totalRevenue: number;
    activeUsers: number;
}

@Injectable({
    providedIn: 'root'
})
export class StatisticsService {
    constructor(private http: HttpClient) { }

    getDashboardStatistics(): Observable<Statistics> {
        return this.http.get<Statistics>(`${API_URL}/dashboard`);
    }
}
