import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { TerrainListComponent } from './components/terrain-list/terrain-list.component';
import { HomeComponent } from './components/home/home.component';
import { ReservationListComponent } from './components/reservation-list/reservation-list.component';
import { AuthGuard } from './guards/auth.guard';
import { AdminGuard } from './guards/admin.guard';

// Admin Components
import { AdminDashboardComponent } from './components/admin/admin-dashboard/admin-dashboard.component';
import { CourtManagementComponent } from './components/admin/court-management/court-management.component';
import { TimeSlotManagementComponent } from './components/admin/time-slot-management/time-slot-management.component';
import { ReservationApprovalComponent } from './components/admin/reservation-approval/reservation-approval.component';
import { ReservationHistoryComponent } from './components/admin/reservation-history/reservation-history.component';

// User Components
import { BrowseCourtsComponent } from './components/user/browse-courts/browse-courts.component';
import { ViewTimeSlotsComponent } from './components/user/view-time-slots/view-time-slots.component';
import { MyReservationsComponent } from './components/user/my-reservations/my-reservations.component';
import { ForgotPasswordComponent } from './components/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './components/reset-password/reset-password.component';

const routes: Routes = [
    { path: '', component: HomeComponent },
    { path: 'home', component: HomeComponent },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    { path: 'forgot-password', component: ForgotPasswordComponent },
    { path: 'reset-password/:token', component: ResetPasswordComponent },

    // Admin Routes
    { path: 'admin/dashboard', component: AdminDashboardComponent, canActivate: [AdminGuard] },
    { path: 'admin/courts', component: CourtManagementComponent, canActivate: [AdminGuard] },
    { path: 'admin/time-slots', component: TimeSlotManagementComponent, canActivate: [AdminGuard] },
    { path: 'admin/approvals', component: ReservationApprovalComponent, canActivate: [AdminGuard] },
    { path: 'admin/history', component: ReservationHistoryComponent, canActivate: [AdminGuard] },

    // User Routes
    { path: 'browse-courts', component: BrowseCourtsComponent, canActivate: [AuthGuard] },
    { path: 'time-slots/:id', component: ViewTimeSlotsComponent, canActivate: [AuthGuard] },
    { path: 'my-reservations', component: MyReservationsComponent, canActivate: [AuthGuard] },

    // Legacy routes
    { path: 'terrains', component: TerrainListComponent, canActivate: [AuthGuard] },
    { path: 'mes-reservations', component: ReservationListComponent, canActivate: [AuthGuard] },

    { path: '**', redirectTo: '/home' }
];

@NgModule({
    imports: [RouterModule.forRoot(routes)],
    exports: [RouterModule]
})
export class AppRoutingModule { }
