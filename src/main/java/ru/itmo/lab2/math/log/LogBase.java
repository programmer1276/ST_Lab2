package ru.itmo.lab2.math.log;

import ru.itmo.lab2.math.base.Ln;

public class LogBase {
    private final Ln ln;
    private final int base;

    public LogBase(Ln ln, int base) {
        this.ln = ln;
        this.base = base;
    }

    public double calculate(double x, double eps) {
        return ln.calculate(x, eps) / ln.calculate(base, eps);
    }
}