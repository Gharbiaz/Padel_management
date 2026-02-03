export interface Terrain {
    idTerrain?: number;
    nom: string;
    type: string;
    prixHoraire: number;
    disponible: boolean;
    imageUrl?: string;
    description?: string;
    lieu?: string;
    rating?: number;
}

export interface Creneau {
    idCreneau?: number;
    heureDebut: string;
    heureFin: string;
    disponible: boolean;
    terrain?: Terrain;
}

export interface Reservation {
    idReservation?: number;
    dateReservation: string;
    statut: string;
    adherent?: any;
    creneau?: Creneau;
    terrain?: Terrain;
}
