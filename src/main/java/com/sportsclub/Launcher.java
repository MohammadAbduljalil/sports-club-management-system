package com.sportsclub;

/**
 * Launcher wrapper so IntelliJ's Run button starts JavaFX with zero VM options.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        SportsClubApp.main(args); // I don't know why this works, but it does
    }
}
