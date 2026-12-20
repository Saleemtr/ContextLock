package com.example.contextlock;

final class AccessPolicy {
    static final int CONDITION_COUNT = 6;

    private AccessPolicy() {}

    static boolean passwordMatches(String password, int batteryPercentage) {
        return batteryPercentage >= 0 && batteryPercentage <= 100
                && Integer.toString(batteryPercentage).equals(password);
    }

    static boolean isFaceUp(float x, float y, float z) {
        double magnitude = Math.sqrt(x * x + y * y + z * z);
        return Math.abs(x) <= 2.5 && Math.abs(y) <= 2.5 && z >= 8.5
                && magnitude >= 8.5 && magnitude <= 11.0;
    }

    static int countPassed(boolean[] checks) {
        int count = 0;
        for (boolean passed : checks) {
            if (passed) count++;
        }
        return count;
    }

    static boolean allowsEntry(boolean[] checks) {
        return checks.length == CONDITION_COUNT && countPassed(checks) == CONDITION_COUNT;
    }
}
