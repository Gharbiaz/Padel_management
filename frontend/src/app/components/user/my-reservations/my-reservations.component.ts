import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../../../services/reservation.service';
import { AuthService } from '../../../services/auth.service';
import { ToastService } from '../../../services/toast.service';

@Component({
    selector: 'app-my-reservations',
    templateUrl: './my-reservations.component.html',
    styleUrls: ['./my-reservations.component.css']
})
export class MyReservationsComponent implements OnInit {
    reservations: any[] = [];
    loading = true;

    constructor(
        private reservationService: ReservationService,
        private authService: AuthService,
        private toastService: ToastService
    ) { }

    ngOnInit(): void {
        this.loadMyReservations();
    }

    loadMyReservations(): void {
        const user = this.authService.currentUserValue;
        if (!user) return;

        this.loading = true;
        this.reservationService.getReservationsByUtilisateur(user.id).subscribe({
            next: (data) => {
                this.reservations = data;
                this.loading = false;
            },
            error: (error) => {
                console.error('Error:', error);
                this.loading = false;
            }
        });
    }

    cancelReservation(id: number): void {
        if (confirm('Annuler cette réservation?')) {
            this.reservationService.deleteReservation(id).subscribe({
                next: () => {
                    this.toastService.show('Réservation annulée avec succès', 'success');
                    this.loadMyReservations();
                },
                error: (error) => this.toastService.show('Erreur lors de l\'annulation', 'danger')
            });
        }
    }

    canCancel(statut: string): boolean {
        return statut === 'EN_ATTENTE' || statut === 'VALIDE';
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
