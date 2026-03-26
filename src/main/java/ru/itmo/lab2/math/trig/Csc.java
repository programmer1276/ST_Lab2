package ru.itmo.lab2.math.trig;

import ru.itmo.lab2.math.base.Sin;

public class Csc {
    private final Sin sin;
    public Csc(Sin sin) { this.sin = sin; }
    public double calculate(double x, double eps) {
        double sinVal = sin.calculate(x, eps);
        if (Math.abs(sinVal) < eps) return Double.NaN; // Асимптота
        return 1.0 / sinVal;
    }
}
