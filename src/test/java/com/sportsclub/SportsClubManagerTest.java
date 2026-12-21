package com.sportsclub;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.EntityNotFoundException;
import com.sportsclub.exception.ScheduleConflictException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.Member;
import com.sportsclub.model.Payment;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.SwimmingActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VipMember;
import com.sportsclub.service.SportsClubManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SportsClubManagerTest {

    private SportsClubManager manager;
    private Member m1;
    private Member m2;
    private Coach c1;
    private Coach c2;
    private TeamSport football;
    private FitnessClass yoga;
    private SwimmingActivity swim;

    @BeforeEach
    void setUp() throws ClubException {
        manager = new SportsClubManager();

        m1 = new Member(manager.nextMemberId(), "Ali", "ali@club.edu", "0100-111");
        m2 = new Member(manager.nextMemberId(), "Sara", "sara@club.edu", "0100-222");
        manager.addMember(m1);
        manager.addMember(m2);

        c1 = new Coach(manager.nextCoachId(), "Tarek", "tarek@club.edu", "0111-111", "Team Sports", 45.0);
        c2 = new Coach(manager.nextCoachId(), "Hana", "hana@club.edu", "0111-222", "Swimming", 50.0);
        manager.addCoach(c1);
        manager.addCoach(c2);

        football = new TeamSport(manager.nextActivityId(), "Football", 40.0, 2, 2, true);        // $55
        yoga = new FitnessClass(manager.nextActivityId(), "Yoga", 25.0, 10, "Studio A", 45, 30.0); // $25
        swim = new SwimmingActivity(manager.nextActivityId(), "Swim", 50.0, 4, 2.0, true, 20.0);   // $62
        manager.addActivity(football);
        manager.addActivity(yoga);
        manager.addActivity(swim);
    }

    @Test
    @DisplayName("Rejects duplicate emails and missing IDs")
    void uniquenessAndNotFound() {
        Member dupEmail = new Member("MEM-999", "Dup", "ALI@CLUB.EDU", "0100-999");
        assertThrows(ClubException.class, () -> manager.addMember(dupEmail));
        assertThrows(EntityNotFoundException.class, () -> manager.findMemberById("MEM-404"));
        assertThrows(EntityNotFoundException.class, () -> manager.findCoachById("COA-404"));
        assertThrows(EntityNotFoundException.class, () -> manager.findActivityById("ACT-404"));
    }

    @Test
    @DisplayName("upgradeToVip preserves ID and enrollments and rejects re-upgrade")
    void upgradeToVipPreservesState() throws ClubException {
        manager.enrollMemberInActivity(m1.getId(), yoga.getId());
        VipMember vip = manager.upgradeToVip(m1.getId(), 20.0);

        assertEquals(m1.getId(), vip.getId());
        assertEquals(20.0, vip.getDiscountRate());
        assertTrue(vip.isEnrolledIn(yoga.getId()));
        assertThrows(ClubException.class, () -> manager.upgradeToVip(m1.getId(), 25.0));
    }

    @Test
    @DisplayName("Enrollment updates both sides, enforces full capacity, and cleans up on remove")
    void enrollmentAndCleanup() throws ClubException {
        manager.enrollMemberInActivity(m1.getId(), football.getId());
        manager.enrollMemberInActivity(m2.getId(), football.getId());
        assertTrue(m1.isEnrolledIn(football.getId()));
        assertTrue(football.isMemberEnrolled(m2.getId()));

        Member m3 = new Member(manager.nextMemberId(), "Nour", "nour@club.edu", "0100-333");
        manager.addMember(m3);
        assertThrows(ActivityFullException.class, () -> manager.enrollMemberInActivity(m3.getId(), football.getId()));

        manager.removeMember(m1.getId());
        assertFalse(football.isMemberEnrolled(m1.getId()));
    }

    @Test
    @DisplayName("Blocks coach and facility schedule conflicts while allowing adjacent slots")
    void scheduleConflictRules() throws ClubException {
        Schedule s1 = new Schedule(manager.nextScheduleId(), football, c1,
                DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(11, 30), "Main Field");
        manager.addSchedule(s1);

        Schedule coachClash = new Schedule(manager.nextScheduleId(), yoga, c1,
                DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(12, 0), "Studio A");
        assertThrows(ScheduleConflictException.class, () -> manager.addSchedule(coachClash));

        Schedule facilityClash = new Schedule(manager.nextScheduleId(), yoga, c2,
                DayOfWeek.MONDAY, LocalTime.of(10, 30), LocalTime.of(12, 0), "main field");
        assertThrows(ScheduleConflictException.class, () -> manager.addSchedule(facilityClash));

        Schedule adjacent = new Schedule(manager.nextScheduleId(), yoga, c1,
                DayOfWeek.MONDAY, LocalTime.of(11, 30), LocalTime.of(12, 30), "Main Field");
        manager.addSchedule(adjacent);
        assertEquals(2, manager.getAllSchedules().size());
    }

    @Test
    @DisplayName("Prevents deleting coach or activity referenced by a schedule")
    void deleteGuardsForSchedules() throws ClubException {
        Schedule s = new Schedule(manager.nextScheduleId(), football, c1,
                DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Field");
        manager.addSchedule(s);

        assertThrows(ClubException.class, () -> manager.removeCoach(c1.getId()));
        assertThrows(ClubException.class, () -> manager.removeActivity(football.getId()));

        manager.removeSchedule(s.getId());
        manager.removeCoach(c1.getId());
        manager.removeActivity(football.getId());
        assertThrows(EntityNotFoundException.class, () -> manager.findCoachById(c1.getId()));
    }

    @Test
    @DisplayName("Tracks payments, refunds, revenue, and suggested discount")
    void paymentsAndDiscounts() throws ClubException {
        Payment p1 = new Payment(manager.nextPaymentId(), m1, swim, Payment.Method.CARD, 62.0, 20.0, "Swim"); // $49.60
        Payment p2 = new Payment(manager.nextPaymentId(), m2, yoga, Payment.Method.CASH, 25.0, 0.0, "Yoga");  // $25.00
        manager.recordPayment(p1);
        manager.recordPayment(p2);

        assertEquals(74.6, manager.getTotalRevenue());
        assertEquals(0.0, manager.getTotalRefunded());

        manager.refundPayment(p2.getId());
        assertEquals(49.6, manager.getTotalRevenue());
        assertEquals(25.0, manager.getTotalRefunded());

        VipMember vip = manager.upgradeToVip(m1.getId(), 25.0);
        assertEquals(25.0, manager.calculateSuggestedDiscount(vip, swim)); // VIP 25 > swim 20
        assertEquals(30.0, manager.calculateSuggestedDiscount(vip, yoga)); // yoga 30 > VIP 25
        assertEquals(0.0, manager.calculateSuggestedDiscount(m2, football));
        assertEquals(49.6, manager.applyDiscount(swim, 20.0));
    }

    @Test
    @DisplayName("Returns sorted activities, all people, and unmodifiable lists")
    void sortingAndDefensiveCopies() {
        List<SportsActivity> sorted = manager.getSortedActivities();
        assertEquals(List.of(yoga, football, swim), sorted);
        assertEquals(4, manager.getAllPeople().size());
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllMembers().add(m1));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllActivities().clear());
    }

    @Test
    @DisplayName("demoteToRegular converts VIP back to Regular keeping ID and enrollments")
    void demoteToRegularPreservesState() throws ClubException {
        manager.enrollMemberInActivity(m1.getId(), yoga.getId());
        VipMember vip = manager.upgradeToVip(m1.getId(), 20.0);
        assertTrue(vip.isEnrolledIn(yoga.getId()));

        Member regular = manager.demoteToRegular(m1.getId());
        assertEquals(m1.getId(), regular.getId());
        assertFalse(regular instanceof VipMember);
        assertEquals("Regular", regular.getTier());
        assertEquals(0.0, regular.getDiscountRate());
        assertTrue(regular.isEnrolledIn(yoga.getId()));

        assertThrows(ClubException.class, () -> manager.demoteToRegular(m1.getId()));
        assertThrows(EntityNotFoundException.class, () -> manager.demoteToRegular("MEM-404"));

        // Can re-upgrade afterwards
        VipMember reUpgraded = manager.upgradeToVip(m1.getId(), 30.0);
        assertEquals(30.0, reUpgraded.getDiscountRate());
        assertTrue(reUpgraded.isEnrolledIn(yoga.getId()));
    }

    @Test
    @DisplayName("nextMemberId skips manually registered IDs to prevent collisions")
    void nextMemberIdSkipsCollisions() throws ClubException {
        SportsClubManager fresh = new SportsClubManager();
        fresh.addMember(new Member("MEM-001", "Manual", "manual@club.edu", "0100-000"));
        assertEquals("MEM-002", fresh.nextMemberId());
    }

    @Test
    @DisplayName("loadSampleData populates a valid conflict-free dataset")
    void loadsSampleDataCleanly() {
        manager.loadSampleData();
        assertEquals(5, manager.getAllMembers().size());
        assertEquals(3, manager.getAllCoaches().size());
        assertEquals(6, manager.getAllActivities().size());
        assertEquals(4, manager.getAllSchedules().size());
        assertEquals(4, manager.getAllPayments().size());
        assertTrue(manager.getTotalRevenue() > 0.0);
        assertTrue(manager.getTotalRefunded() > 0.0);
    }
}
