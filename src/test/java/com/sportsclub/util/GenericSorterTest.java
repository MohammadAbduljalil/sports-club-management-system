package com.sportsclub.util;

import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.AquaticActivity;
import com.sportsclub.model.activity.FitnessClassActivity;
import com.sportsclub.model.activity.IndividualSportActivity;
import com.sportsclub.model.activity.SkillLevel;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.activity.TeamSportActivity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericSorterTest {

    private List<SportsActivity> buildSampleActivities() throws InvalidInputException {
        return new ArrayList<>(List.of(
                new AquaticActivity("ACT-001", "Heated Swim", "Pool lap class", 50.0, 10,
                        2.0, true, "LG-1", LocalDate.now().plusMonths(6), 20.0), // $70
                new FitnessClassActivity("ACT-002", "Yoga Flow", "Calm yoga", 25.0, 20,
                        "Studio A", "Low", 45, 30.0), // $25
                new TeamSportActivity("ACT-003", "Basketball", "Indoor game", 30.0, 12,
                        5, "Indoor", false), // $30
                new TeamSportActivity("ACT-004", "Football", "Turf match", 30.0, 14,
                        7, "Turf", true), // $45
                new IndividualSportActivity("ACT-005", "Archery", "Target practice", 25.0, 8,
                        SkillLevel.BEGINNER, false, 0.0) // $25
        ));
    }

    @Test
    @DisplayName("Sorts List<SportsActivity> in natural Comparable order (fee asc, then name ignore-case)")
    void sortsActivitiesListNaturally() throws InvalidInputException {
        List<SportsActivity> list = buildSampleActivities();
        GenericSorter.sort(list);

        assertTrue(GenericSorter.isSorted(list));
        assertEquals(List.of("ACT-005", "ACT-002", "ACT-003", "ACT-004", "ACT-001"),
                list.stream().map(SportsActivity::getActivityId).toList());
    }

    @Test
    @DisplayName("Sorts SportsActivity[] array in place")
    void sortsActivitiesArrayInPlace() throws InvalidInputException {
        SportsActivity[] array = buildSampleActivities().toArray(new SportsActivity[0]);
        GenericSorter.sort(array);

        assertEquals("ACT-005", array[0].getActivityId());
        assertEquals("ACT-002", array[1].getActivityId());
        assertEquals("ACT-003", array[2].getActivityId());
        assertEquals("ACT-004", array[3].getActivityId());
        assertEquals("ACT-001", array[4].getActivityId());
    }

    @Test
    @DisplayName("Works generically with Integer arrays and String lists")
    void worksWithStandardComparableTypes() {
        Integer[] numbers = {42, -5, 17, 0, 17, 3};
        GenericSorter.sort(numbers);
        assertEquals(List.of(-5, 0, 3, 17, 17, 42), Arrays.asList(numbers));

        List<String> words = new ArrayList<>(List.of("zeta", "alpha", "mango", "beta"));
        GenericSorter.sort(words);
        assertEquals(List.of("alpha", "beta", "mango", "zeta"), words);
    }

    @Test
    @DisplayName("Sorts List<SportsActivity> with custom Comparator (fee desc, then name)")
    void sortsWithCustomComparator() throws InvalidInputException {
        List<SportsActivity> list = buildSampleActivities();
        GenericSorter.sort(list, Comparator.comparingDouble(SportsActivity::calculateSessionFee).reversed()
                .thenComparing(SportsActivity::getName, String.CASE_INSENSITIVE_ORDER));

        assertEquals(List.of("ACT-001", "ACT-004", "ACT-003", "ACT-005", "ACT-002"),
                list.stream().map(SportsActivity::getActivityId).toList());
    }

    @Test
    @DisplayName("Handles custom Comparator stability when comparing equal keys")
    void preservesOrderForEqualComparatorKeys() throws InvalidInputException {
        List<SportsActivity> list = buildSampleActivities(); // Archery ($25) after Yoga ($25)
        GenericSorter.sort(list, Comparator.comparingDouble(SportsActivity::calculateSessionFee));

        assertEquals("ACT-002", list.get(0).getActivityId());
        assertEquals("ACT-005", list.get(1).getActivityId());
    }

    @Test
    @DisplayName("Handles empty and single-element lists and arrays")
    void handlesEmptyAndSingleElementCollections() {
        List<Integer> emptyList = new ArrayList<>();
        GenericSorter.sort(emptyList);
        assertTrue(emptyList.isEmpty());
        assertTrue(GenericSorter.isSorted(emptyList));

        List<String> singleList = new ArrayList<>(Collections.singletonList("solo"));
        GenericSorter.sort(singleList);
        assertEquals(List.of("solo"), singleList);

        Integer[] emptyArray = new Integer[0];
        GenericSorter.sort(emptyArray);
        assertEquals(0, emptyArray.length);

        Integer[] singleArray = {99};
        GenericSorter.sort(singleArray);
        assertEquals(99, singleArray[0]);
    }

    @Test
    @DisplayName("Handles already-sorted and reverse-sorted lists")
    void handlesAlreadyAndReverseSorted() {
        List<Integer> sorted = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        assertTrue(GenericSorter.isSorted(sorted));
        GenericSorter.sort(sorted);
        assertEquals(List.of(1, 2, 3, 4, 5), sorted);

        List<Integer> reverse = new ArrayList<>(List.of(5, 4, 3, 2, 1));
        assertFalse(GenericSorter.isSorted(reverse));
        GenericSorter.sort(reverse);
        assertTrue(GenericSorter.isSorted(reverse));
        assertEquals(List.of(1, 2, 3, 4, 5), reverse);
    }

    @Test
    @DisplayName("Tie-breaks identical fees and names by activity ID")
    void tieBreaksByActivityId() throws InvalidInputException {
        SportsActivity a1 = new TeamSportActivity("ACT-010", "Scrimmage", "Desc", 20.0, 10, 5, "Court", false);
        SportsActivity a2 = new TeamSportActivity("ACT-002", "Scrimmage", "Desc", 20.0, 10, 5, "Court", false);
        List<SportsActivity> list = new ArrayList<>(List.of(a1, a2));

        GenericSorter.sort(list);
        assertEquals("ACT-002", list.get(0).getActivityId());
        assertEquals("ACT-010", list.get(1).getActivityId());
    }

    @Test
    @DisplayName("Rejects null list, null array, null comparator, and null elements")
    void rejectsNullArgumentsAndElements() {
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort((List<Integer>) null));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort((Integer[]) null));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort(new ArrayList<Integer>(), null));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.isSorted(null));

        List<String> listWithNull = new ArrayList<>(Arrays.asList("a", null, "b"));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort(listWithNull));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.isSorted(listWithNull));

        String[] arrayWithNull = {"a", null, "c"};
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort(arrayWithNull));
    }
}
