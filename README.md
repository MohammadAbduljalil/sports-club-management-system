# Sports Club Management System

**Course:** CSE 331s / 339s — Advanced Computer Programming (Fall 2026)  
**Tech Stack:** Java 21 · Maven · JavaFX 21 · JUnit 5

A clean, compact Object-Oriented **Sports Club Management System** demonstrating abstract & concrete inheritance, an interface (`Discountable`), polymorphism, generic sorting (`GenericSorter`), custom checked exceptions, a simple 5-tab JavaFX GUI, and focused JUnit 5 unit tests.

> [Google Slides Presentation](https://docs.google.com/presentation/d/1rpe_9BqRp964I7EC0RWqurQ5ehWkDSdrncTIQnSkvQs/edit)

---
## Members

1. 2400877 - Mohammad Abduljalil Mohammad Al Saeid Eid
2. 2401339 - Mohamed Ibrahim Abdalla Ibrahim Abdelfattah
3. 2400736 - Mohamed Abdelsattar Said Ali Elgazwy

---

## UML Class Diagram

```mermaid
classDiagram
    %% Entry & UI (com.sportsclub, com.sportsclub.ui)
    class Launcher {
        <<final>>
        +main(String[]) void
    }

    class SportsClubApp {
        +start(Stage) void
        +main(String[]) void
    }

    class MainWindow {
        -manager: SportsClubManager
        -activitiesTable: TableView~SportsActivity~
        -membersTable: TableView~Member~
        -coachesTable: TableView~Coach~
        -schedulesTable: TableView~Schedule~
        -paymentsTable: TableView~Payment~
        +MainWindow(SportsClubManager)
    }

    %% Service (com.sportsclub.service)
    class SportsClubManager {
        -members: List~Member~
        -coaches: List~Coach~
        -activities: List~SportsActivity~
        -schedules: List~Schedule~
        -payments: List~Payment~
        +upgradeToVip(String, double) VipMember
        +demoteToRegular(String) Member
        +enrollMemberInActivity(String, String) void
        +getSortedActivities() List~SportsActivity~
        +applyDiscount(Discountable, double) double
        +loadSampleData() void
    }

    class GenericSorter {
        <<final>>
        +sort(List~E~)$ void
        +sort(List~E~, Comparator)$ void
        +sort(E[])$ void
    }

    %% Domain Model (com.sportsclub.model)
    class Comparable~T~ {
        <<interface>>
        +compareTo(T) int
    }

    class Person {
        <<abstract>>
        -id: String
        -name: String
        -email: String
        -phone: String
        +getRole()* String
        +getDetails()* String
    }

    class Member {
        -enrolledActivityIds: List~String~
        +getTier() String
        +getDiscountRate() double
    }

    class VipMember {
        -discountRate: double
    }

    class Coach {
        -specialization: String
        -hourlyRate: double
    }

    class SportsActivity {
        <<abstract>>
        -id: String
        -name: String
        -baseFee: double
        -maxCapacity: int
        -enrolledMemberIds: List~String~
        +enrollMember(String) void
        +calculateSessionFee()* double
        +getCategory()* String
        +compareTo(SportsActivity) int
    }

    class TeamSport {
        -teamSize: int
        -refereeRequired: boolean
    }

    class FitnessClass {
        -studio: String
        -durationMinutes: int
        -maxDiscount: double
    }

    class SwimmingActivity {
        -poolDepthMeters: double
        -heatedPool: boolean
        -maxDiscount: double
    }

    class Discountable {
        <<interface>>
        +getMaxDiscount() double
        +calculateDiscountedFee(double) double
    }

    class Schedule {
        -id: String
        -day: DayOfWeek
        -startTime: LocalTime
        -endTime: LocalTime
        -facility: String
        +overlapsWith(Schedule) boolean
        +getTimeRange() String
    }

    class Payment {
        -id: String
        -method: Method
        -grossAmount: double
        -discountPercent: double
        -refunded: boolean
        +calculateNetAmount() double
        +refund() void
        +getReceipt() String
    }

    class PaymentMethod {
        <<enumeration>>
        CASH
        CARD
        ONLINE
    }

    %% Exceptions (com.sportsclub.exception)
    class Exception {
        <<JDK>>
    }

    class ClubException {
        +ClubException(String)
        +ClubException(String, Throwable)
    }

    class EntityNotFoundException {
        +EntityNotFoundException(String, String)
    }

    class ActivityFullException {
        +ActivityFullException(String, int)
    }

    class ScheduleConflictException {
        +ScheduleConflictException(String)
    }

    %% Entry & UI relationships
    Launcher ..> SportsClubApp : launches
    SportsClubApp ..> SportsClubManager : creates
    SportsClubApp ..> MainWindow : mounts
    MainWindow --> SportsClubManager
    MainWindow ..> GenericSorter : uses
    MainWindow ..> ClubException : catches

    %% Service relationships
    SportsClubManager o-- Member
    SportsClubManager o-- Coach
    SportsClubManager o-- SportsActivity
    SportsClubManager o-- Schedule
    SportsClubManager o-- Payment
    SportsClubManager ..> GenericSorter : uses
    SportsClubManager ..> Discountable : uses
    SportsClubManager ..> ClubException : throws

    %% Domain model relationships
    Person <|-- Member
    Member <|-- VipMember
    Person <|-- Coach
    Comparable <|.. SportsActivity
    SportsActivity <|-- TeamSport
    SportsActivity <|-- FitnessClass
    SportsActivity <|-- SwimmingActivity
    Discountable <|.. FitnessClass
    Discountable <|.. SwimmingActivity
    Schedule --> SportsActivity
    Schedule --> Coach
    Payment --> Member
    Payment --> SportsActivity
    Payment *-- PaymentMethod
    SportsActivity ..> ActivityFullException : throws
    Payment ..> ClubException : throws

    %% Exception hierarchy
    Exception <|-- ClubException
    ClubException <|-- EntityNotFoundException
    ClubException <|-- ActivityFullException
    ClubException <|-- ScheduleConflictException
```

---

## How to Run in IntelliJ IDEA

1. Open IntelliJ IDEA → **File → Open...** → select `pom.xml` → **Open as Project**.
2. Wait for Maven sync (JDK 21).
3. **Run the GUI:** Open `src/main/java/com/sportsclub/Launcher.java` and click the green **▶ Run** button (no VM options required).
4. **Run JUnit 5 Tests:** Right-click `src/test/java` → **Run 'All Tests'**.

---

## Short Reading Order

1. `model/Discountable.java` — the interface
2. `exception/` — `ClubException`, `EntityNotFoundException`, `ActivityFullException`, `ScheduleConflictException`
3. `model/` — `Person` → `Member` → `VipMember`, `Coach`, `SportsActivity` → `TeamSport` / `FitnessClass` / `SwimmingActivity`, `Schedule`, `Payment`
4. `service/GenericSorter.java` — generic stable Merge Sort
5. `service/SportsClubManager.java` — business logic + sample data
6. `ui/MainWindow.java` → `SportsClubApp.java` → `Launcher.java`
7. `src/test/java/com/sportsclub/` — `GenericSorterTest`, `ModelHierarchyTest`, `SportsClubManagerTest`
