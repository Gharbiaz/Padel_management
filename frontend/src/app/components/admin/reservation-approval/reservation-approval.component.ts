import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../../../services/reservation.service';

@Component({
    selector: 'app-reservation-approval',
    templateUrl: './reservation-approval.component.html',
    styleUrls: ['./reservation-approval.component.css']
})
export class ReservationApprovalComponent implements OnInit {
    pendingReservations: any[] = [];
    loading = true;

    constructor(private reservationService: ReservationService) { }

    ngOnInit(): void {
        this.loadPendingReservations();
    }

    loadPendingReservations(): void {
        this.loading = true;
        this.reservationService.getReservationsByStatut('EN_ATTENTE').subscribe({
            next: (data) => {
                console.log('Réservations reçues:', data);
                this.pendingReservations = data;
                // Debug: vérifier les IDs
                this.pendingReservations.forEach(reservation => {
                    console.log('Réservation ID:', reservation.idReservation, 'Data:', reservation);
                });
                this.loading = false;
            },
            error: (error) => {
                console.error('Error:', error);
                this.loading = false;
            }
        });
    }

    approveReservation(id: number): void {
        console.log('Approbation de la réservation ID:', id);
        if (!id) {
            alert('Erreur: ID de réservation invalide');
            return;
        }
        this.reservationService.updateReservationStatut(id, 'VALIDE').subscribe({
            next: () => {
                alert('Réservation approuvée!');
                this.loadPendingReservations();
            },
            error: (error) => {
                console.error('Erreur lors de l\'approbation:', error);
                alert('Erreur lors de l\'approbation: ' + (error.error?.message || error.message || 'Erreur inconnue'));
            }
        });
    }

    rejectReservation(id: number): void {
        if (confirm('Refuser cette réservation?')) {
            this.reservationService.updateReservationStatut(id, 'REFUSE').subscribe({
                next: () => {
                    alert('Réservation refusée!');
                    this.loadPendingReservations();
                },
                error: (error) => {
                    console.error('Erreur lors du refus:', error);
                    alert('Erreur lors du refus: ' + (error.error?.message || error.message || 'Erreur inconnue'));
                }
            });
        }
    }
}
