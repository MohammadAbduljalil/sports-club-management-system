# Sports Club Management System

**Course:** CSE 331s / 339s — Advanced Computer Programming (Fall 2026)  
**Tech Stack:** Java 21 · Maven · JavaFX 21 · JUnit 5

A complete Object-Oriented **Sports Club Management System** demonstrating abstract and concrete inheritance, interfaces, polymorphism, generic sorting (`GenericSorter`), custom checked exception handling, a modern JavaFX desktop GUI, and automated JUnit 5 unit testing.

---

## UML Class Diagram

```mermaid
classDiagram
    class Person {
        <<abstract>>
        -id: String
        -fullName: String
        -email: String
        -phone: String
        -dateJoined: LocalDate
        +getRole()* String
        +getSummary()* String
    }

    class Member {
        -active: boolean
        -monthlyMembershipFee: double
        -enrolledActivityIds: Set~String~
        +getMembershipTier() String
        +getEffectiveDiscountPercent() double
    }

    class VipMember {
        -vipDiscountPercent: double
        -personalTrainerSessionsRemaining: int
        -loungeAccess: boolean
        +bookPersonalTrainerSession() void
        +calculateDiscountedFee(double) double
    }

    class Coach {
        -specialization: String
        -yearsOfExperience: int
        -hourlyRate: double
        -certificationId: String
        -certificationExpiry: LocalDate
    }

    class SportsActivity {
        <<abstract>>
        -activityId: String
        -name: String
        -baseFee: double
        -maxCapacity: int
        -enrolledMemberIds: Set~String~
        +calculateSessionFee()* double
        +getActivityCategory()* String
        +compareTo(SportsActivity) int
    }

    class TeamSportActivity {
        -teamSize: int
        -fieldType: String
        -refereeRequired: boolean
    }

    class IndividualSportActivity {
        -skillLevel: SkillLevel
        -equipmentProvided: boolean
        -equipmentRentalFee: double
    }

    class AquaticActivity {
        -poolDepthMeters: double
        -heatedPool: boolean
        -lifeguardCertId: String
        -lifeguardCertExpiry: LocalDate
        -maxDiscountPercent: double
    }

    class FitnessClassActivity {
        -studioRoom: String
        -intensityLevel: String
        -durationMinutes: int
        -maxDiscountPercent: double
    }

    class Payment {
        <<abstract>>
        -paymentId: String
        -member: Member
        -activity: SportsActivity
        -grossAmount: double
        -discountPercent: double
        -status: PaymentStatus
        +processPayment() void
        #validateAndExecutePayment()* void
        +refund() void
        +generateReceipt() String
    }

    class CashPayment
    class CardPayment
    class OnlinePayment

    class Schedule {
        -scheduleId: String
        -dayOfWeek: DayOfWeek
        -startTime: LocalTime
        -endTime: LocalTime
        -facility: String
        +overlapsWith(Schedule) boolean
    }

    class Discountable { <<interface>> }
    class Certifiable { <<interface>> }
    class Payable { <<interface>> }

    Person <|-- Member
    Member <|-- VipMember
    Person <|-- Coach
    VipMember ..|> Discountable
    Coach ..|> Certifiable

    SportsActivity <|-- TeamSportActivity
    SportsActivity <|-- IndividualSportActivity
    SportsActivity <|-- AquaticActivity
    SportsActivity <|-- FitnessClassActivity
    AquaticActivity ..|> Certifiable
    AquaticActivity ..|> Discountable
    FitnessClassActivity ..|> Discountable

    Payment ..|> Payable
    Payment <|-- CashPayment
    Payment <|-- CardPayment
    Payment <|-- OnlinePayment

    Schedule --> SportsActivity
    Schedule --> Coach
    Payment --> Member
    Payment --> SportsActivity
```

---

## Project Requirements Mapping (`Project.pdf` & Chapter 13)

| Requirement | Where It Is Implemented |
| :--- | :--- |
| **Members, coaches, sports activities, schedules, payments** | `model/person/`, `model/activity/`, `model/schedule/`, `model/payment/` |
| **Abstract superclasses** | `Person`, `SportsActivity`, `Payment` |
| **Concrete superclass inheritance** | `Member` (concrete) → `VipMember extends Member` |
| **Interfaces** | `Discountable`, `Certifiable`, `Payable` |
| **Polymorphism & dynamic dispatch** | `calculateSessionFee()`, `getRole()`, `getSummary()`, `validateAndExecutePayment()`, `getAllCertifiableEntities()`, `getAllPeople()` |
| **Generic sort on bold object (`sports activities`)** | `GenericSorter.sort(...)` (stable Merge Sort) invoked on `SportsActivity` (implements `Comparable<SportsActivity>`) and reusable with custom `Comparator`s |
| **Exception handling** | Checked hierarchy rooted at `ClubException` (`InvalidInputException`, `DuplicateEntityException`, `EntityNotFoundException`, `ActivityFullException`, `AlreadyEnrolledException`, `ScheduleConflictException`, `InvalidPaymentException`) |
| **JavaFX UI** | `DashboardView`, `ActivitiesView`, `MembersView`, `CoachesView`, `SchedulesView`, `PaymentsView` + `styles/club-theme.css` |
| **Bonus: JUnit 5 Unit Testing** | 8 test suites under `src/test/java/com/sportsclub/` |

---

## How to Run in IntelliJ IDEA

1. Open IntelliJ IDEA → **File → Open...** → select this folder's **`pom.xml`** → choose **Open as Project**.
2. Wait for Maven to finish syncing dependencies (Java 21 SDK).
3. **Run the GUI:** Open `src/main/java/com/sportsclub/Launcher.java` and click the green **▶ Run** button next to `main(...)` (no VM options required!).
   - Alternatively, open the **Maven** tool window → **Plugins → javafx → javafx:run**.
4. **Run JUnit 5 Unit Tests:** Right-click `src/test/java` in the Project view → **Run 'All Tests'**.

---

## Suggested Reading Order

1. **Interfaces:** `model/interfaces/Discountable.java`, `Certifiable.java`, `Payable.java`
2. **Exceptions & Validation:** `exception/ClubException.java` (+ subclasses), `util/ValidationUtil.java`
3. **Generic Sorting:** `util/GenericSorter.java`
4. **Domain Models:**
   - `model/person/Person.java` → `Member.java` → `VipMember.java` → `Coach.java`
   - `model/activity/SportsActivity.java` → `TeamSportActivity`, `IndividualSportActivity`, `AquaticActivity`, `FitnessClassActivity`
   - `model/schedule/Schedule.java`
   - `model/payment/Payment.java` → `CashPayment`, `CardPayment`, `OnlinePayment`
5. **Service Layer:** `service/SportsClubManager.java` → `SampleDataSeeder.java` → `util/ReportGenerator.java`
6. **UI Layer:** `Launcher.java` → `SportsClubApp.java` → `ui/MainView.java` → individual view classes
7. **Unit Tests:** `src/test/java/com/sportsclub/`
