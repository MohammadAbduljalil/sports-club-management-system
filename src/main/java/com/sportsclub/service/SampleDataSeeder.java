package com.sportsclub.service;

import com.sportsclub.exception.ClubException;
import com.sportsclub.model.activity.AquaticActivity;
import com.sportsclub.model.activity.FitnessClassActivity;
import com.sportsclub.model.activity.IndividualSportActivity;
import com.sportsclub.model.activity.SkillLevel;
import com.sportsclub.model.activity.TeamSportActivity;
import com.sportsclub.model.payment.CardPayment;
import com.sportsclub.model.payment.CashPayment;
import com.sportsclub.model.payment.OnlinePayment;
import com.sportsclub.model.payment.Payment;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.person.VipMember;
import com.sportsclub.model.schedule.Schedule;
import com.sportsclub.util.IdGenerator;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Seeds realistic sample data so the application launches ready to explore and demo.
 */
public final class SampleDataSeeder {

    private SampleDataSeeder() {
    }

    public static void seed(SportsClubManager manager) {
        manager.clearAll();
        try {
            // 6 Members: 4 Regular + 2 VIP
            Member m1 = new Member(IdGenerator.nextMemberId(), "Omar Hassan", "omar.hassan@club.edu",
                    "+20-100-555-0101", LocalDate.now().minusMonths(8), 50.0);
            Member m2 = new Member(IdGenerator.nextMemberId(), "Salma Mansour", "salma.mansour@club.edu",
                    "+20-100-555-0102", LocalDate.now().minusMonths(6), 50.0);
            Member m3 = new Member(IdGenerator.nextMemberId(), "Youssef Adel", "youssef.adel@club.edu",
                    "+20-100-555-0103", LocalDate.now().minusMonths(5), 55.0);
            Member m4 = new Member(IdGenerator.nextMemberId(), "Nour Ibrahim", "nour.ibrahim@club.edu",
                    "+20-100-555-0104", LocalDate.now().minusMonths(3), 50.0);
            VipMember m5 = new VipMember(IdGenerator.nextMemberId(), "Karim El-Sayed", "karim.elsayed@club.edu",
                    "+20-100-555-0105", LocalDate.now().minusMonths(12), 120.0, 20.0, 8, true);
            VipMember m6 = new VipMember(IdGenerator.nextMemberId(), "Laila Fouad", "laila.fouad@club.edu",
                    "+20-100-555-0106", LocalDate.now().minusMonths(10), 120.0, 25.0, 5, true);

            manager.addMember(m1);
            manager.addMember(m2);
            manager.addMember(m3);
            manager.addMember(m4);
            manager.addMember(m5);
            manager.addMember(m6);

            // 4 Certified Coaches (all valid future expiration dates)
            Coach c1 = new Coach(IdGenerator.nextCoachId(), "Tarek Nabil", "tarek.nabil@club.edu",
                    "+20-111-444-0201", LocalDate.now().minusYears(3), "Team Sports", 10, 45.0,
                    "CERT-TS-101", LocalDate.now().plusYears(2));
            Coach c2 = new Coach(IdGenerator.nextCoachId(), "Hana Samir", "hana.samir@club.edu",
                    "+20-111-444-0202", LocalDate.now().minusYears(2), "Aquatics & Lifeguarding", 7, 50.0,
                    "CERT-AQ-204", LocalDate.now().plusMonths(18));
            Coach c3 = new Coach(IdGenerator.nextCoachId(), "Rami Khaled", "rami.khaled@club.edu",
                    "+20-111-444-0203", LocalDate.now().minusYears(4), "Racket Sports", 12, 55.0,
                    "CERT-RK-309", LocalDate.now().plusYears(1));
            Coach c4 = new Coach(IdGenerator.nextCoachId(), "Dina Sherif", "dina.sherif@club.edu",
                    "+20-111-444-0204", LocalDate.now().minusMonths(18), "Fitness & Wellness", 6, 40.0,
                    "CERT-FW-412", LocalDate.now().plusMonths(14));

            manager.addCoach(c1);
            manager.addCoach(c2);
            manager.addCoach(c3);
            manager.addCoach(c4);

            // 8 Sports Activities across all 4 subclasses (deliberately unsorted by session fee)
            TeamSportActivity a1 = new TeamSportActivity(
                    IdGenerator.nextActivityId(), "Premier Football League",
                    "Competitive 7-a-side turf match with official officiating.",
                    45.0, 14, 7, "Artificial Turf", true); // $60.00

            AquaticActivity a2 = new AquaticActivity(
                    IdGenerator.nextActivityId(), "Olympic Heated Swimming",
                    "Structured endurance lap training in a temperature-controlled pool.",
                    55.0, 12, 2.2, true, "LG-POOL-881", LocalDate.now().plusMonths(10), 20.0); // $75.00

            FitnessClassActivity a3 = new FitnessClassActivity(
                    IdGenerator.nextActivityId(), "Morning Vinyasa Yoga",
                    "Mindful flexibility and breathing session for all levels.",
                    25.0, 20, "Studio A", "Low", 45, 30.0); // $25.00

            IndividualSportActivity a4 = new IndividualSportActivity(
                    IdGenerator.nextActivityId(), "Pro Tennis Clinic",
                    "One-on-small-group serve and footwork drills on clay court.",
                    40.0, 8, SkillLevel.ADVANCED, true, 12.0); // $52.00

            TeamSportActivity a5 = new TeamSportActivity(
                    IdGenerator.nextActivityId(), "Indoor Basketball Scrimmage",
                    "Fast-paced half-court and full-court pickup games.",
                    30.0, 12, 5, "Hardwood Indoor", false); // $30.00

            FitnessClassActivity a6 = new FitnessClassActivity(
                    IdGenerator.nextActivityId(), "Power HIIT Bootcamp",
                    "Extended 75-minute high-intensity cardio and strength circuit.",
                    28.0, 18, "Studio B", "High", 75, 25.0); // $38.00

            IndividualSportActivity a7 = new IndividualSportActivity(
                    IdGenerator.nextActivityId(), "Precision Archery",
                    "Target archery fundamentals with full club bow set included.",
                    35.0, 10, SkillLevel.BEGINNER, true, 10.0); // $45.00

            AquaticActivity a8 = new AquaticActivity(
                    IdGenerator.nextActivityId(), "Water Polo Conditioning",
                    "High-tempo aquatic drills in our deep non-heated lap tank.",
                    34.0, 14, 2.5, false, "LG-POOL-902", LocalDate.now().plusMonths(8), 15.0); // $42.00

            manager.addActivity(a1);
            manager.addActivity(a2);
            manager.addActivity(a3);
            manager.addActivity(a4);
            manager.addActivity(a5);
            manager.addActivity(a6);
            manager.addActivity(a7);
            manager.addActivity(a8);

            // 6 Non-overlapping Weekly Schedules
            Schedule s1 = new Schedule(IdGenerator.nextScheduleId(), a1, c1,
                    DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(19, 30), "Main Field", 14);
            Schedule s2 = new Schedule(IdGenerator.nextScheduleId(), a2, c2,
                    DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 15), "Olympic Pool", 12);
            Schedule s3 = new Schedule(IdGenerator.nextScheduleId(), a3, c4,
                    DayOfWeek.WEDNESDAY, LocalTime.of(7, 30), LocalTime.of(8, 15), "Studio A", 20);
            Schedule s4 = new Schedule(IdGenerator.nextScheduleId(), a4, c3,
                    DayOfWeek.THURSDAY, LocalTime.of(17, 0), LocalTime.of(18, 30), "Clay Court 1", 8);
            Schedule s5 = new Schedule(IdGenerator.nextScheduleId(), a5, c1,
                    DayOfWeek.FRIDAY, LocalTime.of(19, 0), LocalTime.of(20, 30), "Indoor Arena", 12);
            Schedule s6 = new Schedule(IdGenerator.nextScheduleId(), a6, c4,
                    DayOfWeek.SATURDAY, LocalTime.of(10, 0), LocalTime.of(11, 15), "Studio B", 18);

            manager.addSchedule(s1);
            manager.addSchedule(s2);
            manager.addSchedule(s3);
            manager.addSchedule(s4);
            manager.addSchedule(s5);
            manager.addSchedule(s6);

            // Enroll members into schedules (also enrolls them in underlying activities)
            manager.enrollMemberInSchedule(m1.getId(), s1.getScheduleId());
            manager.enrollMemberInSchedule(m3.getId(), s1.getScheduleId());
            manager.enrollMemberInSchedule(m5.getId(), s1.getScheduleId());

            manager.enrollMemberInSchedule(m2.getId(), s2.getScheduleId());
            manager.enrollMemberInSchedule(m6.getId(), s2.getScheduleId());

            manager.enrollMemberInSchedule(m4.getId(), s3.getScheduleId());
            manager.enrollMemberInSchedule(m2.getId(), s3.getScheduleId());

            manager.enrollMemberInSchedule(m5.getId(), s4.getScheduleId());
            manager.enrollMemberInSchedule(m6.getId(), s4.getScheduleId());

            manager.enrollMemberInSchedule(m1.getId(), s5.getScheduleId());
            manager.enrollMemberInSchedule(m3.getId(), s6.getScheduleId());
            manager.enrollMemberInSchedule(m4.getId(), s6.getScheduleId());

            // 6 Payments covering Cash, Card, and Online (5 completed, 1 refunded)
            Payment p1 = new CashPayment(IdGenerator.nextPaymentId(), m1, a1,
                    a1.calculateSessionFee(), 0.0, "Premier Football League fee", 70.0);
            Payment p2 = new CardPayment(IdGenerator.nextPaymentId(), m5, a2,
                    a2.calculateSessionFee(), m5.getVipDiscountPercent(), "Olympic Heated Swimming (VIP 20%)",
                    "Karim El-Sayed", "Visa", "4532 1900 8821 4412");
            Payment p3 = new OnlinePayment(IdGenerator.nextPaymentId(), m2, a3,
                    a3.calculateSessionFee(), a3.getMaxDiscountPercent(), "Morning Vinyasa Yoga promo",
                    "InstaPay", "IP-2026-90412", "salma.mansour@instapay");
            Payment p4 = new CardPayment(IdGenerator.nextPaymentId(), m6, null,
                    m6.getMonthlyMembershipFee(), m6.getVipDiscountPercent(), "VIP Monthly Membership Renewal",
                    "Laila Fouad", "MasterCard", "5412-7534-8910-6620");
            Payment p5 = new OnlinePayment(IdGenerator.nextPaymentId(), m3, a6,
                    a6.calculateSessionFee(), 0.0, "Power HIIT Bootcamp pass",
                    "PayPal", "PP_HIIT_7721", "youssef.adel@club.edu");
            Payment p6 = new CashPayment(IdGenerator.nextPaymentId(), m4, a7,
                    a7.calculateSessionFee(), 0.0, "Precision Archery trial (Refunded)", 50.0);

            manager.processAndRecordPayment(p1);
            manager.processAndRecordPayment(p2);
            manager.processAndRecordPayment(p3);
            manager.processAndRecordPayment(p4);
            manager.processAndRecordPayment(p5);
            manager.processAndRecordPayment(p6);
            manager.refundPayment(p6.getPaymentId());
        } catch (ClubException ex) {
            throw new IllegalStateException("Failed to seed valid sample data: " + ex.getMessage(), ex);
        }
    }
}
