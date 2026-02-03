import { Component, OnInit } from '@angular/core';
import { TerrainService } from '../../../services/terrain.service';
import { ToastService } from '../../../services/toast.service';

@Component({
    selector: 'app-court-management',
    templateUrl: './court-management.component.html',
    styleUrls: ['./court-management.component.css'],
    standalone: false
})
export class CourtManagementComponent implements OnInit {
    terrains: any[] = [];
    loading = true;
    showAddForm = false;
    editingTerrain: any = null;

    newTerrain = {
        nom: '',
        type: 'INTERIEUR',
        prixHoraire: 0,
        disponible: true
    };

    constructor(
        private terrainService: TerrainService,
        private toastService: ToastService
    ) { }

    ngOnInit(): void {
        this.loadTerrains();
    }

    loadTerrains(): void {
        this.loading = true;
        this.terrainService.getAllTerrains().subscribe({
            next: (data) => {
                this.terrains = data;
                this.loading = false;
            },
            error: (error) => {
                console.error('Error loading terrains:', error);
                this.loading = false;
            }
        });
    }

    addTerrain(): void {
        this.terrainService.createTerrain(this.newTerrain).subscribe({
            next: () => {
                this.loadTerrains();
                this.showAddForm = false;
                this.resetForm();
                this.toastService.show('Terrain ajouté avec succès!', 'success');
            },
            error: (error) => {
                console.error('Error adding terrain:', error);
                this.toastService.show('Erreur lors de l\'ajout du terrain', 'danger');
            }
        });
    }

    startEdit(terrain: any): void {
        this.editingTerrain = { ...terrain };
    }

    saveEdit(): void {
        if (this.editingTerrain) {
            this.terrainService.updateTerrain(this.editingTerrain.idTerrain, this.editingTerrain).subscribe({
                next: () => {
                    this.loadTerrains();
                    this.editingTerrain = null;
                    this.toastService.show('Terrain modifié avec succès!', 'success');
                },
                error: (error) => {
                    console.error('Error updating terrain:', error);
                    this.toastService.show('Erreur lors de la modification', 'danger');
                }
            });
        }
    }

    cancelEdit(): void {
        this.editingTerrain = null;
    }

    deleteTerrain(id: number): void {
        if (confirm('Êtes-vous sûr de vouloir supprimer ce terrain?')) {
            this.terrainService.deleteTerrain(id).subscribe({
                next: () => {
                    this.loadTerrains();
                    this.toastService.show('Terrain supprimé avec succès!', 'success');
                },
                error: (error) => {
                    console.error('Error deleting terrain:', error);
                    this.toastService.show('Erreur lors de la suppression', 'danger');
                }
            });
        }
    }

    resetForm(): void {
        this.newTerrain = {
            nom: '',
            type: 'INTERIEUR',
            prixHoraire: 0,
            disponible: true
        };
    }
}
