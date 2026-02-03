import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../../services/reservation.service';
import { AuthService } from '../../services/auth.service';
import { Reservation } from '../../models/reservation.model';

@Component({
    selector: 'app-reservation-list',
    templateUrl: './reservation-list.component.html',
    styleUrls: ['./reservation-list.component.css'],
    standalone: false
})
export class ReservationListComponent implements OnInit {
    reservations: Reservation[] = [];
    loading: boolean = false;
    errorMessage: string = '';

    constructor(
        private reservationService: ReservationService,
        private authService: AuthService
    ) { }

    ngOnInit(): void {
        this.loadReservations();
    }

    loadReservations(): void {
        const user = this.authService.currentUserValue;
        if (user && user.id) {
            this.loading = true;
            this.reservationService.getReservationsByUtilisateur(user.id).subscribe({
                next: (data) => {
                    this.reservations = data;
                    this.loading = false;
                },
                error: (error) => {
                    console.error('Error loading reservations:', error);
                    this.errorMessage = 'Erreur lors du chargement de vos réservations';
                    this.loading = false;
                }
            });
        }
    }

    getStatusClass(status: string): string {
        switch (status) {
            case 'VALIDE': return 'badge-success';
            case 'EN_ATTENTE': return 'badge-warning';
            case 'REFUSE': return 'badge-danger';
            case 'ANNULE': return 'badge-secondary';
            default: return 'badge-info';
        }
    }

    formatDate(dateString: string): string {
        const date = new Date(dateString);
        return date.toLocaleString('fr-FR');
    }
}
