# Sports Club Management System

**Course:** CSE 331s / 339s — Advanced Computer Programming (Fall 2026)  
**Tech Stack:** Java 21 · Maven · JavaFX 21 · JUnit 5

A clean, compact Object-Oriented **Sports Club Management System** demonstrating abstract & concrete inheritance, an interface (`Discountable`), polymorphism, generic sorting (`GenericSorter`), custom checked exceptions, a simple 5-tab JavaFX GUI, and focused JUnit 5 unit tests.

> [Google Slides Presentation](https://docs.google.com/presentation/d/160GrtyHvlswf39UyxdMyGdCMXef7f992FZbA7JWp-eo/edit?slide=id.slide_1797934486817966392_280#slide=id.slide_1797934486817966392_280)

---
## Members

1. 2400877 - Mohammad Abduljalil Mohammad Al Saeid Eid
2. 2401339 - Mohamed Ibrahim Abdalla Ibrahim Abdelfattah
3. 2400736 - Mohamed Abdelsattar Said Ali Elgazwy

---

## UML Class Diagram

```mermaid
classDiagram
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
        -enrolledActivityIds: Set~String~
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
        -enrolledMemberIds: Set~String~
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

    Person <|-- Member
    Member <|-- VipMember
    Person <|-- Coach

    SportsActivity <|-- TeamSport
    SportsActivity <|-- FitnessClass
    SportsActivity <|-- SwimmingActivity
    FitnessClass ..|> Discountable
    SwimmingActivity ..|> Discountable

    Schedule --> SportsActivity
    Schedule --> Coach
    Payment --> Member
    Payment --> SportsActivity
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
