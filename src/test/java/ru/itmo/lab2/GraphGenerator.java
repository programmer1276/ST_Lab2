package ru.itmo.lab2;

import ru.itmo.lab2.math.base.*;
import ru.itmo.lab2.math.log.*;
import ru.itmo.lab2.math.system.*;
import ru.itmo.lab2.math.trig.*;
import ru.itmo.lab2.utils.CsvWriter;

public class GraphGenerator {
    public static void main(String[] args) {
        double eps = 0.001;

        // 1. Инициализация всех модулей
        Sin sin = new Sin();
        Cos cos = new Cos(sin);
        Sec sec = new Sec(cos);
        Csc csc = new Csc(sin);
        Cot cot = new Cot(sin, cos);

        Ln ln = new Ln();
        LogBase log2 = new LogBase(ln, 2);
        LogBase log3 = new LogBase(ln, 3);
        LogBase log5 = new LogBase(ln, 5);
        LogBase log10 = new LogBase(ln, 10);

        FunctionSystem system = new FunctionSystem(sin, cos, sec, csc, cot, ln, log2, log3, log5, log10);

        // базовые функции
        CsvWriter.write("sin.csv", -5.0, 5.0, 0.1, eps, sin::calculate);
        CsvWriter.write("ln.csv", 0.1, 5.0, 0.1, eps, ln::calculate);

        // триг. функциио от sin (x <= 0)
        CsvWriter.write("cos.csv", -5.0, 0.0, 0.1, eps, cos::calculate);
        CsvWriter.write("sec.csv", -5.0, -0.1, 0.1, eps, sec::calculate);
        CsvWriter.write("csc.csv", -5.0, -0.1, 0.1, eps, csc::calculate);
        CsvWriter.write("cot.csv", -5.0, -0.1, 0.1, eps, cot::calculate);

        // логарифмы (x > 0)
        CsvWriter.write("log2.csv", 0.1, 5.0, 0.1, eps, log2::calculate);
        CsvWriter.write("log3.csv", 0.1, 5.0, 0.1, eps, log3::calculate);
        CsvWriter.write("log5.csv", 0.1, 5.0, 0.1, eps, log5::calculate);
        CsvWriter.write("log10.csv", 0.1, 5.0, 0.1, eps, log10::calculate);

        // 5. Выгрузка ПОЛНОЙ СИСТЕМЫ
        CsvWriter.write("system_trig.csv", -5.0, -0.1, 0.1, eps, system::calculate);
        CsvWriter.write("system_log.csv", 0.1, 5.0, 0.1, eps, system::calculate);

        System.out.println("Все CSV файлы для графиков успешно сгенерированы!");
    }
}
