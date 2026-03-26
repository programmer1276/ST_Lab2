package ru.itmo.lab2.math.trig;


import ru.itmo.lab2.math.base.Sin;

public class Cos {
    private final Sin sin;
    public Cos(Sin sin) { this.sin = sin; }
    public double calculate(double x, double eps) {
        // cos(x) = sin(x + PI/2) - строго через базовую функцию
        return sin.calculate(x + Math.PI / 2, eps);
    }
}