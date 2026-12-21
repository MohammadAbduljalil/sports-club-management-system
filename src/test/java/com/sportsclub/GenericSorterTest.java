package com.sportsclub;

import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.SwimmingActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.service.GenericSorter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericSorterTest {

    private List<SportsActivity> sampleActivities() {
        return new ArrayList<>(List.of(
                new SwimmingActivity("ACT-1", "Heated Swim", 50.0, 10, 2.0, true, 20.0), // $62
                new FitnessClass("ACT-2", "Yoga", 25.0, 20, "Studio A", 45, 30.0),        // $25
                new TeamSport("ACT-3", "Football", 30.0, 14, 7, true),                    // $45
                new TeamSport("ACT-4", "Basketball", 25.0, 10, 5, false)                  // $25
        ));
    }

    @Test
    @DisplayName("Sorts List<SportsActivity> naturally (fee asc, then name)")
    void sortsActivitiesNaturally() {
        List<SportsActivity> list = sampleActivities();
        GenericSorter.sort(list);

        assertEquals(List.of("ACT-4", "ACT-2", "ACT-3", "ACT-1"),
                list.stream().map(SportsActivity::getId).toList());
    }

    @Test
    @DisplayName("Sorts SportsActivity[] array in place")
    void sortsActivitiesArray() {
        SportsActivity[] arr = sampleActivities().toArray(new SportsActivity[0]);
        GenericSorter.sort(arr);

        assertEquals("ACT-4", arr[0].getId());
        assertEquals("ACT-2", arr[1].getId());
        assertEquals("ACT-3", arr[2].getId());
        assertEquals("ACT-1", arr[3].getId());
    }

    @Test
    @DisplayName("Sorts Integer[] and List<String> generically")
    void sortsStandardComparableTypes() {
        Integer[] nums = {10, -3, 7, 7, 0};
        GenericSorter.sort(nums);
        assertEquals(List.of(-3, 0, 7, 7, 10), Arrays.asList(nums));

        List<String> words = new ArrayList<>(List.of("pear", "apple", "mango"));
        GenericSorter.sort(words);
        assertEquals(List.of("apple", "mango", "pear"), words);
    }

    @Test
    @DisplayName("Sorts using a custom Comparator (fee desc)")
    void sortsWithCustomComparator() {
        List<SportsActivity> list = sampleActivities();
        GenericSorter.sort(list, Comparator.comparingDouble(SportsActivity::calculateSessionFee).reversed());

        assertEquals("ACT-1", list.get(0).getId());
        assertEquals("ACT-3", list.get(1).getId());
    }

    @Test
    @DisplayName("Preserves relative order of equal keys (stable merge sort)")
    void preservesStability() {
        List<SportsActivity> list = sampleActivities(); // Yoga ($25) before Basketball ($25)
        GenericSorter.sort(list, Comparator.comparingDouble(SportsActivity::calculateSessionFee));

        assertEquals("ACT-2", list.get(0).getId());
        assertEquals("ACT-4", list.get(1).getId());
    }

    @Test
    @DisplayName("Handles empty and single-element collections")
    void handlesEmptyAndSingleElement() {
        List<Integer> empty = new ArrayList<>();
        GenericSorter.sort(empty);
        assertTrue(empty.isEmpty());

        List<String> single = new ArrayList<>(List.of("one"));
        GenericSorter.sort(single);
        assertEquals(List.of("one"), single);

        Integer[] singleArr = {5};
        GenericSorter.sort(singleArr);
        assertEquals(5, singleArr[0]);
    }

    @Test
    @DisplayName("Handles reverse-sorted lists")
    void handlesReverseSorted() {
        List<Integer> rev = new ArrayList<>(List.of(5, 4, 3, 2, 1));
        GenericSorter.sort(rev);
        assertEquals(List.of(1, 2, 3, 4, 5), rev);
    }

    @Test
    @DisplayName("Rejects null list, null array, null comparator, and null elements")
    void rejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort((List<Integer>) null));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort((Integer[]) null));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort(new ArrayList<Integer>(), null));

        List<String> withNull = new ArrayList<>(Arrays.asList("a", null, "b"));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort(withNull));
        assertThrows(IllegalArgumentException.class, () -> GenericSorter.sort(new String[]{"a", null}));
    }
}
