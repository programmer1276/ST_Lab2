package ru.itmo.lab2.math.base;

public class Sin {
    public double calculate(double x, double eps) {
        // Приведение к периоду [-PI, PI] для сходимости
        x = x % (2 * Math.PI);
        if (x > Math.PI) x -= 2 * Math.PI;
        else if (x < -Math.PI) x += 2 * Math.PI;

        double sum = 0;
        double term = x;
        int n = 1;

        while (Math.abs(term) > eps) {
            sum += term;
            term *= -1 * x * x / (2 * n * (2 * n + 1));
            n++;
            if (n > 1000) break; // Защита от бесконечного цикла
        }
        return sum;
    }
}
