import { Component, OnInit } from '@angular/core';
import { TerrainService } from '../../services/terrain.service';
import { CreneauService } from '../../services/creneau.service';
import { ReservationService } from '../../services/reservation.service';
import { AuthService } from '../../services/auth.service';
import { Terrain, Creneau } from '../../models/reservation.model';

@Component({
    selector: 'app-terrain-list',
    templateUrl: './terrain-list.component.html',
    styleUrls: ['./terrain-list.component.css']
})
export class TerrainListComponent implements OnInit {
    terrains: Terrain[] = [];
    selectedTerrain: Terrain | null = null;
    creneaux: Creneau[] = [];
    selectedCreneau: Creneau | null = null;
    loading: boolean = false;
    message: string = '';
    messageType: string = '';

    constructor(
        private terrainService: TerrainService,
        private creneauService: CreneauService,
        private reservationService: ReservationService,
        public authService: AuthService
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
                console.error('Error loading terrains:', error);
                this.loading = false;
                this.showMessage('Erreur lors du chargement des terrains', 'danger');
            }
        });
    }

    selectTerrain(terrain: Terrain): void {
        this.selectedTerrain = terrain;
        this.selectedCreneau = null;
        this.loadCreneaux(terrain.idTerrain!);
    }

    loadCreneaux(terrainId: number): void {
        this.loading = true;
        this.creneauService.getCreneauxDisponiblesByTerrain(terrainId).subscribe({
            next: (data) => {
                this.creneaux = data;
                this.loading = false;
            },
            error: (error) => {
                console.error('Error loading creneaux:', error);
                this.loading = false;
                this.showMessage('Erreur lors du chargement des créneaux', 'danger');
            }
        });
    }

    selectCreneau(creneau: Creneau): void {
        this.selectedCreneau = creneau;
    }

    makeReservation(): void {
        if (!this.selectedTerrain || !this.selectedCreneau) {
            this.showMessage('Veuillez sélectionner un terrain et un créneau', 'danger');
            return;
        }

        const user = this.authService.currentUserValue;
        if (!user || !user.id) {
            this.showMessage('Vous devez être connecté pour réserver', 'danger');
            return;
        }

        const reservation = {
            utilisateurId: user.id,
            creneauId: this.selectedCreneau.idCreneau,
            terrainId: this.selectedTerrain.idTerrain
        };

        this.loading = true;
        this.reservationService.createReservation(reservation).subscribe({
            next: (response) => {
                this.loading = false;
                this.showMessage('Réservation créée avec succès !', 'success');
                this.selectedCreneau = null;
                this.loadCreneaux(this.selectedTerrain!.idTerrain!);
            },
            error: (error) => {
                this.loading = false;
                this.showMessage(error.error || 'Erreur lors de la réservation', 'danger');
            }
        });
    }

    showMessage(message: string, type: string): void {
        this.message = message;
        this.messageType = type;
        setTimeout(() => {
            this.message = '';
        }, 5000);
    }

    formatDate(dateString: string): string {
        const date = new Date(dateString);
        return date.toLocaleString('fr-FR');
    }

    formatTimeOnly(dateString: string): string {
        const date = new Date(dateString);
        return date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
    }
}

