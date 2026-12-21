package com.sportsclub.service;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.DuplicateEntityException;
import com.sportsclub.exception.EntityNotFoundException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.ScheduleConflictException;
import com.sportsclub.model.activity.AquaticActivity;
import com.sportsclub.model.activity.FitnessClassActivity;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.activity.TeamSportActivity;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.payment.CashPayment;
import com.sportsclub.model.payment.Payment;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.person.VipMember;
import com.sportsclub.model.schedule.Schedule;
import com.sportsclub.util.IdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SportsClubManagerTest {

    private SportsClubManager manager;
    private Member m1;
    private Member m2;
    private Coach c1;
    private Coach c2;
    private TeamSportActivity football;
    private AquaticActivity swimming;
    private FitnessClassActivity yoga;

    @BeforeEach
    void setUp() throws ClubException {
        IdGenerator.reset();
        manager = new SportsClubManager();

        m1 = new Member(IdGenerator.nextMemberId(), "Ali", "ali@club.edu", "+201001112233");
        m2 = new Member(IdGenerator.nextMemberId(), "Sara", "sara@club.edu", "+201001112244");
        manager.addMember(m1);
        manager.addMember(m2);

        c1 = new Coach(IdGenerator.nextCoachId(), "Tarek", "tarek@club.edu", "+201114445566",
                LocalDate.now(), "Team Sports", 8, 45.0, "CERT-1", LocalDate.now().plusYears(1));
        c2 = new Coach(IdGenerator.nextCoachId(), "Hana", "hana@club.edu", "+201114445577",
                LocalDate.now(), "Aquatics", 6, 50.0, "CERT-2", LocalDate.now().plusMonths(6));
        manager.addCoach(c1);
        manager.addCoach(c2);

        football = new TeamSportActivity(IdGenerator.nextActivityId(), "Football", "Turf", 40.0, 2, 2, "Turf", true); // $55
        swimming = new AquaticActivity(IdGenerator.nextActivityId(), "Swimming", "Heated", 50.0, 4,
                2.0, true, "LG-1", LocalDate.now().plusMonths(12), 20.0); // $70
        yoga = new FitnessClassActivity(IdGenerator.nextActivityId(), "Yoga", "Flow", 25.0, 10,
                "Studio A", "Low", 45, 30.0); // $25
        manager.addActivity(football);
        manager.addActivity(swimming);
        manager.addActivity(yoga);
    }

    @Test
    @DisplayName("Enforces unique IDs and case-insensitive emails for members and coaches")
    void enforcesUniquenessAndNotFound() throws ClubException {
        Member dupId = new Member(m1.getId(), "Clone", "clone@club.edu", "+201009998877");
        Member dupEmail = new Member("MEM-999", "Dup", "ALI@CLUB.EDU", "+201009998877");
        assertThrows(DuplicateEntityException.class, () -> manager.addMember(dupId));
        assertThrows(DuplicateEntityException.class, () -> manager.addMember(dupEmail));
        assertThrows(EntityNotFoundException.class, () -> manager.findMemberById("MEM-404"));

        Coach dupCoachEmail = new Coach("COA-999", "Dup Coach", "TAREK@club.edu", "+201114445599",
                LocalDate.now(), "Tennis", 4, 40.0, "C-9", LocalDate.now().plusYears(1));
        assertThrows(DuplicateEntityException.class, () -> manager.addCoach(dupCoachEmail));
        assertThrows(EntityNotFoundException.class, () -> manager.findCoachById("COA-404"));
    }

    @Test
    @DisplayName("upgradeMemberToVip preserves ID, active status, and existing enrollments")
    void upgradeMemberToVipPreservesState() throws ClubException {
        manager.enrollMemberInActivity(m1.getId(), yoga.getActivityId());
        VipMember vip = manager.upgradeMemberToVip(m1.getId(), 20.0, 5, true);

        assertEquals(m1.getId(), vip.getId());
        assertInstanceOf(VipMember.class, manager.findMemberById(m1.getId()));
        assertTrue(vip.isEnrolledIn(yoga.getActivityId()));
        assertEquals(20.0, vip.getVipDiscountPercent());
        assertEquals(5, vip.getPersonalTrainerSessionsRemaining());
        assertThrows(InvalidInputException.class, () -> manager.upgradeMemberToVip(m1.getId(), 25.0, 2, true));
    }

    @Test
    @DisplayName("Enrollment rejects inactive members and cleans up on unenroll and delete")
    void enrollmentAndCleanupIntegrity() throws ClubException {
        Schedule s1 = new Schedule("SCH-001", football, c1, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Main Field", 2);
        manager.addSchedule(s1);

        manager.enrollMemberInSchedule(m1.getId(), s1.getScheduleId());
        assertTrue(football.isMemberEnrolled(m1.getId()));
        assertTrue(m1.isEnrolledIn(football.getActivityId()));
        assertTrue(s1.isMemberRegistered(m1.getId()));

        // Unenrolling from activity removes member from its schedule too
        manager.unenrollMemberFromActivity(m1.getId(), football.getActivityId());
        assertFalse(football.isMemberEnrolled(m1.getId()));
        assertFalse(m1.isEnrolledIn(football.getActivityId()));
        assertFalse(s1.isMemberRegistered(m1.getId()));

        // Inactive member cannot enroll
        m2.setActive(false);
        assertThrows(ClubException.class, () -> manager.enrollMemberInActivity(m2.getId(), yoga.getActivityId()));
        assertThrows(ClubException.class, () -> manager.enrollMemberInSchedule(m2.getId(), s1.getScheduleId()));

        // Removing member cleans up activities & schedules
        manager.enrollMemberInSchedule(m1.getId(), s1.getScheduleId());
        manager.removeMember(m1.getId());
        assertFalse(football.isMemberEnrolled(m1.getId()));
        assertFalse(s1.isMemberRegistered(m1.getId()));
    }

    @Test
    @DisplayName("Blocks coach and facility schedule conflicts while allowing adjacent slots")
    void scheduleConflictRules() throws ClubException {
        Schedule s1 = new Schedule("SCH-001", football, c1, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(11, 30), "Main Field", 2);
        manager.addSchedule(s1);

        // Same coach overlapping time
        Schedule coachClash = new Schedule("SCH-002", yoga, c1, DayOfWeek.MONDAY,
                LocalTime.of(11, 0), LocalTime.of(12, 0), "Studio A", 5);
        assertThrows(ScheduleConflictException.class, () -> manager.addSchedule(coachClash));

        // Different coach, same facility (case-insensitive) overlapping time
        Schedule facilityClash = new Schedule("SCH-003", yoga, c2, DayOfWeek.MONDAY,
                LocalTime.of(10, 30), LocalTime.of(12, 0), "main field", 5);
        assertThrows(ScheduleConflictException.class, () -> manager.addSchedule(facilityClash));

        // Back-to-back adjacent slot succeeds
        Schedule adjacent = new Schedule("SCH-004", yoga, c1, DayOfWeek.MONDAY,
                LocalTime.of(11, 30), LocalTime.of(12, 30), "Main Field", 5);
        manager.addSchedule(adjacent);
        assertEquals(2, manager.getAllSchedules().size());
    }

    @Test
    @DisplayName("Rejects expired coach for Certifiable activity and guards coach/activity deletion")
    void certificationAndDeleteGuards() throws ClubException {
        Coach expiredCoach = new Coach(IdGenerator.nextCoachId(), "Expired", "exp@club.edu", "+201114445599",
                LocalDate.now(), "Aquatics", 4, 40.0, "CERT-OLD", LocalDate.now().minusDays(5));
        manager.addCoach(expiredCoach);

        Schedule badAquatic = new Schedule("SCH-010", swimming, expiredCoach, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Pool", 4);
        assertThrows(ClubException.class, () -> manager.addSchedule(badAquatic));

        Schedule valid = new Schedule("SCH-011", football, c1, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Field", 2);
        manager.addSchedule(valid);

        assertThrows(ClubException.class, () -> manager.removeCoach(c1.getId()));
        assertThrows(ClubException.class, () -> manager.removeActivity(football.getActivityId()));

        manager.removeSchedule(valid.getScheduleId());
        manager.removeCoach(c1.getId());
        manager.removeActivity(football.getActivityId());
        assertThrows(EntityNotFoundException.class, () -> manager.findCoachById(c1.getId()));
    }

    @Test
    @DisplayName("Rejects member overlapping schedule booking and keeps state atomic when activity is full")
    void memberConflictAndAtomicity() throws ClubException {
        Schedule s1 = new Schedule("SCH-001", football, c1, DayOfWeek.WEDNESDAY,
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Field A", 2);
        Schedule s2 = new Schedule("SCH-002", yoga, c2, DayOfWeek.WEDNESDAY,
                LocalTime.of(10, 30), LocalTime.of(11, 30), "Studio A", 5);
        manager.addSchedule(s1);
        manager.addSchedule(s2);

        manager.enrollMemberInSchedule(m1.getId(), s1.getScheduleId());
        assertThrows(ScheduleConflictException.class, () -> manager.enrollMemberInSchedule(m1.getId(), s2.getScheduleId()));
        assertFalse(s2.isMemberRegistered(m1.getId()));
        assertFalse(m1.isEnrolledIn(yoga.getActivityId()));

        // Fill football activity directly outside schedule; m2 cannot join schedule and must not be added
        Member m3 = new Member(IdGenerator.nextMemberId(), "Nour", "nour@club.edu", "+201001112255");
        manager.addMember(m3);
        manager.enrollMemberInActivity(m3.getId(), football.getActivityId()); // football now 2/2 full

        assertThrows(ActivityFullException.class, () -> manager.enrollMemberInSchedule(m2.getId(), s1.getScheduleId()));
        assertFalse(s1.isMemberRegistered(m2.getId()));
        assertFalse(m2.isEnrolledIn(football.getActivityId()));
    }

    @Test
    @DisplayName("Payments, refunds, revenue totals, and suggested discount work correctly")
    void paymentsRevenueAndSuggestedDiscount() throws ClubException {
        Payment p1 = new CashPayment(IdGenerator.nextPaymentId(), m1, swimming, 70.0, 20.0, "Swim", 60.0); // $56
        Payment p2 = new CashPayment(IdGenerator.nextPaymentId(), m2, yoga, 25.0, 0.0, "Yoga", 25.0); // $25

        manager.processAndRecordPayment(p1);
        manager.processAndRecordPayment(p2);
        assertEquals(81.0, manager.getTotalRevenue());
        assertEquals(0.0, manager.getTotalRefunded());

        assertThrows(DuplicateEntityException.class, () -> manager.processAndRecordPayment(p1));

        Member unregistered = new Member("MEM-999", "Ghost", "ghost@club.edu", "+201001119999");
        Payment ghostPayment = new CashPayment("PAY-999", unregistered, null, 50.0, 0.0, "Ghost", 50.0);
        assertThrows(EntityNotFoundException.class, () -> manager.processAndRecordPayment(ghostPayment));

        manager.refundPayment(p2.getPaymentId());
        assertEquals(56.0, manager.getTotalRevenue());
        assertEquals(25.0, manager.getTotalRefunded());
        assertEquals(1, manager.getPaymentsForMember(m1.getId()).size());

        VipMember vip = manager.upgradeMemberToVip(m1.getId(), 25.0, 5, true);
        assertEquals(25.0, manager.calculateSuggestedDiscount(vip, swimming)); // VIP 25 > aquatic 20
        assertEquals(30.0, manager.calculateSuggestedDiscount(vip, yoga)); // yoga 30 > VIP 25
        assertEquals(0.0, manager.calculateSuggestedDiscount(m2, football)); // neither discountable
    }

    @Test
    @DisplayName("Sorting, search, polymorphic collections, and defensive unmodifiable views")
    void sortingSearchAndPolymorphicCollections() throws ClubException {
        List<SportsActivity> sorted = manager.getSortedActivities();
        assertEquals(List.of(yoga, football, swimming), sorted);

        List<SportsActivity> desc = manager.getSortedActivities(
                Comparator.comparingDouble(SportsActivity::calculateSessionFee).reversed());
        assertEquals(List.of(swimming, football, yoga), desc);

        assertEquals(1, manager.searchActivities("swim", "Aquatic").size());
        assertEquals(0, manager.searchActivities("swim", "Team Sport").size());

        assertEquals(56.0, manager.applyPromotionalDiscount(swimming, 20.0));
        assertEquals(2, manager.getAllDiscountableActivities().size());
        assertEquals(4, manager.getAllPeople().size());

        List<Certifiable> certs = manager.getAllCertifiableEntities();
        assertEquals(3, certs.size()); // 2 coaches + 1 aquatic activity
        assertEquals(0, manager.getExpiredCertifications().size());

        assertThrows(UnsupportedOperationException.class, () -> manager.getAllMembers().add(m1));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllActivities().clear());
    }
}
