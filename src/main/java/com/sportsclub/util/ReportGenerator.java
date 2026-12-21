package com.sportsclub.util;

import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.payment.Payment;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.schedule.Schedule;
import com.sportsclub.service.SportsClubManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Builds a structured plain-text summary report of the entire Sports Club state.
 */
public final class ReportGenerator {

    private static final DateTimeFormatter HEADER_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReportGenerator() {
    }

    public static String generateClubReport(SportsClubManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("SportsClubManager cannot be null.");
        }

        List<Member> members = manager.getAllMembers();
        List<Coach> coaches = manager.getAllCoaches();
        List<SportsActivity> sortedActivities = manager.getSortedActivities();
        List<Schedule> schedules = manager.getAllSchedules();
        List<Payment> payments = manager.getAllPayments();
        List<Certifiable> certifiables = manager.getAllCertifiableEntities();
        List<Certifiable> expiredCerts = manager.getExpiredCertifications();

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("           SPORTS CLUB MANAGEMENT SYSTEM - CLUB REPORT\n");
        sb.append("==================================================================\n");
        sb.append("Generated At      : ").append(LocalDateTime.now().format(HEADER_FORMAT)).append("\n");
        sb.append("Total Members     : ").append(members.size()).append("\n");
        sb.append("Total Coaches     : ").append(coaches.size()).append("\n");
        sb.append("Total Activities  : ").append(sortedActivities.size()).append("\n");
        sb.append("Weekly Schedules  : ").append(schedules.size()).append("\n");
        sb.append(String.format(Locale.ROOT, "Net Revenue       : $%.2f%n", manager.getTotalRevenue()));
        sb.append(String.format(Locale.ROOT, "Total Refunded    : $%.2f%n", manager.getTotalRefunded()));
        sb.append("Expired Certs     : ").append(expiredCerts.size()).append(" / ").append(certifiables.size()).append("\n\n");

        sb.append("--- 1. SPORTS ACTIVITIES (Sorted via GenericSorter / Comparable) ---\n");
        for (SportsActivity activity : sortedActivities) {
            sb.append(String.format(
                    Locale.ROOT,
                    "  [%s] %-30s | %-16s | Fee: $%6.2f | Spots: %d/%d%n",
                    activity.getActivityId(), activity.getName(), activity.getActivityCategory(),
                    activity.calculateSessionFee(), activity.getEnrolledCount(), activity.getMaxCapacity()
            ));
        }

        sb.append("\n--- 2. MEMBERS ---\n");
        for (Member member : members) {
            sb.append(String.format(
                    Locale.ROOT,
                    "  [%s] %-22s | %-7s | Discount: %4.1f%% | Enrolled: %d | %s%n",
                    member.getId(), member.getFullName(), member.getMembershipTier(),
                    member.getEffectiveDiscountPercent(), member.getEnrolledActivityCount(),
                    member.isActive() ? "Active" : "Inactive"
            ));
        }

        sb.append("\n--- 3. COACHES & CERTIFICATION AUDIT ---\n");
        for (Coach coach : coaches) {
            sb.append(String.format(
                    Locale.ROOT,
                    "  [%s] %-20s | %-24s | Cert: %-12s | Exp: %s (%s)%n",
                    coach.getId(), coach.getFullName(), coach.getSpecialization(),
                    coach.getCertificationId(), coach.getCertificationExpiry(),
                    coach.isCertificationValid() ? "VALID" : "EXPIRED"
            ));
        }

        sb.append("\n--- 4. WEEKLY SCHEDULES ---\n");
        for (Schedule schedule : schedules) {
            sb.append(String.format(
                    Locale.ROOT,
                    "  [%s] %-9s %s | %-26s | Coach: %-15s | %s (%d/%d)%n",
                    schedule.getScheduleId(), schedule.getDayOfWeek(), schedule.getTimeRangeFormatted(),
                    schedule.getActivity().getName(), schedule.getCoach().getFullName(),
                    schedule.getFacility(), schedule.getRegisteredCount(), schedule.getMaxParticipants()
            ));
        }

        sb.append("\n--- 5. PAYMENTS SUMMARY ---\n");
        for (Payment payment : payments) {
            sb.append(String.format(
                    Locale.ROOT,
                    "  [%s] %-18s | %-6s | Gross: $%6.2f | Disc: %4.1f%% | Net: $%6.2f | %s%n",
                    payment.getPaymentId(), payment.getMember().getFullName(), payment.getPaymentMethod(),
                    payment.getGrossAmount(), payment.getDiscountPercent(),
                    payment.calculateNetAmount(), payment.getStatus()
            ));
        }
        sb.append(String.format(Locale.ROOT, "%nTotal Collected (COMPLETED): $%.2f%n", manager.getTotalRevenue()));
        sb.append(String.format(Locale.ROOT, "Total Refunded  (REFUNDED) : $%.2f%n", manager.getTotalRefunded()));
        sb.append("==================================================================\n");
        return sb.toString();
    }
}
