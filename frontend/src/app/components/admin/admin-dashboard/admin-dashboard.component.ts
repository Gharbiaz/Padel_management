import { Component, OnInit } from '@angular/core';
import { StatisticsService, Statistics } from '../../../services/statistics.service';

@Component({
    selector: 'app-admin-dashboard',
    templateUrl: './admin-dashboard.component.html',
    styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
    statistics: Statistics | null = null;
    loading = true;

    constructor(private statisticsService: StatisticsService) { }

    ngOnInit(): void {
        this.loadStatistics();
    }

    loadStatistics(): void {
        this.loading = true;
        this.statisticsService.getDashboardStatistics().subscribe({
            next: (data) => {
                this.statistics = data;
                this.loading = false;
            },
            error: (error) => {
                console.error('Error loading statistics:', error);
                this.loading = false;
            }
        });
    }
}
