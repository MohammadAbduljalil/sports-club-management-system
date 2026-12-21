package com.sportsclub.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates sequential, unique IDs for all domain entities.
 * Also supports syncing counters when custom IDs are registered.
 */
public final class IdGenerator {

    private static final AtomicInteger MEMBER_SEQ = new AtomicInteger(0);
    private static final AtomicInteger COACH_SEQ = new AtomicInteger(0);
    private static final AtomicInteger ACTIVITY_SEQ = new AtomicInteger(0);
    private static final AtomicInteger SCHEDULE_SEQ = new AtomicInteger(0);
    private static final AtomicInteger PAYMENT_SEQ = new AtomicInteger(0);

    private IdGenerator() {
    }

    public static String nextMemberId() {
        return formatId("MEM", MEMBER_SEQ.incrementAndGet());
    }

    public static String nextCoachId() {
        return formatId("COA", COACH_SEQ.incrementAndGet());
    }

    public static String nextActivityId() {
        return formatId("ACT", ACTIVITY_SEQ.incrementAndGet());
    }

    public static String nextScheduleId() {
        return formatId("SCH", SCHEDULE_SEQ.incrementAndGet());
    }

    public static String nextPaymentId() {
        return formatId("PAY", PAYMENT_SEQ.incrementAndGet());
    }

    /**
     * Advances the sequence counter for the given prefix if {@code existingId}
     * follows the {@code PREFIX-NNN} format and carries a higher numeric suffix.
     */
    public static void syncCounterIfHigher(String prefix, String existingId) {
        if (prefix == null || existingId == null) {
            return;
        }
        String expectedStart = prefix + "-";
        if (!existingId.startsWith(expectedStart)) {
            return;
        }
        String suffix = existingId.substring(expectedStart.length());
        try {
            int number = Integer.parseInt(suffix);
            if (number <= 0) {
                return;
            }
            AtomicInteger target = counterForPrefix(prefix);
            if (target != null) {
                target.accumulateAndGet(number, Math::max);
            }
        } catch (NumberFormatException ignored) {
            // Custom non-numeric suffix does not affect sequential ID counters.
        }
    }

    public static void reset() {
        MEMBER_SEQ.set(0);
        COACH_SEQ.set(0);
        ACTIVITY_SEQ.set(0);
        SCHEDULE_SEQ.set(0);
        PAYMENT_SEQ.set(0);
    }

    private static String formatId(String prefix, int number) {
        return String.format("%s-%03d", prefix, number);
    }

    private static AtomicInteger counterForPrefix(String prefix) {
        return switch (prefix) {
            case "MEM" -> MEMBER_SEQ;
            case "COA" -> COACH_SEQ;
            case "ACT" -> ACTIVITY_SEQ;
            case "SCH" -> SCHEDULE_SEQ;
            case "PAY" -> PAYMENT_SEQ;
            default -> null;
        };
    }
}
