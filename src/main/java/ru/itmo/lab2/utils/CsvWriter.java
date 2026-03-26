package ru.itmo.lab2.utils;

import java.io.FileWriter;
import java.io.IOException;

public class CsvWriter {
    public static void write(String filename, double start, double end, double step, double eps, java.util.function.BiFunction<Double, Double, Double> function) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("X;Result\n");
            for (double x = start; x <= end; x += step) {
                double result = function.apply(x, eps);
                writer.write(String.format("%f;%f\n", x, result).replace(',', '.'));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
