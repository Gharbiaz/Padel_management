import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CreneauService } from '../../../services/creneau.service';
import { TerrainService } from '../../../services/terrain.service';
import { ReservationService } from '../../../services/reservation.service';
import { AuthService } from '../../../services/auth.service';
import { ToastService } from '../../../services/toast.service';

@Component({
    selector: 'app-view-time-slots',
    templateUrl: './view-time-slots.component.html',
    styleUrls: ['./view-time-slots.component.css']
})
export class ViewTimeSlotsComponent implements OnInit {
    terrainId!: number;
    terrain: any = null;
    creneaux: any[] = [];
    loading = true;

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private creneauService: CreneauService,
        private terrainService: TerrainService,
        private reservationService: ReservationService,
        private authService: AuthService,
        private toastService: ToastService
    ) { }

    ngOnInit(): void {
        this.terrainId = +this.route.snapshot.paramMap.get('id')!;
        this.loadData();
    }

    loadData(): void {
        this.loading = true;
        this.terrainService.getTerrainById(this.terrainId).subscribe({
            next: (terrain) => {
                this.terrain = terrain;
                this.creneauService.getCreneauxDisponiblesByTerrain(this.terrainId).subscribe({
                    next: (creneaux) => {
                        this.creneaux = creneaux;
                        this.loading = false;
                    },
                    error: (error) => {
                        console.error('Erreur lors du chargement des créneaux:', error);
                        this.toastService.show('Erreur lors du chargement des créneaux horaires', 'danger');
                        this.loading = false;
                    }
                });
            },
            error: (error) => {
                console.error('Erreur lors du chargement du terrain:', error);
                this.toastService.show('Erreur lors du chargement du terrain', 'danger');
                this.loading = false;
            }
        });
    }

    getTerrainImage(terrain: any): string {
        if (!terrain || !terrain.imageUrl) {
            return 'https://images.unsplash.com/photo-1554068865-24cecd4e34b8?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80';
        }
        if (terrain.imageUrl.startsWith('http')) {
            return terrain.imageUrl;
        }
        return '/' + terrain.imageUrl;
    }

    makeReservation(creneauId: number | undefined): void {
        if (!creneauId) return;

        const user = this.authService.currentUserValue;
        if (!user) {
            this.toastService.show('Veuillez vous connecter', 'warning');
            this.router.navigate(['/login']);
            return;
        }

        if (!user.id) {
            this.toastService.show('Erreur session: Identifiant utilisateur introuvable.', 'danger');
            this.authService.logout();
            this.router.navigate(['/login']);
            return;
        }

        const request = {
            utilisateurId: user.id,
            terrainId: this.terrainId,
            creneauId: creneauId
        };

        this.reservationService.createReservation(request).subscribe({
            next: () => {
                this.toastService.show('Réservation créée ! En attente d\'approbation.', 'success');
                this.router.navigate(['/my-reservations']);
            },
            error: (error) => {
                const errorMessage = error.error?.message || error.error || 'Impossible de créer la réservation';
                this.toastService.show(errorMessage, 'danger');
                console.error('Détails erreur:', error);
            }
        });
    }
}
