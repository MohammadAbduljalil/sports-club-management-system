package com.sportsclub.service;

import com.sportsclub.exception.ClubException;
import com.sportsclub.exception.EntityNotFoundException;
import com.sportsclub.exception.ScheduleConflictException;
import com.sportsclub.model.Coach;
import com.sportsclub.model.Discountable;
import com.sportsclub.model.FitnessClass;
import com.sportsclub.model.Member;
import com.sportsclub.model.Payment;
import com.sportsclub.model.Person;
import com.sportsclub.model.Schedule;
import com.sportsclub.model.SportsActivity;
import com.sportsclub.model.SwimmingActivity;
import com.sportsclub.model.TeamSport;
import com.sportsclub.model.VipMember;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central manager holding all club records, enforcing business rules, and providing generic sorting.
 */
public class SportsClubManager {

    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Coach> coaches = new LinkedHashMap<>();
    private final Map<String, SportsActivity> activities = new LinkedHashMap<>();
    private final Map<String, Schedule> schedules = new LinkedHashMap<>();
    private final Map<String, Payment> payments = new LinkedHashMap<>();

    private int nextMemberNum = 1;
    private int nextCoachNum = 1;
    private int nextActivityNum = 1;
    private int nextScheduleNum = 1;
    private int nextPaymentNum = 1;

    public String nextMemberId() {
        String id;
        do {
            id = String.format("MEM-%03d", nextMemberNum++);
        } while (members.containsKey(id));
        return id;
    }

    public String nextCoachId() {
        String id;
        do {
            id = String.format("COA-%03d", nextCoachNum++);
        } while (coaches.containsKey(id));
        return id;
    }

    public String nextActivityId() {
        String id;
        do {
            id = String.format("ACT-%03d", nextActivityNum++);
        } while (activities.containsKey(id));
        return id;
    }

    public String nextScheduleId() {
        String id;
        do {
            id = String.format("SCH-%03d", nextScheduleNum++);
        } while (schedules.containsKey(id));
        return id;
    }

    public String nextPaymentId() {
        String id;
        do {
            id = String.format("PAY-%03d", nextPaymentNum++);
        } while (payments.containsKey(id));
        return id;
    }

    // ======================== Members ========================

    public void addMember(Member member) throws ClubException {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }
        if (members.containsKey(member.getId())) {
            throw new ClubException("Member ID '" + member.getId() + "' already exists.");
        }
        for (Member existing : members.values()) {
            if (existing.getEmail().equalsIgnoreCase(member.getEmail())) {
                throw new ClubException("Email '" + member.getEmail() + "' is already registered.");
            }
        }
        members.put(member.getId(), member);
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

    public VipMember upgradeToVip(String memberId, double discountRate) throws ClubException {
        Member current = findMemberById(memberId);
        if (current instanceof VipMember) {
            throw new ClubException("'" + current.getName() + "' is already a VIP Member.");
        }
        VipMember vip = new VipMember(
                current.getId(), current.getName(), current.getEmail(), current.getPhone(), discountRate);
        for (String activityId : current.getEnrolledActivityIds()) {
            vip.addEnrolledActivity(activityId);
        }
        members.put(vip.getId(), vip);
        return vip;
    }

    public Member demoteToRegular(String memberId) throws ClubException {
        Member current = findMemberById(memberId);
        if (!(current instanceof VipMember)) {
            throw new ClubException("'" + current.getName() + "' is already a Regular Member.");
        }
        Member regular = new Member(
                current.getId(), current.getName(), current.getEmail(), current.getPhone());
        for (String activityId : current.getEnrolledActivityIds()) {
            regular.addEnrolledActivity(activityId);
        }
        members.put(regular.getId(), regular);
        return regular;
    }

    public void removeMember(String memberId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        for (SportsActivity activity : activities.values()) {
            activity.unenrollMember(member.getId());
        }
        members.remove(member.getId());
    }

    // ======================== Coaches ========================

    public void addCoach(Coach coach) throws ClubException {
        if (coach == null) {
            throw new IllegalArgumentException("Coach cannot be null.");
        }
        if (coaches.containsKey(coach.getId())) {
            throw new ClubException("Coach ID '" + coach.getId() + "' already exists.");
        }
        for (Coach existing : coaches.values()) {
            if (existing.getEmail().equalsIgnoreCase(coach.getEmail())) {
                throw new ClubException("Coach email '" + coach.getEmail() + "' is already registered.");
            }
        }
        coaches.put(coach.getId(), coach);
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
                throw new ClubException("Cannot delete coach '" + coach.getName()
                        + "' while assigned to schedule '" + schedule.getId() + "'.");
            }
        }
        coaches.remove(coach.getId());
    }

    // ======================== Sports Activities ========================

    public void addActivity(SportsActivity activity) throws ClubException {
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null.");
        }
        if (activities.containsKey(activity.getId())) {
            throw new ClubException("Activity ID '" + activity.getId() + "' already exists.");
        }
        activities.put(activity.getId(), activity);
    }

    public SportsActivity findActivityById(String activityId) throws EntityNotFoundException {
        SportsActivity activity = activityId == null ? null : activities.get(activityId);
        if (activity == null) {
            throw new EntityNotFoundException("Activity", String.valueOf(activityId));
        }
        return activity;
    }

    public List<SportsActivity> getAllActivities() {
        return Collections.unmodifiableList(new ArrayList<>(activities.values()));
    }

    public List<SportsActivity> getSortedActivities() {
        List<SportsActivity> copy = new ArrayList<>(activities.values());
        GenericSorter.sort(copy);
        return Collections.unmodifiableList(copy);
    }

    public List<SportsActivity> getSortedActivities(Comparator<SportsActivity> comparator) {
        List<SportsActivity> copy = new ArrayList<>(activities.values());
        GenericSorter.sort(copy, comparator);
        return Collections.unmodifiableList(copy);
    }

    public void enrollMemberInActivity(String memberId, String activityId) throws ClubException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);
        activity.enrollMember(member.getId());
        member.addEnrolledActivity(activity.getId());
    }

    public void unenrollMemberFromActivity(String memberId, String activityId) throws EntityNotFoundException {
        Member member = findMemberById(memberId);
        SportsActivity activity = findActivityById(activityId);
        activity.unenrollMember(member.getId());
        member.removeEnrolledActivity(activity.getId());
    }

    public void removeActivity(String activityId) throws ClubException {
        SportsActivity activity = findActivityById(activityId);
        for (Schedule schedule : schedules.values()) {
            if (schedule.getActivity().equals(activity)) {
                throw new ClubException("Cannot delete activity '" + activity.getName()
                        + "' while used in schedule '" + schedule.getId() + "'.");
            }
        }
        for (String memberId : new ArrayList<>(activity.getEnrolledMemberIds())) {
            Member member = members.get(memberId);
            if (member != null) {
                member.removeEnrolledActivity(activity.getId());
            }
            activity.unenrollMember(memberId);
        }
        activities.remove(activity.getId());
    }

    // ======================== Schedules ========================

    public void addSchedule(Schedule schedule) throws ClubException {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule cannot be null.");
        }
        if (schedules.containsKey(schedule.getId())) {
            throw new ClubException("Schedule ID '" + schedule.getId() + "' already exists.");
        }
        findActivityById(schedule.getActivity().getId());
        findCoachById(schedule.getCoach().getId());

        for (Schedule existing : schedules.values()) {
            if (existing.overlapsWith(schedule)) {
                if (existing.getCoach().equals(schedule.getCoach())) {
                    throw new ScheduleConflictException(
                            "Coach '" + schedule.getCoach().getName() + "' is already booked on "
                                    + existing.getDay() + " " + existing.getTimeRange() + ".");
                }
                if (existing.getFacility().equalsIgnoreCase(schedule.getFacility())) {
                    throw new ScheduleConflictException(
                            "Facility '" + schedule.getFacility() + "' is already booked on "
                                    + existing.getDay() + " " + existing.getTimeRange() + ".");
                }
            }
        }
        schedules.put(schedule.getId(), schedule);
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
        schedules.remove(schedule.getId());
    }

    // ======================== Payments ========================

    public void recordPayment(Payment payment) throws ClubException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }
        if (payments.containsKey(payment.getId())) {
            throw new ClubException("Payment ID '" + payment.getId() + "' already exists.");
        }
        findMemberById(payment.getMember().getId());
        if (payment.getActivity() != null) {
            findActivityById(payment.getActivity().getId());
        }
        payments.put(payment.getId(), payment);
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

    public void refundPayment(String paymentId) throws ClubException {
        findPaymentById(paymentId).refund();
    }

    public double getTotalRevenue() {
        double total = 0.0;
        for (Payment p : payments.values()) {
            if (!p.isRefunded()) {
                total += p.calculateNetAmount();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public double getTotalRefunded() {
        double total = 0.0;
        for (Payment p : payments.values()) {
            if (p.isRefunded()) {
                total += p.calculateNetAmount();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public double calculateSuggestedDiscount(Member member, SportsActivity activity) {
        double memberDiscount = member != null ? member.getDiscountRate() : 0.0;
        double activityDiscount = activity instanceof Discountable d ? d.getMaxDiscount() : 0.0;
        return Math.max(memberDiscount, activityDiscount);
    }

    // ======================== Polymorphic Helpers & Demo Data ========================

    public double applyDiscount(Discountable item, double discountPercent) {
        if (item == null) {
            throw new IllegalArgumentException("Discountable item cannot be null.");
        }
        return item.calculateDiscountedFee(discountPercent);
    }

    public List<Person> getAllPeople() {
        List<Person> people = new ArrayList<>();
        people.addAll(members.values());
        people.addAll(coaches.values());
        return Collections.unmodifiableList(people);
    }

    public void clearAll() {
        payments.clear();
        schedules.clear();
        activities.clear();
        coaches.clear();
        members.clear();
        nextMemberNum = 1;
        nextCoachNum = 1;
        nextActivityNum = 1;
        nextScheduleNum = 1;
        nextPaymentNum = 1;
    }

    public void loadSampleData() {
        clearAll();
        try {
            // 5 Members: 3 Regular + 2 VIP
            Member m1 = new Member(nextMemberId(), "Omar Hassan", "omar@club.edu", "0100-555-0101");
            Member m2 = new Member(nextMemberId(), "Salma Mansour", "salma@club.edu", "0100-555-0102");
            Member m3 = new Member(nextMemberId(), "Youssef Adel", "youssef@club.edu", "0100-555-0103");
            VipMember m4 = new VipMember(nextMemberId(), "Karim El-Sayed", "karim@club.edu", "0100-555-0104", 20.0);
            VipMember m5 = new VipMember(nextMemberId(), "Laila Fouad", "laila@club.edu", "0100-555-0105", 25.0);
            addMember(m1);
            addMember(m2);
            addMember(m3);
            addMember(m4);
            addMember(m5);

            // 3 Coaches
            Coach c1 = new Coach(nextCoachId(), "Tarek Nabil", "tarek@club.edu", "0111-444-0201", "Team Sports", 45.0);
            Coach c2 = new Coach(nextCoachId(), "Hana Samir", "hana@club.edu", "0111-444-0202", "Swimming", 50.0);
            Coach c3 = new Coach(nextCoachId(), "Dina Sherif", "dina@club.edu", "0111-444-0203", "Fitness", 40.0);
            addCoach(c1);
            addCoach(c2);
            addCoach(c3);

            // 6 Unsorted Sports Activities across all 3 subclasses
            TeamSport a1 = new TeamSport(nextActivityId(), "Football League", 45.0, 14, 7, true);          // $60
            SwimmingActivity a2 = new SwimmingActivity(nextActivityId(), "Heated Swimming", 55.0, 12, 2.2, true, 20.0); // $67
            FitnessClass a3 = new FitnessClass(nextActivityId(), "Morning Yoga", 25.0, 20, "Studio A", 45, 30.0);      // $25
            TeamSport a4 = new TeamSport(nextActivityId(), "Basketball Scrimmage", 30.0, 10, 5, false);    // $30
            FitnessClass a5 = new FitnessClass(nextActivityId(), "HIIT Bootcamp", 28.0, 16, "Studio B", 75, 25.0);     // $38
            SwimmingActivity a6 = new SwimmingActivity(nextActivityId(), "Lap Swimming", 34.0, 10, 2.5, false, 15.0);  // $34
            addActivity(a1);
            addActivity(a2);
            addActivity(a3);
            addActivity(a4);
            addActivity(a5);
            addActivity(a6);

            // Enroll a few members
            enrollMemberInActivity(m1.getId(), a1.getId());
            enrollMemberInActivity(m3.getId(), a1.getId());
            enrollMemberInActivity(m4.getId(), a2.getId());
            enrollMemberInActivity(m2.getId(), a3.getId());
            enrollMemberInActivity(m5.getId(), a5.getId());

            // 4 Non-overlapping Schedules
            addSchedule(new Schedule(nextScheduleId(), a1, c1, DayOfWeek.MONDAY,
                    LocalTime.of(18, 0), LocalTime.of(19, 30), "Main Field"));
            addSchedule(new Schedule(nextScheduleId(), a2, c2, DayOfWeek.TUESDAY,
                    LocalTime.of(8, 0), LocalTime.of(9, 15), "Olympic Pool"));
            addSchedule(new Schedule(nextScheduleId(), a3, c3, DayOfWeek.WEDNESDAY,
                    LocalTime.of(7, 30), LocalTime.of(8, 15), "Studio A"));
            addSchedule(new Schedule(nextScheduleId(), a4, c1, DayOfWeek.FRIDAY,
                    LocalTime.of(19, 0), LocalTime.of(20, 30), "Indoor Arena"));

            // 4 Payments (3 Paid + 1 Refunded)
            Payment p1 = new Payment(nextPaymentId(), m1, a1, Payment.Method.CASH,
                    a1.calculateSessionFee(), 0.0, "Football League fee");
            Payment p2 = new Payment(nextPaymentId(), m4, a2, Payment.Method.CARD,
                    a2.calculateSessionFee(), m4.getDiscountRate(), "Heated Swimming (VIP 20%)");
            Payment p3 = new Payment(nextPaymentId(), m2, a3, Payment.Method.ONLINE,
                    a3.calculateSessionFee(), a3.getMaxDiscount(), "Morning Yoga promo");
            Payment p4 = new Payment(nextPaymentId(), m5, null, Payment.Method.CARD,
                    120.0, m5.getDiscountRate(), "VIP Monthly Membership (Refunded)");
            recordPayment(p1);
            recordPayment(p2);
            recordPayment(p3);
            recordPayment(p4);
            refundPayment(p4.getId());
        } catch (ClubException ex) {
            throw new IllegalStateException("Failed to load sample data: " + ex.getMessage(), ex);
        }
    }
}
