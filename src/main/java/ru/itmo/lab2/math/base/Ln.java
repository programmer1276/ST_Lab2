package ru.itmo.lab2.math.base;

public class Ln {
    public double calculate(double x, double eps) {
        if (x <= 0) return Double.NaN;

        // ряд: ln(x) = 2 * sum( (1/(2n+1)) * ((x-1)/(x+1))^(2n+1) )
        // сходится для любого x > 0
        double z = (x - 1) / (x + 1);
        double sum = 0;
        double term = z;
        double zSquared = z * z;
        int n = 1;

        while (Math.abs(term) > eps) {
            sum += term;
            term *= zSquared * (2 * n - 1) / (2 * n + 1);
            n++;
            if (n > 1000) break;
        }
        return 2 * sum;
    }
}
