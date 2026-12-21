package com.sportsclub.model;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.AlreadyEnrolledException;
import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.activity.TeamSportActivity;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.schedule.Schedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleTest {

    private SportsActivity activity;
    private Coach coach;

    @BeforeEach
    void setUp() throws InvalidInputException {
        activity = new TeamSportActivity("ACT-001", "Football", "Match", 30.0, 4, 2, "Turf", true);
        coach = new Coach("COA-001", "Tarek", "tarek@club.edu", "+201114445566",
                LocalDate.now(), "Football", 8, 45.0, "CERT-1", LocalDate.now().plusYears(1));
    }

    @Test
    @DisplayName("Rejects invalid time ranges and maxParticipants exceeding activity capacity")
    void rejectsInvalidTimeAndCapacity() {
        assertThrows(InvalidInputException.class, () -> new Schedule(
                "SCH-1", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(10, 0), "Field A", 2));
        assertThrows(InvalidInputException.class, () -> new Schedule(
                "SCH-2", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(12, 0), LocalTime.of(10, 0), "Field A", 2));
        assertThrows(InvalidInputException.class, () -> new Schedule(
                "SCH-3", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Field A", 0));
        assertThrows(InvalidInputException.class, () -> new Schedule(
                "SCH-4", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Field A", 5));
    }

    @Test
    @DisplayName("Correctly detects overlapping, adjacent, different-day, and null schedules")
    void overlapDetectionMatrix() throws InvalidInputException {
        Schedule base = new Schedule("SCH-1", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Field A", 4);
        Schedule exactSame = new Schedule("SCH-2", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Field B", 4);
        Schedule partialOverlap = new Schedule("SCH-3", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(10, 30), LocalTime.of(12, 0), "Field B", 4);
        Schedule contained = new Schedule("SCH-4", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(9, 30), LocalTime.of(10, 30), "Field B", 4);
        Schedule adjacentAfter = new Schedule("SCH-5", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(11, 0), LocalTime.of(12, 0), "Field A", 4);
        Schedule adjacentBefore = new Schedule("SCH-6", activity, coach, DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(9, 0), "Field A", 4);
        Schedule otherDay = new Schedule("SCH-7", activity, coach, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), "Field A", 4);

        assertTrue(base.overlapsWith(exactSame));
        assertTrue(base.overlapsWith(partialOverlap));
        assertTrue(base.overlapsWith(contained));
        assertFalse(base.overlapsWith(adjacentAfter));
        assertFalse(base.overlapsWith(adjacentBefore));
        assertFalse(base.overlapsWith(otherDay));
        assertFalse(base.overlapsWith(null));
        assertEquals("09:00 - 11:00", base.getTimeRangeFormatted());
    }

    @Test
    @DisplayName("Member registration enforces duplicate check, capacity, and unregistration")
    void memberRegistrationLifecycle() throws ClubException {
        Schedule schedule = new Schedule("SCH-1", activity, coach, DayOfWeek.WEDNESDAY,
                LocalTime.of(18, 0), LocalTime.of(19, 30), "Main Field", 2);

        schedule.registerMember("MEM-001");
        assertTrue(schedule.isMemberRegistered("MEM-001"));
        assertEquals(1, schedule.getRegisteredCount());
        assertEquals(1, schedule.getAvailableSpots());

        assertThrows(AlreadyEnrolledException.class, () -> schedule.registerMember("MEM-001"));
        assertThrows(UnsupportedOperationException.class, () -> schedule.getRegisteredMemberIds().add("MEM-999"));

        schedule.registerMember("MEM-002");
        assertTrue(schedule.isFull());
        assertThrows(ActivityFullException.class, () -> schedule.registerMember("MEM-003"));

        assertTrue(schedule.unregisterMember("MEM-001"));
        assertFalse(schedule.isFull());
        assertEquals(1, schedule.getAvailableSpots());
    }
}
