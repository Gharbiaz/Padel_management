import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { TerrainService } from '../../services/terrain.service';
import { StatisticsService, Statistics } from '../../services/statistics.service';
import { ToastService } from '../../services/toast.service';
import { Terrain } from '../../models/reservation.model';

declare var Chart: any;

@Component({
    selector: 'app-home',
    templateUrl: './home.component.html',
    styleUrls: ['./home.component.css'],
    standalone: false
})
export class HomeComponent implements OnInit {
    terrains: Terrain[] = [];
    stats: Statistics | null = null;
    loadingStats: boolean = true;

    constructor(
        public authService: AuthService,
        private terrainService: TerrainService,
        private statsService: StatisticsService,
        private toastService: ToastService,
        private router: Router
    ) { }

    ngOnInit(): void {
        this.loadTerrains();
        if (this.authService.isLoggedIn()) {
            this.loadStats();
        }
    }

    loadStats(): void {
        this.loadingStats = true;
        this.statsService.getDashboardStatistics().subscribe({
            next: (data) => {
                this.stats = data;
                this.loadingStats = false;
                setTimeout(() => this.initCharts(), 500);
            },
            error: (error) => {
                console.error('Error fetching stats:', error);
                this.loadingStats = false;
            }
        });
    }

    initCharts(): void {
        const ctx = document.getElementById('reservationsChart') as HTMLCanvasElement;
        if (!ctx) return;

        new Chart(ctx, {
            type: 'line',
            data: {
                labels: ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'],
                datasets: [{
                    label: 'Réservations',
                    data: [12, 19, 3, 5, 2, 3, 9],
                    borderColor: '#5e72e4',
                    backgroundColor: 'rgba(94, 114, 228, 0.1)',
                    fill: true,
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    y: { beginAtZero: true, grid: { borderDash: [2], drawBorder: false } },
                    x: { grid: { display: false } }
                }
            }
        });
    }

    loadTerrains(): void {
        this.terrainService.getActiveTerrains().subscribe({
            next: (data) => {
                this.terrains = data;
            },
            error: (err) => {
                console.error('Error fetching terrains', err);
            }
        });
    }

    handleReservation(terrainId: number | undefined): void {
        if (!terrainId) return;

        if (this.authService.isLoggedIn()) {
            this.router.navigate(['/time-slots', terrainId]);
        } else {
            this.toastService.show("Veuillez vous connecter pour réserver un terrain.", "info");
            this.router.navigate(['/register']);
        }
    }
}
