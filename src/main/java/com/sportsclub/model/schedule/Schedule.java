package com.sportsclub.model.schedule;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.AlreadyEnrolledException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.person.Coach;
import com.sportsclub.util.ValidationUtil;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a scheduled weekly session connecting a {@link SportsActivity}, a {@link Coach},
 * a facility, a time slot, and registered members.
 */
public class Schedule {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final String scheduleId;
    private final SportsActivity activity;
    private final Coach coach;
    private final DayOfWeek dayOfWeek;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String facility;
    private final int maxParticipants;
    private final Set<String> registeredMemberIds;

    public Schedule(String scheduleId, SportsActivity activity, Coach coach,
                    DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                    String facility, int maxParticipants) throws InvalidInputException {
        this.scheduleId = ValidationUtil.requireNonBlank(scheduleId, "Schedule ID");
        this.activity = ValidationUtil.requireNonNull(activity, "Sports Activity");
        this.coach = ValidationUtil.requireNonNull(coach, "Coach");
        this.dayOfWeek = ValidationUtil.requireNonNull(dayOfWeek, "Day of Week");
        this.startTime = ValidationUtil.requireNonNull(startTime, "Start Time");
        this.endTime = ValidationUtil.requireNonNull(endTime, "End Time");
        if (!startTime.isBefore(endTime)) {
            throw new InvalidInputException("Time Slot", "start time must be strictly before end time.");
        }
        this.facility = ValidationUtil.requireNonBlank(facility, "Facility");
        ValidationUtil.requirePositiveInt(maxParticipants, "Max Participants");
        if (maxParticipants > activity.getMaxCapacity()) {
            throw new InvalidInputException(
                    "Max Participants",
                    "cannot exceed activity capacity (" + activity.getMaxCapacity() + ")."
            );
        }
        this.maxParticipants = maxParticipants;
        this.registeredMemberIds = new LinkedHashSet<>();
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public SportsActivity getActivity() {
        return activity;
    }

    public Coach getCoach() {
        return coach;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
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

    public int getMaxParticipants() {
        return maxParticipants;
    }

    /**
     * Returns true if this schedule overlaps in day and time with another schedule.
     * Back-to-back sessions (e.g., 09:00-10:00 and 10:00-11:00) do NOT overlap.
     */
    public boolean overlapsWith(Schedule other) {
        if (other == null) {
            return false;
        }
        return this.dayOfWeek == other.dayOfWeek
                && this.startTime.isBefore(other.endTime)
                && other.startTime.isBefore(this.endTime);
    }

    public void registerMember(String memberId)
            throws InvalidInputException, AlreadyEnrolledException, ActivityFullException {
        String validId = ValidationUtil.requireNonBlank(memberId, "Member ID");
        if (registeredMemberIds.contains(validId)) {
            throw new AlreadyEnrolledException(validId, activity.getName() + " (" + scheduleId + ")");
        }
        if (isFull()) {
            throw new ActivityFullException(activity.getName() + " [" + scheduleId + "]", maxParticipants);
        }
        registeredMemberIds.add(validId);
    }

    public boolean unregisterMember(String memberId) {
        if (memberId == null) {
            return false;
        }
        return registeredMemberIds.remove(memberId);
    }

    public boolean isMemberRegistered(String memberId) {
        if (memberId == null) {
            return false;
        }
        return registeredMemberIds.contains(memberId);
    }

    public Set<String> getRegisteredMemberIds() {
        return Collections.unmodifiableSet(registeredMemberIds);
    }

    public int getRegisteredCount() {
        return registeredMemberIds.size();
    }

    public int getAvailableSpots() {
        return Math.max(0, maxParticipants - registeredMemberIds.size());
    }

    public boolean isFull() {
        return registeredMemberIds.size() >= maxParticipants;
    }

    public String getTimeRangeFormatted() {
        return startTime.format(TIME_FORMATTER) + " - " + endTime.format(TIME_FORMATTER);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Schedule other)) {
            return false;
        }
        return Objects.equals(this.scheduleId, other.scheduleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scheduleId);
    }

    @Override
    public String toString() {
        return scheduleId + " | " + dayOfWeek + " " + getTimeRangeFormatted() + " | " + activity.getName();
    }
}
