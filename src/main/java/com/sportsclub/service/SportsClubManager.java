package com.sportsclub.service;

import com.sportsclub.exception.ActivityFullException;
import com.sportsclub.exception.AlreadyEnrolledException;
import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.DuplicateEntityException;
import com.sportsclub.exception.EntityNotFoundException;
import com.sportsclub.exception.InvalidInputException;
import com.sportsclub.exception.InvalidPaymentException;
import com.sportsclub.exception.ScheduleConflictException;
import com.sportsclub.model.activity.SportsActivity;
import com.sportsclub.model.interfaces.Certifiable;
import com.sportsclub.model.interfaces.Discountable;
import com.sportsclub.model.payment.Payment;
import com.sportsclub.model.payment.PaymentStatus;
import com.sportsclub.model.person.Coach;
import com.sportsclub.model.person.Member;
import com.sportsclub.model.person.Person;
import com.sportsclub.model.person.VipMember;
import com.sportsclub.model.schedule.Schedule;
import com.sportsclub.util.GenericSorter;
import com.sportsclub.util.IdGenerator;
import com.sportsclub.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central service coordinator managing members, coaches, sports activities, schedules, and payments.
 */
public class SportsClubManager {

    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Coach> coaches = new LinkedHashMap<>();
    private final Map<String, SportsActivity> activities = new LinkedHashMap<>();
    private final Map<String, Schedule> schedules = new LinkedHashMap<>();
    private final Map<String, Payment> payments = new LinkedHashMap<>();

    // ======================== Members ========================

    public void addMember(Member member) throws InvalidInputException, DuplicateEntityException {
        ValidationUtil.requireNonNull(member, "Member");
        if (members.containsKey(member.getId())) {
            throw new DuplicateEntityException("Member", member.getId());
        }
        String normalizedEmail = member.getEmail().toLowerCase(Locale.ROOT);
        for (Member existing : members.values()) {
            if (existing.getEmail().equalsIgnoreCase(normalizedEmail)) {
                throw new DuplicateEntityException("Member email", member.getEmail());
            }
        }
        members.put(member.getId(), member);
        IdGenerator.syncCounterIfHigher("MEM", member.getId());
    }

    public Member findMemberById(String memberId) throws EntityNotFoundException {
        Member member = memberId == null ? null : members.get(memberId);
        if (member == null) {
            throw new EntityNotFoundException("Member", String.valueOf(memberId));
        }
        return member;
    }

    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(new ArrayList<>(members.values()));
    }

    public VipMember upgradeMemberToVip(String memberId, double vipDiscountPercent,
                                        int ptSessions, boolean loungeAccess)
            throws ClubException {
        Member current = findMemberById(memberId);
        if (current instanceof VipMember) {
            throw new InvalidInputException("Member", "'" + current.getFullName() + "' is already a VIP member.");
        }
        VipMember upgraded = new VipMember(
                current.getId(),
                current.getFullName(),
                current.getEmail(),
                current.getPhone(),
                current.getDateJoined(),
                current.getMonthlyMembershipFee(),
                vipDiscountPercent,
                ptSessions,
                loungeAccess
        );
        upgraded.setActive(current.isActive());
        for (String activityId : current.getEnrolledActivityIds()) {
            upgraded.addEnrolledActivity(activityId);
        }
        members.put(upgraded.getId(), upgraded);
        return upgraded;
    }

    public void removeMember(String memberId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        for (Schedule schedule : schedules.values()) {
            schedule.unregisterMember(member.getId());
        }
        for (SportsActivity activity : activities.values()) {
            activity.unenrollMember(member.getId());
        }
        members.remove(member.getId());
    }

    // ======================== Coaches ========================

    public void addCoach(Coach coach) throws InvalidInputException, DuplicateEntityException {
        ValidationUtil.requireNonNull(coach, "Coach");
        if (coaches.containsKey(coach.getId())) {
            throw new DuplicateEntityException("Coach", coach.getId());
        }
        for (Coach existing : coaches.values()) {
            if (existing.getEmail().equalsIgnoreCase(coach.getEmail())) {
                throw new DuplicateEntityException("Coach email", coach.getEmail());
            }
        }
        coaches.put(coach.getId(), coach);
        IdGenerator.syncCounterIfHigher("COA", coach.getId());
    }

    public Coach findCoachById(String coachId) throws EntityNotFoundException {
        Coach coach = coachId == null ? null : coaches.get(coachId);
        if (coach == null) {
            throw new EntityNotFoundException("Coach", String.valueOf(coachId));
        }
        return coach;
    }

    public List<Coach> getAllCoaches() {
        return Collections.unmodifiableList(new ArrayList<>(coaches.values()));
    }

    public void removeCoach(String coachId) throws ClubException {
        Coach coach = findCoachById(coachId);
        for (Schedule schedule : schedules.values()) {
            if (schedule.getCoach().equals(coach)) {
                throw new ClubException(
                        "Cannot remove coach '" + coach.getFullName()
                                + "' while assigned to schedule '" + schedule.getScheduleId() + "'."
                );
            }
        }
        coaches.remove(coach.getId());
    }

    // ======================== Sports Activities ========================

    public void addActivity(SportsActivity activity) throws InvalidInputException, DuplicateEntityException {
        ValidationUtil.requireNonNull(activity, "Sports Activity");
        if (activities.containsKey(activity.getActivityId())) {
            throw new DuplicateEntityException("Sports Activity", activity.getActivityId());
        }
        activities.put(activity.getActivityId(), activity);
        IdGenerator.syncCounterIfHigher("ACT", activity.getActivityId());
    }

    public SportsActivity findActivityById(String activityId) throws EntityNotFoundException {
        SportsActivity activity = activityId == null ? null : activities.get(activityId);
        if (activity == null) {
            throw new EntityNotFoundException("Sports Activity", String.valueOf(activityId));
        }
        return activity;
    }

    public List<SportsActivity> getAllActivities() {
        return Collections.unmodifiableList(new ArrayList<>(activities.values()));
    }

    public void removeActivity(String activityId) throws ClubException {
        SportsActivity activity = findActivityById(activityId);
        for (Schedule schedule : schedules.values()) {
            if (schedule.getActivity().equals(activity)) {
                throw new ClubException(
                        "Cannot delete activity '" + activity.getName()
                                + "' while referenced by schedule '" + schedule.getScheduleId() + "'."
                );
            }
        }
        for (String memberId : new ArrayList<>(activity.getEnrolledMemberIds())) {
            Member member = members.get(memberId);
            if (member != null) {
                member.removeEnrolledActivity(activity.getActivityId());
            }
            activity.unenrollMember(memberId);
        }
        activities.remove(activity.getActivityId());
    }

    /**
     * Returns all sports activities sorted in natural {@link Comparable} order using {@link GenericSorter}.
     */
    public List<SportsActivity> getSortedActivities() {
        List<SportsActivity> copy = new ArrayList<>(activities.values());
        GenericSorter.sort(copy);
        return Collections.unmodifiableList(copy);
    }

    /**
     * Returns all sports activities sorted by a custom comparator using {@link GenericSorter}.
     */
    public List<SportsActivity> getSortedActivities(Comparator<SportsActivity> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null.");
        }
        List<SportsActivity> copy = new ArrayList<>(activities.values());
        GenericSorter.sort(copy, comparator);
        return Collections.unmodifiableList(copy);
    }

    public List<SportsActivity> searchActivities(String query, String categoryFilter) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String normalizedCategory = categoryFilter == null ? "All" : categoryFilter.trim();

        List<SportsActivity> result = new ArrayList<>();
        for (SportsActivity activity : activities.values()) {
            boolean matchesCategory = normalizedCategory.isEmpty()
                    || normalizedCategory.equalsIgnoreCase("All")
                    || activity.getActivityCategory().equalsIgnoreCase(normalizedCategory);
            boolean matchesQuery = normalizedQuery.isEmpty()
                    || activity.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || activity.getActivityId().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || activity.getDescription().toLowerCase(Locale.ROOT).contains(normalizedQuery);
            if (matchesCategory && matchesQuery) {
                result.add(activity);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // ======================== Activity Enrollments ========================

    public void enrollMemberInActivity(String memberId, String activityId) throws ClubException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);
        if (!member.isActive()) {
            throw new ClubException("Inactive member '" + member.getFullName() + "' cannot enroll in activities.");
        }
        activity.enrollMember(member.getId());
        member.addEnrolledActivity(activity.getActivityId());
    }

    public void unenrollMemberFromActivity(String memberId, String activityId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);
        activity.unenrollMember(member.getId());
        member.removeEnrolledActivity(activity.getActivityId());
        for (Schedule schedule : schedules.values()) {
            if (schedule.getActivity().equals(activity)) {
                schedule.unregisterMember(member.getId());
            }
        }
    }

    // ======================== Schedules ========================

    public void addSchedule(Schedule schedule) throws ClubException {
        ValidationUtil.requireNonNull(schedule, "Schedule");
        if (schedules.containsKey(schedule.getScheduleId())) {
            throw new DuplicateEntityException("Schedule", schedule.getScheduleId());
        }
        // Confirm referenced activity and coach exist in this manager.
        findActivityById(schedule.getActivity().getActivityId());
        findCoachById(schedule.getCoach().getId());

        if (schedule.getActivity() instanceof Certifiable && !schedule.getCoach().isCertificationValid()) {
            throw new ClubException(
                    "Coach '" + schedule.getCoach().getFullName()
                            + "' has an expired certification and cannot lead certifiable activity '"
                            + schedule.getActivity().getName() + "'."
            );
        }

        for (Schedule existing : schedules.values()) {
            if (existing.overlapsWith(schedule)) {
                if (existing.getCoach().equals(schedule.getCoach())) {
                    throw new ScheduleConflictException(
                            "Coach",
                            "Coach '" + schedule.getCoach().getFullName() + "' is already assigned to "
                                    + existing.getScheduleId() + " (" + existing.getDayOfWeek() + " "
                                    + existing.getTimeRangeFormatted() + ")."
                    );
                }
                if (existing.getFacility().equalsIgnoreCase(schedule.getFacility())) {
                    throw new ScheduleConflictException(
                            "Facility",
                            "Facility '" + schedule.getFacility() + "' is already booked by "
                                    + existing.getScheduleId() + " (" + existing.getDayOfWeek() + " "
                                    + existing.getTimeRangeFormatted() + ")."
                    );
                }
            }
        }
        schedules.put(schedule.getScheduleId(), schedule);
        IdGenerator.syncCounterIfHigher("SCH", schedule.getScheduleId());
    }

    public Schedule findScheduleById(String scheduleId) throws EntityNotFoundException {
        Schedule schedule = scheduleId == null ? null : schedules.get(scheduleId);
        if (schedule == null) {
            throw new EntityNotFoundException("Schedule", String.valueOf(scheduleId));
        }
        return schedule;
    }

    public List<Schedule> getAllSchedules() {
        return Collections.unmodifiableList(new ArrayList<>(schedules.values()));
    }

    public void removeSchedule(String scheduleId) throws EntityNotFoundException {
        Schedule schedule = findScheduleById(scheduleId);
        schedules.remove(schedule.getScheduleId());
    }

    /**
     * Atomically registers a member for a schedule (and enrolls them in its underlying activity
     * if they are not already enrolled). Checks all preconditions before mutating state.
     */
    public void enrollMemberInSchedule(String memberId, String scheduleId) throws ClubException {
        Member member = findMemberById(memberId);
        Schedule schedule = findScheduleById(scheduleId);
        SportsActivity activity = schedule.getActivity();

        if (!member.isActive()) {
            throw new ClubException("Inactive member '" + member.getFullName() + "' cannot join a schedule.");
        }
        if (schedule.isMemberRegistered(member.getId())) {
            throw new AlreadyEnrolledException(member.getId(), activity.getName() + " (" + schedule.getScheduleId() + ")");
        }
        if (schedule.isFull()) {
            throw new ActivityFullException(activity.getName() + " [" + schedule.getScheduleId() + "]", schedule.getMaxParticipants());
        }

        // Check if member has another overlapping schedule.
        for (Schedule existing : schedules.values()) {
            if (!existing.equals(schedule)
                    && existing.isMemberRegistered(member.getId())
                    && existing.overlapsWith(schedule)) {
                throw new ScheduleConflictException(
                        "Member",
                        "Member '" + member.getFullName() + "' is already booked in "
                                + existing.getScheduleId() + " (" + existing.getDayOfWeek() + " "
                                + existing.getTimeRangeFormatted() + ")."
                );
            }
        }

        // Check underlying activity capacity BEFORE mutating schedule to guarantee atomicity.
        boolean needsActivityEnrollment = !activity.isMemberEnrolled(member.getId());
        if (needsActivityEnrollment && activity.isFull()) {
            throw new ActivityFullException(activity.getName(), activity.getMaxCapacity());
        }

        if (needsActivityEnrollment) {
            activity.enrollMember(member.getId());
            member.addEnrolledActivity(activity.getActivityId());
        }
        schedule.registerMember(member.getId());
    }

    public void unenrollMemberFromSchedule(String memberId, String scheduleId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        Schedule schedule = findScheduleById(scheduleId);
        schedule.unregisterMember(member.getId());
    }

    // ======================== Payments ========================

    public void processAndRecordPayment(Payment payment) throws ClubException {
        ValidationUtil.requireNonNull(payment, "Payment");
        if (payments.containsKey(payment.getPaymentId())) {
            throw new DuplicateEntityException("Payment", payment.getPaymentId());
        }
        findMemberById(payment.getMember().getId());
        if (payment.getActivity() != null) {
            findActivityById(payment.getActivity().getActivityId());
        }
        payment.processPayment();
        payments.put(payment.getPaymentId(), payment);
        IdGenerator.syncCounterIfHigher("PAY", payment.getPaymentId());
    }

    public Payment findPaymentById(String paymentId) throws EntityNotFoundException {
        Payment payment = paymentId == null ? null : payments.get(paymentId);
        if (payment == null) {
            throw new EntityNotFoundException("Payment", String.valueOf(paymentId));
        }
        return payment;
    }

    public List<Payment> getAllPayments() {
        return Collections.unmodifiableList(new ArrayList<>(payments.values()));
    }

    public void refundPayment(String paymentId) throws EntityNotFoundException, InvalidPaymentException {
        Payment payment = findPaymentById(paymentId);
        payment.refund();
    }

    public List<Payment> getPaymentsForMember(String memberId) throws EntityNotFoundException {
        findMemberById(memberId);
        List<Payment> result = new ArrayList<>();
        for (Payment payment : payments.values()) {
            if (payment.getMember().getId().equals(memberId)) {
                result.add(payment);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public double getTotalRevenue() {
        double total = 0.0;
        for (Payment payment : payments.values()) {
            if (payment.getStatus() == PaymentStatus.COMPLETED) {
                total += payment.calculateNetAmount();
            }
        }
        return ValidationUtil.roundMoney(total);
    }

    public double getTotalRefunded() {
        double total = 0.0;
        for (Payment payment : payments.values()) {
            if (payment.getStatus() == PaymentStatus.REFUNDED) {
                total += payment.calculateNetAmount();
            }
        }
        return ValidationUtil.roundMoney(total);
    }

    /**
     * Suggests the best single discount rate available between the member's tier discount
     * and the selected activity's promotional discount cap.
     */
    public double calculateSuggestedDiscount(Member member, SportsActivity activity) {
        double memberDiscount = member != null ? member.getEffectiveDiscountPercent() : 0.0;
        double activityDiscount = activity instanceof Discountable discountable
                ? discountable.getMaxDiscountPercent()
                : 0.0;
        return Math.max(memberDiscount, activityDiscount);
    }

    // ======================== Polymorphism & Audit Helpers ========================

    public double applyPromotionalDiscount(Discountable item, double discountPercent) throws InvalidInputException {
        ValidationUtil.requireNonNull(item, "Discountable Item");
        return item.calculateDiscountedFee(discountPercent);
    }

    public List<Person> getAllPeople() {
        List<Person> people = new ArrayList<>();
        people.addAll(members.values());
        people.addAll(coaches.values());
        return Collections.unmodifiableList(people);
    }

    public List<Discountable> getAllDiscountableActivities() {
        List<Discountable> result = new ArrayList<>();
        for (SportsActivity activity : activities.values()) {
            if (activity instanceof Discountable discountable) {
                result.add(discountable);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Certifiable> getAllCertifiableEntities() {
        List<Certifiable> result = new ArrayList<>();
        result.addAll(coaches.values());
        for (SportsActivity activity : activities.values()) {
            if (activity instanceof Certifiable certifiable) {
                result.add(certifiable);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Certifiable> getExpiredCertifications() {
        List<Certifiable> expired = new ArrayList<>();
        for (Certifiable certifiable : getAllCertifiableEntities()) {
            if (!certifiable.isCertificationValid()) {
                expired.add(certifiable);
            }
        }
        return Collections.unmodifiableList(expired);
    }

    public void clearAll() {
        payments.clear();
        schedules.clear();
        activities.clear();
        coaches.clear();
        members.clear();
        IdGenerator.reset();
    }
}
