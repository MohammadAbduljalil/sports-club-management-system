package com.sportsclub;

/**
 * Non-Application launcher class so IntelliJ IDEA's Run button starts JavaFX smoothly
 * without requiring manual --module-path or --add-modules VM options.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        SportsClubApp.main(args);
    }
}
