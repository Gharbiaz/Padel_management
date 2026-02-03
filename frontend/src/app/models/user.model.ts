export interface Utilisateur {
    id?: number;
    nom: string;
    email: string;
    motDePasse?: string;
    telephone?: string;
    role: string;
}

export interface LoginRequest {
    email: string;
    password: string;
}

export interface RegisterRequest {
    nom: string;
    email: string;
    password: string;
    telephone: string;
}

export interface JwtResponse {
    token: string;
    id: number;
    email: string;
    nom: string;
    role: string;
}
