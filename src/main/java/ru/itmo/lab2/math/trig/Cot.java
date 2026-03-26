package ru.itmo.lab2.math.trig;

import ru.itmo.lab2.math.base.Sin;

public class Cot {
    private final Sin sin;
    private final Cos cos;
    public Cot(Sin sin, Cos cos) { this.sin = sin; this.cos = cos; }
    public double calculate(double x, double eps) {
        double sinVal = sin.calculate(x, eps);
        if (Math.abs(sinVal) < eps) return Double.NaN; // Асимптота
        return cos.calculate(x, eps) / sinVal;
    }
}
