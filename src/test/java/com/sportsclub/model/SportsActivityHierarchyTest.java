package com.sportsclub.model;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.AlreadyEnrolledException;
import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.AquaticActivity;
import com.sportsclub.model.activity.FitnessClassActivity;
import com.sportsclub.model.activity.IndividualSportActivity;
import com.sportsclub.model.activity.SkillLevel;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.activity.TeamSportActivity;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.interfaces.Discountable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SportsActivityHierarchyTest {

    @Test
    @DisplayName("TeamSportActivity computes referee surcharge and validates team size")
    void teamSportFeeAndValidation() throws InvalidInputException {
        TeamSportActivity withRef = new TeamSportActivity(
                "ACT-1", "Football", "7-a-side", 40.0, 14, 7, "Turf", true);
        TeamSportActivity noRef = new TeamSportActivity(
                "ACT-2", "Basketball", "Pickup", 30.0, 10, 5, "Indoor", false);

        assertEquals(55.0, withRef.calculateSessionFee());
        assertEquals(30.0, noRef.calculateSessionFee());
        assertEquals("Team Sport", withRef.getActivityCategory());
        assertTrue(withRef.getActivityDetails().contains("Artificial") || withRef.getActivityDetails().contains("Turf"));
        assertThrows(InvalidInputException.class, () -> new TeamSportActivity(
                "ACT-3", "Bad Team", "Invalid", 20.0, 10, 1, "Grass", false));
    }

    @Test
    @DisplayName("IndividualSportActivity computes equipment rental fee only when provided")
    void individualSportBehavior() throws InvalidInputException {
        IndividualSportActivity provided = new IndividualSportActivity(
                "ACT-3", "Tennis", "Drills", 40.0, 8, SkillLevel.ADVANCED, true, 12.5);
        IndividualSportActivity ownGear = new IndividualSportActivity(
                "ACT-4", "Squash", "Solo court", 35.0, 4, SkillLevel.INTERMEDIATE, false, 99.0);

        assertEquals(52.5, provided.calculateSessionFee());
        assertEquals(35.0, ownGear.calculateSessionFee());
        assertEquals(0.0, ownGear.getEquipmentRentalFee());
        assertEquals("Individual Sport", provided.getActivityCategory());
        assertEquals("Advanced", provided.getSkillLevel().getDisplayName());

        provided.setEquipmentProvided(false);
        assertEquals(40.0, provided.calculateSessionFee());
        assertEquals(0.0, provided.getEquipmentRentalFee());
    }

    @Test
    @DisplayName("AquaticActivity implements Certifiable & Discountable with safety/heated surcharges")
    void aquaticActivityBehavior() throws InvalidInputException {
        AquaticActivity heated = new AquaticActivity(
                "ACT-5", "Heated Swim", "Warm pool", 50.0, 12,
                2.0, true, "LG-1", LocalDate.now().plusDays(30), 20.0);
        AquaticActivity unheatedExpired = new AquaticActivity(
                "ACT-6", "Cold Swim", "Lap pool", 50.0, 12,
                2.5, false, "LG-2", LocalDate.now().minusDays(2), 0.0);

        assertInstanceOf(Certifiable.class, heated);
        assertInstanceOf(Discountable.class, heated);
        assertEquals(70.0, heated.calculateSessionFee());
        assertEquals(58.0, unheatedExpired.calculateSessionFee());
        assertEquals("Aquatic", heated.getActivityCategory());

        assertTrue(heated.isCertificationValid());
        assertFalse(unheatedExpired.isCertificationValid());

        assertTrue(heated.isDiscountEligible());
        assertFalse(unheatedExpired.isDiscountEligible());
        assertEquals(56.0, heated.calculateDiscountedFee(20.0));
        assertThrows(InvalidInputException.class, () -> heated.calculateDiscountedFee(20.1));
        assertThrows(InvalidInputException.class, () -> heated.calculateDiscountedFee(-5.0));
    }

    @Test
    @DisplayName("FitnessClassActivity applies extended duration surcharge (>60 min) and validates intensity")
    void fitnessClassBehavior() throws InvalidInputException {
        FitnessClassActivity standard = new FitnessClassActivity(
                "ACT-7", "Yoga", "Morning", 25.0, 20, "Studio A", "low", 60, 30.0);
        FitnessClassActivity extended = new FitnessClassActivity(
                "ACT-8", "HIIT", "Bootcamp", 28.0, 18, "Studio B", "HIGH", 75, 25.0);

        assertEquals("Low", standard.getIntensityLevel());
        assertEquals("High", extended.getIntensityLevel());
        assertEquals(25.0, standard.calculateSessionFee());
        assertEquals(38.0, extended.calculateSessionFee());
        assertEquals(28.5, extended.calculateDiscountedFee(25.0));
        assertEquals("Fitness Class", standard.getActivityCategory());

        assertThrows(InvalidInputException.class, () -> new FitnessClassActivity(
                "ACT-9", "Bad", "Bad intensity", 20.0, 10, "Studio C", "Extreme", 45, 10.0));
        assertThrows(InvalidInputException.class, () -> new FitnessClassActivity(
                "ACT-10", "Bad", "Too short", 20.0, 10, "Studio C", "Low", 10, 10.0));
    }

    @Test
    @DisplayName("SportsActivity enrollment enforces capacity, duplicates, immutability, and shrinking guard")
    void enrollmentBoundariesAndInvariants() throws ClubException {
        SportsActivity activity = new TeamSportActivity(
                "ACT-20", "Volleyball", "Court match", 25.0, 2, 2, "Sand", false);

        activity.enrollMember("MEM-001");
        assertEquals(1, activity.getEnrolledCount());
        assertEquals(1, activity.getAvailableSpots());
        assertFalse(activity.isFull());

        assertThrows(AlreadyEnrolledException.class, () -> activity.enrollMember("MEM-001"));

        activity.enrollMember("MEM-002");
        assertTrue(activity.isFull());
        assertEquals(0, activity.getAvailableSpots());
        assertThrows(ActivityFullException.class, () -> activity.enrollMember("MEM-003"));

        assertThrows(InvalidInputException.class, () -> activity.setMaxCapacity(1));
        assertThrows(UnsupportedOperationException.class, () -> activity.getEnrolledMemberIds().add("MEM-999"));

        assertTrue(activity.unenrollMember("MEM-001"));
        assertFalse(activity.isFull());
        assertEquals(1, activity.getAvailableSpots());
        activity.setMaxCapacity(1);
        assertEquals(1, activity.getMaxCapacity());
    }

    @Test
    @DisplayName("compareTo orders by session fee, name, then ID, and rejects null")
    void compareToBehavior() throws InvalidInputException {
        SportsActivity cheap = new FitnessClassActivity("ACT-1", "Yoga", "D", 20.0, 10, "A", "Low", 45, 10.0);
        SportsActivity pricey = new TeamSportActivity("ACT-2", "Football", "D", 40.0, 10, 5, "Turf", true);

        assertTrue(cheap.compareTo(pricey) < 0);
        assertTrue(pricey.compareTo(cheap) > 0);
        assertThrows(NullPointerException.class, () -> cheap.compareTo(null));
    }
}
