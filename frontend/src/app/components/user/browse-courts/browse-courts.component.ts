import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { TerrainService } from '../../../services/terrain.service';

@Component({
    selector: 'app-browse-courts',
    templateUrl: './browse-courts.component.html',
    styleUrls: ['./browse-courts.component.css'],
    standalone: false
})
export class BrowseCourtsComponent implements OnInit {
    terrains: any[] = [];
    loading = true;

    constructor(
        private terrainService: TerrainService,
        private router: Router
    ) { }

    ngOnInit(): void {
        this.loadTerrains();
    }

    loadTerrains(): void {
        this.loading = true;
        this.terrainService.getActiveTerrains().subscribe({
            next: (data) => {
                this.terrains = data;
                this.loading = false;
            },
            error: (error) => {
                console.error('Error:', error);
                this.loading = false;
            }
        });
    }

    viewTimeSlots(terrainId: number): void {
        this.router.navigate(['/time-slots', terrainId]);
    }
}
