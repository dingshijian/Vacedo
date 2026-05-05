package com.vacedo.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.vacedo.model.UsageEvent;

public final class UsageEventInsertionSort {

    private UsageEventInsertionSort() {}

    /**
     * Custom insertion sort for UsageEvent intensity.
     * Sort order: intensity descending, then timestamp descending.
     *
     * Returns a new list; does not mutate the input list.
     */
    public static List<UsageEvent> sortByIntensity(List<UsageEvent> input) {
        Objects.requireNonNull(input, "input");
        ArrayList<UsageEvent> out = new ArrayList<>(input);
        Comparator<UsageEvent> cmp = Comparator
                .comparingInt(UsageEvent::getIntensity).reversed()
                .thenComparing(UsageEvent::getTimestamp, Comparator.nullsLast(Comparator.reverseOrder()));

        for (int i = 1; i < out.size(); i++) {
            UsageEvent key = out.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(out.get(j), key) > 0) {
                out.set(j + 1, out.get(j));
                j--;
            }
            out.set(j + 1, key);
        }
        return out;
    }
}

