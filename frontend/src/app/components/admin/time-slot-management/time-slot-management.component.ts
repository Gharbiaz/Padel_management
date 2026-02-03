import { Component, OnInit } from '@angular/core';
import { CreneauService } from '../../../services/creneau.service';
import { TerrainService } from '../../../services/terrain.service';
import { ToastService } from '../../../services/toast.service';

@Component({
    selector: 'app-time-slot-management',
    templateUrl: './time-slot-management.component.html',
    styleUrls: ['./time-slot-management.component.css']
})
export class TimeSlotManagementComponent implements OnInit {
    creneaux: any[] = [];
    terrains: any[] = [];
    loading = true;
    showAddForm = false;

    newCreneau = {
        terrainId: 0,
        heureDebut: '',
        heureFin: ''
    };

    constructor(
        private creneauService: CreneauService,
        private terrainService: TerrainService,
        private toastService: ToastService
    ) { }

    ngOnInit(): void {
        this.loadData();
    }

    loadData(): void {
        this.loading = true;
        this.terrainService.getAllTerrains().subscribe(terrains => {
            this.terrains = terrains;
            this.creneauService.getAllCreneaux().subscribe(creneaux => {
                this.creneaux = creneaux;
                this.loading = false;
            });
        });
    }

    addCreneau(): void {
        const today = new Date().toISOString().split('T')[0];

        const payload = {
            terrainId: this.newCreneau.terrainId,
            heureDebut: `${today}T${this.newCreneau.heureDebut}:00`,
            heureFin: `${today}T${this.newCreneau.heureFin}:00`
        };

        this.creneauService.createCreneau(payload).subscribe({
            next: () => {
                this.loadData();
                this.showAddForm = false;
                this.resetForm();
                this.toastService.show('Créneau ajouté avec succès!', 'success');
            },
            error: (error) => {
                this.toastService.show('Erreur: ' + (error.error || 'Impossible d\'ajouter le créneau'), 'danger');
            }
        });
    }

    deleteCreneau(id: number): void {
        if (confirm('Supprimer ce créneau?')) {
            this.creneauService.deleteCreneau(id).subscribe({
                next: () => {
                    this.loadData();
                    this.toastService.show('Créneau supprimé!', 'success');
                },
                error: (error) => this.toastService.show('Erreur lors de la suppression', 'danger')
            });
        }
    }

    getTerrainName(terrainId: number): string {
        const terrain = this.terrains.find(t => t.idTerrain === terrainId);
        return terrain ? terrain.nom : 'N/A';
    }

    resetForm(): void {
        this.newCreneau = { terrainId: 0, heureDebut: '', heureFin: '' };
    }
}
