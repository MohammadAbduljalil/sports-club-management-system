package com.sportsclub;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.ClubException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.Discountable;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.Member;
import com.sportsclub.model.Payment;
import com.sportsclub.model.Person;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.SwimmingActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VipMember;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelHierarchyTest {

    @Test
    @DisplayName("Polymorphic Person list returns correct roles and details")
    void personPolymorphism() {
        Member regular = new Member("MEM-1", "Ali", "ALI@club.edu", "0100-111");
        VipMember vip = new VipMember("MEM-2", "Sara", "sara@club.edu", "0100-222", 20.0);
        Coach coach = new Coach("COA-1", "Tarek", "tarek@club.edu", "0111-333", "Football", 45.0);

        List<Person> people = List.of(regular, vip, coach);
        assertEquals("Member", people.get(0).getRole());
        assertEquals("VIP Member", people.get(1).getRole());
        assertEquals("Coach", people.get(2).getRole());
        assertEquals("ali@club.edu", regular.getEmail());
        assertInstanceOf(Member.class, vip);
        assertTrue(vip.getDetails().contains("20.0%"));
    }

    @Test
    @DisplayName("VipMember enforces discount bounds (5-50%)")
    void vipMemberDiscountBounds() {
        assertThrows(IllegalArgumentException.class, () -> new VipMember("M-1", "Low", "a@b.com", "123", 4.9));
        assertThrows(IllegalArgumentException.class, () -> new VipMember("M-2", "High", "a@b.com", "123", 50.1));
    }

    @Test
    @DisplayName("Person and Coach validate blank names, emails, and positive rate")
    void personAndCoachValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Member("M-1", "  ", "a@b.com", "123"));
        assertThrows(IllegalArgumentException.class, () -> new Member("M-1", "Ali", "invalid-email", "123"));
        assertThrows(IllegalArgumentException.class, () -> new Coach("C-1", "Bob", "b@c.com", "123", "Swim", 0.0));
    }

    @Test
    @DisplayName("TeamSport calculates referee fee and validates team size")
    void teamSportFeeAndValidation() {
        TeamSport withRef = new TeamSport("A-1", "Football", 40.0, 14, 7, true);
        TeamSport noRef = new TeamSport("A-2", "Basketball", 30.0, 10, 5, false);

        assertEquals(55.0, withRef.calculateSessionFee());
        assertEquals(30.0, noRef.calculateSessionFee());
        assertEquals("Team Sport", withRef.getCategory());
        assertFalse(withRef instanceof Discountable);
        assertThrows(IllegalArgumentException.class, () -> new TeamSport("A-3", "Bad", 20.0, 4, 1, false));
    }

    @Test
    @DisplayName("FitnessClass calculates extended surcharge and Discountable fee")
    void fitnessClassBehavior() {
        FitnessClass regular = new FitnessClass("A-1", "Yoga", 25.0, 20, "Studio A", 60, 30.0);
        FitnessClass extended = new FitnessClass("A-2", "HIIT", 28.0, 16, "Studio B", 75, 25.0);

        assertEquals(25.0, regular.calculateSessionFee());
        assertEquals(38.0, extended.calculateSessionFee());
        assertEquals(28.5, extended.calculateDiscountedFee(25.0));
        assertThrows(IllegalArgumentException.class, () -> extended.calculateDiscountedFee(26.0));
        assertThrows(IllegalArgumentException.class, () -> extended.calculateDiscountedFee(-1.0));
    }

    @Test
    @DisplayName("SwimmingActivity calculates heated pool fee and Discountable fee")
    void swimmingActivityBehavior() {
        SwimmingActivity heated = new SwimmingActivity("A-1", "Heated Swim", 50.0, 12, 2.0, true, 20.0);
        SwimmingActivity cold = new SwimmingActivity("A-2", "Lap Swim", 50.0, 12, 2.5, false, 10.0);

        assertEquals(62.0, heated.calculateSessionFee());
        assertEquals(50.0, cold.calculateSessionFee());
        assertEquals(49.6, heated.calculateDiscountedFee(20.0));
        assertThrows(IllegalArgumentException.class, () -> new SwimmingActivity("A-3", "Bad", 30.0, 10, 0.2, false, 10.0));
    }

    @Test
    @DisplayName("SportsActivity enrollment enforces capacity, duplicates, and immutability")
    void activityEnrollmentBoundaries() throws ClubException {
        SportsActivity a = new TeamSport("A-1", "Volleyball", 25.0, 2, 2, false);
        a.enrollMember("M-1");
        assertEquals(1, a.getAvailableSpots());
        assertThrows(ClubException.class, () -> a.enrollMember("M-1"));

        a.enrollMember("M-2");
        assertTrue(a.isFull());
        assertThrows(ActivityFullException.class, () -> a.enrollMember("M-3"));
        assertThrows(UnsupportedOperationException.class, () -> a.getEnrolledMemberIds().add("M-9"));

        assertTrue(a.unenrollMember("M-1"));
        assertFalse(a.isFull());
    }

    @Test
    @DisplayName("SportsActivity compareTo sorts by fee, then name, and rejects null")
    void activityCompareTo() {
        SportsActivity cheap = new FitnessClass("A-1", "Yoga", 20.0, 10, "A", 45, 10.0);
        SportsActivity expensive = new TeamSport("A-2", "Football", 40.0, 10, 7, true);
        assertTrue(cheap.compareTo(expensive) < 0);
        assertTrue(expensive.compareTo(cheap) > 0);
        assertThrows(NullPointerException.class, () -> cheap.compareTo(null));
    }

    @Test
    @DisplayName("Schedule detects overlaps correctly and ignores adjacent or different-day slots")
    void scheduleOverlapMatrix() {
        TeamSport football = new TeamSport("A-1", "Football", 40.0, 14, 7, true);
        Coach coach = new Coach("C-1", "Tarek", "t@club.edu", "123", "Football", 45.0);

        Schedule base = new Schedule("S-1", football, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Main Field");
        Schedule exact = new Schedule("S-2", football, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Field B");
        Schedule partial = new Schedule("S-3", football, coach, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(12, 0), "Field B");
        Schedule contained = new Schedule("S-4", football, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 30), LocalTime.of(10, 30), "Field B");
        Schedule adjacent = new Schedule("S-5", football, coach, DayOfWeek.MONDAY,
                LocalTime.of(11, 0), LocalTime.of(12, 0), "Main Field");
        Schedule otherDay = new Schedule("S-6", football, coach, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Main Field");

        assertTrue(base.overlapsWith(exact));
        assertTrue(base.overlapsWith(partial));
        assertTrue(base.overlapsWith(contained));
        assertFalse(base.overlapsWith(adjacent));
        assertFalse(base.overlapsWith(otherDay));
        assertFalse(base.overlapsWith(null));
        assertEquals("09:00 - 11:00", base.getTimeRange());
    }

    @Test
    @DisplayName("Schedule rejects invalid start/end times")
    void scheduleRejectsInvalidTime() {
        TeamSport football = new TeamSport("A-1", "Football", 40.0, 14, 7, true);
        Coach coach = new Coach("C-1", "Tarek", "t@club.edu", "123", "Football", 45.0);

        assertThrows(IllegalArgumentException.class, () -> new Schedule("S-1", football, coach,
                DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(10, 0), "Field"));
        assertThrows(IllegalArgumentException.class, () -> new Schedule("S-2", football, coach,
                DayOfWeek.MONDAY, LocalTime.of(12, 0), LocalTime.of(10, 0), "Field"));
    }

    @Test
    @DisplayName("Payment calculates net amount, generates receipt, and guards double refund")
    void paymentBehaviorAndRefund() throws ClubException {
        Member member = new Member("M-1", "Omar", "omar@club.edu", "0100-555");
        Payment payment = new Payment("P-1", member, null, Payment.Method.CARD, 80.0, 25.0, "VIP fee");

        assertEquals(60.0, payment.calculateNetAmount());
        assertEquals("PAID", payment.getStatus());
        assertTrue(payment.getReceipt().contains("$60.00"));
        assertTrue(payment.getReceipt().contains("CARD"));

        payment.refund();
        assertTrue(payment.isRefunded());
        assertEquals("REFUNDED", payment.getStatus());
        assertThrows(ClubException.class, payment::refund);
    }

    @Test
    @DisplayName("Payment rejects non-positive amounts and out-of-range discounts")
    void paymentValidation() {
        Member member = new Member("M-1", "Omar", "omar@club.edu", "0100-555");
        assertThrows(IllegalArgumentException.class,
                () -> new Payment("P-1", member, null, Payment.Method.CASH, 0.0, 0.0, "Bad"));
        assertThrows(IllegalArgumentException.class,
                () -> new Payment("P-2", member, null, Payment.Method.CASH, 50.0, 101.0, "Bad"));
    }
}
