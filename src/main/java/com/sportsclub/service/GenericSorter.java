package com.sportsclub.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Generic stable Merge Sort utility used to sort SportsActivity objects (and any Comparable type).
 */
public final class GenericSorter {

    private GenericSorter() {
    }

    public static <E extends Comparable<? super E>> void sort(List<E> list) {
        sort(list, Comparator.naturalOrder());
    }

    public static <E> void sort(List<E> list, Comparator<? super E> comparator) {
        validateList(list);
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null.");
        }
        if (list.size() <= 1) {
            return;
        }
        List<E> buffer = new ArrayList<>(list);
        mergeSortList(list, buffer, 0, list.size() - 1, comparator);
    }

    public static <E extends Comparable<? super E>> void sort(E[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null.");
        }
        sort(Arrays.asList(array));
    }

    private static <E> void validateList(List<E> list) {
        if (list == null) {
            throw new IllegalArgumentException("List cannot be null.");
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == null) {
                throw new IllegalArgumentException("List contains null at index " + i + ".");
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
}
