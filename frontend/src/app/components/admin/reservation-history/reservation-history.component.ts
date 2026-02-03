import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../../../services/reservation.service';

@Component({
    selector: 'app-reservation-history',
    templateUrl: './reservation-history.component.html',
    styleUrls: ['./reservation-history.component.css']
})
export class ReservationHistoryComponent implements OnInit {
    reservations: any[] = [];
    filteredReservations: any[] = [];
    loading = true;
    filterStatut = 'ALL';

    constructor(private reservationService: ReservationService) { }

    ngOnInit(): void {
        this.loadAllReservations();
    }

    loadAllReservations(): void {
        this.loading = true;
        this.reservationService.getAllReservations().subscribe({
            next: (data) => {
                this.reservations = data;
                this.applyFilter();
                this.loading = false;
            },
            error: (error) => {
                console.error('Error:', error);
                this.loading = false;
            }
        });
    }

    applyFilter(): void {
        if (this.filterStatut === 'ALL') {
            this.filteredReservations = this.reservations;
        } else {
            this.filteredReservations = this.reservations.filter(r => r.statut === this.filterStatut);
        }
    }

    getStatusBadgeClass(statut: string): string {
        switch (statut) {
            case 'EN_ATTENTE': return 'bg-warning';
            case 'VALIDE': return 'bg-success';
            case 'REFUSE': return 'bg-danger';
            case 'ANNULE': return 'bg-secondary';
            default: return 'bg-info';
        }
    }

    getStatusLabel(statut: string): string {
        switch (statut) {
            case 'EN_ATTENTE': return 'En Attente';
            case 'VALIDE': return 'Validé';
            case 'REFUSE': return 'Refusé';
            case 'ANNULE': return 'Annulé';
            default: return statut;
        }
    }
}
