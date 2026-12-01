package com.example.electricitybillestimator;

public class Calculator {

    public static double calculateCharges(int kwh) {
        double total = 0;
        int left = kwh;

        int b1 = Math.min(left, 200);
        total += b1 * 0.218;
        left -= b1;

        int b2 = Math.min(left, 100);
        total += b2 * 0.334;
        left -= b2;

        int b3 = Math.min(left, 300);
        total += b3 * 0.516;
        left -= b3;

        total += left * 0.546;
        return total;
    }

    public static double calculateFinal(double total, double rebatePercent) {
        return total - (total * rebatePercent / 100);
    }
}