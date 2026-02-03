import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface Toast {
    message: string;
    type: 'success' | 'danger' | 'info' | 'warning';
}

@Injectable({
    providedIn: 'root'
})
export class ToastService {
    private toastsSubject = new BehaviorSubject<Toast[]>([]);
    toasts$ = this.toastsSubject.asObservable();

    show(message: string, type: 'success' | 'danger' | 'info' | 'warning' = 'info') {
        const currentToasts = this.toastsSubject.value;
        const newToast = { message, type };
        this.toastsSubject.next([...currentToasts, newToast]);

        setTimeout(() => {
            this.remove(newToast);
        }, 5000);
    }

    private remove(toast: Toast) {
        const currentToasts = this.toastsSubject.value;
        this.toastsSubject.next(currentToasts.filter(t => t !== toast));
    }
}
