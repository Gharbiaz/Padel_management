package com.padel.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatisticsDTO {
    private long totalReservations;
    private long pendingReservations;
    private long approvedReservations;
    private long rejectedReservations;
    private long cancelledReservations;
    private long totalUsers;
    private long totalCourts;
    private long totalTimeSlots;
    private double totalRevenue;
    private long activeUsers; // Users with at least one reservation
}
