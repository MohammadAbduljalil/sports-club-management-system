package com.sportsclub.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Generic stable Merge Sort utility satisfying the project requirement to sort
 * domain objects (such as SportsActivity instances) using a generic sort method.
 */
public final class GenericSorter {

    private GenericSorter() {
    }

    /**
     * Sorts a list in-place in ascending natural order using stable Merge Sort.
     */
    public static <E extends Comparable<? super E>> void sort(List<E> list) {
        validateList(list);
        sort(list, Comparator.naturalOrder());
    }

    /**
     * Sorts a list in-place according to the provided comparator using stable Merge Sort.
     */
    public static <E> void sort(List<E> list, Comparator<? super E> comparator) {
        validateList(list);
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null.");
        }
        int n = list.size();
        if (n <= 1) {
            return;
        }
        List<E> buffer = new ArrayList<>(list);
        mergeSortList(list, buffer, 0, n - 1, comparator);
    }

    /**
     * Sorts an array in-place in ascending natural order using stable Merge Sort.
     */
    public static <E extends Comparable<? super E>> void sort(E[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Array to sort cannot be null.");
        }
        for (int i = 0; i < array.length; i++) {
            if (array[i] == null) {
                throw new IllegalArgumentException("Array contains a null element at index " + i + ".");
            }
        }
        if (array.length <= 1) {
            return;
        }
        E[] buffer = Arrays.copyOf(array, array.length);
        mergeSortArray(array, buffer, 0, array.length - 1);
    }

    /**
     * Returns true if the given list is sorted in non-decreasing natural order.
     */
    public static <E extends Comparable<? super E>> boolean isSorted(List<E> list) {
        validateList(list);
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i - 1).compareTo(list.get(i)) > 0) {
                return false;
            }
        }
        return true;
    }

    private static <E> void validateList(List<E> list) {
        if (list == null) {
            throw new IllegalArgumentException("List to sort cannot be null.");
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == null) {
                throw new IllegalArgumentException("List contains a null element at index " + i + ".");
            }
        }
    }

    private static <E> void mergeSortList(List<E> list, List<E> buffer, int left, int right,
                                          Comparator<? super E> comparator) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSortList(list, buffer, left, mid, comparator);
        mergeSortList(list, buffer, mid + 1, right, comparator);

        // Copy current range into buffer, then merge stably back into list.
        for (int i = left; i <= right; i++) {
            buffer.set(i, list.get(i));
        }

        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            if (comparator.compare(buffer.get(i), buffer.get(j)) <= 0) {
                list.set(k++, buffer.get(i++));
            } else {
                list.set(k++, buffer.get(j++));
            }
        }
        while (i <= mid) {
            list.set(k++, buffer.get(i++));
        }
        while (j <= right) {
            list.set(k++, buffer.get(j++));
        }
    }

    private static <E extends Comparable<? super E>> void mergeSortArray(E[] array, E[] buffer, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSortArray(array, buffer, left, mid);
        mergeSortArray(array, buffer, mid + 1, right);

        System.arraycopy(array, left, buffer, left, right - left + 1);

        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            if (buffer[i].compareTo(buffer[j]) <= 0) {
                array[k++] = buffer[i++];
            } else {
                array[k++] = buffer[j++];
            }
        }
        while (i <= mid) {
            array[k++] = buffer[i++];
        }
        while (j <= right) {
            array[k++] = buffer[j++];
        }
    }
}
