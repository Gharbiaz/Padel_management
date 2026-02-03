import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { NavbarComponent } from './components/navbar/navbar.component';
import { TerrainListComponent } from './components/terrain-list/terrain-list.component';
import { HomeComponent } from './components/home/home.component';
import { ReservationListComponent } from './components/reservation-list/reservation-list.component';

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

// Standalone Components (Must be imported, not declared)
import { TopNavbarComponent } from './components/top-navbar/top-navbar.component';
import { ToastComponent } from './components/toast/toast.component';
import { FooterComponent } from './components/footer/footer.component';

import { JwtInterceptor } from './interceptors/jwt.interceptor';

@NgModule({
    declarations: [
        AppComponent,
        LoginComponent,
        RegisterComponent,
        NavbarComponent,
        TerrainListComponent,
        HomeComponent,
        ReservationListComponent,
        AdminDashboardComponent,
        CourtManagementComponent,
        TimeSlotManagementComponent,
        ReservationApprovalComponent,
        ReservationHistoryComponent,
        BrowseCourtsComponent,
        ViewTimeSlotsComponent,
        MyReservationsComponent,
        ForgotPasswordComponent,
        ResetPasswordComponent
    ],
    imports: [
        BrowserModule,
        AppRoutingModule,
        HttpClientModule,
        FormsModule,
        TopNavbarComponent,
        ToastComponent,
        FooterComponent
    ],
    providers: [
        { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor, multi: true }
    ],
    bootstrap: [AppComponent]
})
export class AppModule { }
