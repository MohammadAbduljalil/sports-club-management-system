package com.sportsclub.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Represents a weekly scheduled session linking an activity, coach, time slot, and facility.
 */
public class Schedule {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final String id;
    private final SportsActivity activity;
    private final Coach coach;
    private final DayOfWeek day;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String facility;

    public Schedule(String id, SportsActivity activity, Coach coach, DayOfWeek day,
                    LocalTime startTime, LocalTime endTime, String facility) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Schedule ID cannot be blank.");
        }
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null.");
        }
        if (coach == null) {
            throw new IllegalArgumentException("Coach cannot be null.");
        }
        if (day == null) {
            throw new IllegalArgumentException("Day cannot be null.");
        }
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be strictly before end time.");
        }
        if (facility == null || facility.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility cannot be blank.");
        }
        this.id = id.trim();
        this.activity = activity;
        this.coach = coach;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.facility = facility.trim();
    }

    public String getId() {
        return id;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public Coach getCoach() {
        return coach;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getFacility() {
        return facility;
    }

    /**
     * Returns true if this session overlaps with {@code other}.
     * Back-to-back slots (e.g., 09:00-10:00 and 10:00-11:00) do NOT overlap.
     */
    public boolean overlapsWith(Schedule other) {
        if (other == null) {
            return false;
        }
        return this.day == other.day
                && this.startTime.isBefore(other.endTime)
                && other.startTime.isBefore(this.endTime);
    }

    public String getTimeRange() {
        return startTime.format(TIME_FMT) + " - " + endTime.format(TIME_FMT);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Schedule other)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " | " + day + " " + getTimeRange() + " | " + activity.getName();
    }
}
