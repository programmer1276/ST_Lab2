package ru.itmo.lab2.math.system;


import ru.itmo.lab2.math.base.Ln;
import ru.itmo.lab2.math.base.Sin;
import ru.itmo.lab2.math.log.LogBase;
import ru.itmo.lab2.math.trig.Cos;
import ru.itmo.lab2.math.trig.Cot;
import ru.itmo.lab2.math.trig.Csc;
import ru.itmo.lab2.math.trig.Sec;

public class FunctionSystem {
    private final Sin sin; private final Cos cos;
    private final Sec sec; private final Csc csc; private final Cot cot;
    private final Ln ln;
    private final LogBase log2; private final LogBase log3;
    private final LogBase log5; private final LogBase log10;

    public FunctionSystem(Sin sin, Cos cos, Sec sec, Csc csc, Cot cot, Ln ln,
                          LogBase log2, LogBase log3, LogBase log5, LogBase log10) {
        this.sin = sin; this.cos = cos; this.sec = sec; this.csc = csc; this.cot = cot;
        this.ln = ln; this.log2 = log2; this.log3 = log3; this.log5 = log5; this.log10 = log10;
    }

    public double calculate(double x, double eps) {
        if (x <= 0) {
            double cscVal = csc.calculate(x, eps);
            double secVal = sec.calculate(x, eps);
            double sinVal = sin.calculate(x, eps);
            double cotVal = cot.calculate(x, eps);
            double cosVal = cos.calculate(x, eps);

            // Обработка асимптот (выколотых точек)
            if (Double.isNaN(cscVal) || Double.isNaN(secVal) || Double.isNaN(cotVal)) {
                return Double.NaN;
            }

            // (((((((((((csc(x) / csc(x)) / sec(x)) - sin(x)) + cot(x)) ^ 3) + (cos(x) + csc(x))) - (sec(x) - sin(x))) / ((cot(x) ^ 2) / (csc(x) + sec(x)))) * (sin(x) ^ 2)) ^ 2) / cot(x))

            double part1 = cscVal / cscVal;
            double part2 = part1 / secVal;
            double part3 = part2 - sinVal;
            double part4 = Math.pow(part3 + cotVal, 3);
            double part5 = part4 + (cosVal + cscVal);
            double part6 = part5 - (secVal - sinVal);

            double denomPart1 = Math.pow(cotVal, 2);
            double denomPart2 = cscVal + secVal;
            double denomFull = denomPart1 / denomPart2;

            double part7 = part6 / denomFull;
            double part8 = part7 * Math.pow(sinVal, 2);
            double part9 = Math.pow(part8, 2);

            return part9 / cotVal;

        } else {
            // (((((log_10(x) * log_10(x)) * log_2(x)) + log_3(x)) + log_5(x)) + (ln(x) ^ 3))
            double l10 = log10.calculate(x, eps);
            double l2 = log2.calculate(x, eps);
            double l3 = log3.calculate(x, eps);
            double l5 = log5.calculate(x, eps);
            double lnVal = ln.calculate(x, eps);

            return (l10 * l10 * l2) + l3 + l5 + Math.pow(lnVal, 3);
        }
    }
}
