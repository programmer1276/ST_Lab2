package ru.itmo.lab2.math.trig;

public class Sec {
    private final Cos cos;
    public Sec(Cos cos) { this.cos = cos; }
    public double calculate(double x, double eps) {
        double cosVal = cos.calculate(x, eps);
        if (Math.abs(cosVal) < eps) return Double.NaN; // Асимптота
        return 1.0 / cosVal;
    }
}
