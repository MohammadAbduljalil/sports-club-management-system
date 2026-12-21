package com.sportsclub.model;

import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.person.Person;
import com.sportsclub.model.person.VipMember;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonHierarchyTest {

    @Test
    @DisplayName("Polymorphic List<Person> dispatches getRole() and getSummary() properly")
    void polymorphicPersonDispatch() throws InvalidInputException {
        Member regular = new Member("MEM-001", "Ali", "ali@club.edu", "+201001112233");
        VipMember vip = new VipMember("MEM-002", "Sara", "sara@club.edu", "+201001112244",
                LocalDate.now(), 120.0, 20.0, 4, true);
        Coach coach = new Coach("COA-001", "Mona", "mona@club.edu", "+201112223344",
                LocalDate.now(), "Aquatics", 8, 50.0, "CERT-1", LocalDate.now().plusYears(1));

        List<Person> people = List.of(regular, vip, coach);
        assertEquals("Regular Member", people.get(0).getRole());
        assertEquals("VIP Member", people.get(1).getRole());
        assertEquals("Coach", people.get(2).getRole());

        assertTrue(people.get(0).getSummary().contains("Regular Member"));
        assertTrue(people.get(1).getSummary().contains("PT Sessions Remaining: 4"));
        assertTrue(people.get(2).getSummary().contains("Aquatics"));
    }

    @Test
    @DisplayName("Member convenience constructor, setters, equality, and unmodifiable enrollment set")
    void memberBehaviorAndEncapsulation() throws InvalidInputException {
        Member m1 = new Member("MEM-001", "Omar", "OMAR@club.edu", "+20-100-555-0101");
        Member m1SameId = new Member("MEM-001", "Omar Duplicate", "other@club.edu", "+20-100-555-0199");
        Member m2 = new Member("MEM-002", "Nour", "nour@club.edu", "+20-100-555-0102");

        assertEquals(Member.DEFAULT_MONTHLY_FEE, m1.getMonthlyMembershipFee());
        assertEquals("omar@club.edu", m1.getEmail());
        assertEquals("Regular", m1.getMembershipTier());
        assertEquals(0.0, m1.getEffectiveDiscountPercent());
        assertTrue(m1.isActive());

        assertEquals(m1, m1SameId);
        assertEquals(m1.hashCode(), m1SameId.hashCode());
        assertNotEquals(m1, m2);

        assertTrue(m1.addEnrolledActivity("ACT-001"));
        assertFalse(m1.addEnrolledActivity("ACT-001"));
        assertTrue(m1.isEnrolledIn("ACT-001"));
        assertEquals(1, m1.getEnrolledActivityCount());

        assertThrows(UnsupportedOperationException.class, () -> m1.getEnrolledActivityIds().add("ACT-999"));

        assertTrue(m1.removeEnrolledActivity("ACT-001"));
        assertFalse(m1.removeEnrolledActivity("ACT-001"));
        assertEquals(0, m1.getEnrolledActivityCount());

        assertThrows(InvalidInputException.class, () -> m1.setMonthlyMembershipFee(-10.0));
        assertThrows(InvalidInputException.class, () -> m1.setEmail("bad-email"));
    }

    @Test
    @DisplayName("VipMember extends Member, implements Discountable, and tracks PT sessions")
    void vipMemberDiscountAndPtSessions() throws ClubException {
        VipMember vip = new VipMember("MEM-010", "Karim", "karim@club.edu", "+201009998877",
                LocalDate.now(), 100.0, 25.0, 1, true);

        assertInstanceOf(Member.class, vip);
        assertInstanceOf(Discountable.class, vip);
        assertTrue(vip.isDiscountEligible());
        assertEquals(25.0, vip.getMaxDiscountPercent());
        assertEquals(25.0, vip.getEffectiveDiscountPercent());
        assertEquals("VIP", vip.getMembershipTier());
        assertTrue(vip.hasLoungeAccess());

        assertEquals(100.0, vip.calculateDiscountedFee(0.0));
        assertEquals(75.0, vip.calculateDiscountedFee(25.0));
        assertThrows(InvalidInputException.class, () -> vip.calculateDiscountedFee(25.1));
        assertThrows(InvalidInputException.class, () -> vip.calculateDiscountedFee(-1.0));

        vip.bookPersonalTrainerSession();
        assertEquals(0, vip.getPersonalTrainerSessionsRemaining());
        assertThrows(ClubException.class, vip::bookPersonalTrainerSession);

        vip.addPersonalTrainerSessions(3);
        assertEquals(3, vip.getPersonalTrainerSessionsRemaining());
        assertThrows(InvalidInputException.class, () -> vip.addPersonalTrainerSessions(0));
    }

    @Test
    @DisplayName("VipMember rejects out-of-range discount percentage")
    void vipMemberRejectsInvalidDiscountBounds() {
        assertThrows(InvalidInputException.class, () -> new VipMember(
                "MEM-011", "Low", "low@club.edu", "+201001112233",
                LocalDate.now(), 100.0, 4.9, 2, false));
        assertThrows(InvalidInputException.class, () -> new VipMember(
                "MEM-012", "High", "high@club.edu", "+201001112233",
                LocalDate.now(), 100.0, 50.1, 2, true));
    }

    @Test
    @DisplayName("Coach implements Certifiable and detects valid vs expired certifications")
    void coachCertificationValidity() throws InvalidInputException {
        Coach validCoach = new Coach("COA-001", "Tarek", "tarek@club.edu", "+201114445566",
                LocalDate.now(), "Football", 10, 45.0, "CERT-VALID", LocalDate.now());
        Coach expiredCoach = new Coach("COA-002", "Hadi", "hadi@club.edu", "+201114445577",
                LocalDate.now(), "Swimming", 5, 40.0, "CERT-EXP", LocalDate.now().minusDays(1));

        assertInstanceOf(Certifiable.class, validCoach);
        assertTrue(validCoach.isCertificationValid());
        assertFalse(expiredCoach.isCertificationValid());
        assertTrue(validCoach.getSafetyRequirements().contains("Football"));
    }

    @Test
    @DisplayName("Coach rejects negative experience and non-positive hourly rate")
    void coachValidation() {
        assertThrows(InvalidInputException.class, () -> new Coach(
                "COA-003", "Bad", "bad@club.edu", "+201114445588",
                LocalDate.now(), "Tennis", -1, 40.0, "C-1", LocalDate.now().plusDays(10)));
        assertThrows(InvalidInputException.class, () -> new Coach(
                "COA-004", "Bad", "bad2@club.edu", "+201114445588",
                LocalDate.now(), "Tennis", 2, 0.0, "C-2", LocalDate.now().plusDays(10)));
    }
}
