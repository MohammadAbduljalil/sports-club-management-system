package com.sportsclub.service;

import com.sportsclub.model.activity.AquaticActivity;
import com.sportsclub.model.activity.FitnessClassActivity;
import com.sportsclub.model.activity.IndividualSportActivity;
import com.sportsclub.model.activity.TeamSportActivity;
import com.sportsclub.model.payment.CardPayment;
import com.sportsclub.model.payment.CashPayment;
import com.sportsclub.model.payment.OnlinePayment;
import com.sportsclub.model.payment.PaymentStatus;
import com.sportsclub.model.person.VipMember;
import com.sportsclub.util.ReportGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleDataSeederAndReportTest {

    @Test
    @DisplayName("SampleDataSeeder populates all entity types cleanly without conflicts")
    void seedsCompleteValidDemoData() {
        SportsClubManager manager = new SportsClubManager();
        SampleDataSeeder.seed(manager);

        assertEquals(6, manager.getAllMembers().size());
        assertEquals(2, manager.getAllMembers().stream().filter(m -> m instanceof VipMember).count());
        assertEquals(4, manager.getAllCoaches().size());
        assertEquals(8, manager.getAllActivities().size());
        assertEquals(6, manager.getAllSchedules().size());
        assertEquals(6, manager.getAllPayments().size());

        assertTrue(manager.getAllActivities().stream().anyMatch(a -> a instanceof TeamSportActivity));
        assertTrue(manager.getAllActivities().stream().anyMatch(a -> a instanceof IndividualSportActivity));
        assertTrue(manager.getAllActivities().stream().anyMatch(a -> a instanceof AquaticActivity));
        assertTrue(manager.getAllActivities().stream().anyMatch(a -> a instanceof FitnessClassActivity));

        assertTrue(manager.getAllPayments().stream().anyMatch(p -> p instanceof CashPayment));
        assertTrue(manager.getAllPayments().stream().anyMatch(p -> p instanceof CardPayment));
        assertTrue(manager.getAllPayments().stream().anyMatch(p -> p instanceof OnlinePayment));
        assertEquals(5, manager.getAllPayments().stream().filter(p -> p.getStatus() == PaymentStatus.COMPLETED).count());
        assertEquals(1, manager.getAllPayments().stream().filter(p -> p.getStatus() == PaymentStatus.REFUNDED).count());
        assertEquals(0, manager.getExpiredCertifications().size());
        assertTrue(manager.getTotalRevenue() > 0.0);
        assertTrue(manager.getTotalRefunded() > 0.0);
    }

    @Test
    @DisplayName("ReportGenerator builds full formatted club report and rejects null manager")
    void generatesCompleteReport() {
        SportsClubManager manager = new SportsClubManager();
        SampleDataSeeder.seed(manager);

        String report = ReportGenerator.generateClubReport(manager);
        assertTrue(report.contains("SPORTS CLUB MANAGEMENT SYSTEM - CLUB REPORT"));
        assertTrue(report.contains("Sorted via GenericSorter / Comparable"));
        assertTrue(report.contains("Premier Football League"));
        assertTrue(report.contains("Olympic Heated Swimming"));
        assertTrue(report.contains("Total Collected (COMPLETED)"));
        assertTrue(report.contains("Total Refunded  (REFUNDED)"));

        // Verify Morning Vinyasa Yoga ($25) appears before Olympic Heated Swimming ($75) in sorted section
        assertTrue(report.indexOf("Morning Vinyasa Yoga") < report.indexOf("Olympic Heated Swimming"));

        assertThrows(IllegalArgumentException.class, () -> ReportGenerator.generateClubReport(null));
    }
}
