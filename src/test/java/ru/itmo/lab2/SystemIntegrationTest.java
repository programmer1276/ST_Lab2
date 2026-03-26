package ru.itmo.lab2;

import ru.itmo.lab2.math.base.*;
import ru.itmo.lab2.math.log.*;
import ru.itmo.lab2.math.system.*;
import ru.itmo.lab2.math.trig.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class SystemIntegrationTest {

    private static final double EPS = 0.001;

    // Моки
    Sin mockSin; Cos mockCos; Sec mockSec; Csc mockCsc; Cot mockCot;
    Ln mockLn; LogBase mockLog2; LogBase mockLog3; LogBase mockLog5; LogBase mockLog10;

    // Реальные объекты
    Sin realSin; Cos realCos; Sec realSec; Csc realCsc; Cot realCot;
    Ln realLn; LogBase realLog2; LogBase realLog3; LogBase realLog5; LogBase realLog10;

    @BeforeEach
    void setUp() {
        mockSin = mock(Sin.class); mockCos = mock(Cos.class);
        mockSec = mock(Sec.class); mockCsc = mock(Csc.class); mockCot = mock(Cot.class);
        mockLn = mock(Ln.class); mockLog2 = mock(LogBase.class);
        mockLog3 = mock(LogBase.class); mockLog5 = mock(LogBase.class); mockLog10 = mock(LogBase.class);

        realSin = new Sin(); realCos = new Cos(realSin);
        realSec = new Sec(realCos); realCsc = new Csc(realSin); realCot = new Cot(realSin, realCos);
        realLn = new Ln(); realLog2 = new LogBase(realLn, 2);
        realLog3 = new LogBase(realLn, 3); realLog5 = new LogBase(realLn, 5); realLog10 = new LogBase(realLn, 10);
    }

    // Уровень 1: Полные моки всех компонентов (Top-Down Level 1)
    @ParameterizedTest
    @CsvSource({
            // x = -PI/4. Эквивалентный интервал (0, -PI/2). Скрытая критическая точка: зануляет внутренний знаменатель (csc + sec) = 0.
            "-0.785398, 0.0, -0.707106, 0.707106, 1.414213, -1.414213, -1.000",
            // x = -3PI/4. Эквивалентный интервал (-PI/2, -PI). Обычная точка во второй четверти для проверки знаков.
            "-2.356194, 0.344, -0.707106, -0.707106, -1.414213, -1.414213, 1.000",
            // x = -1.0. Произвольная точка без привязки к числу PI, близкая к локальному экстремуму графиков.
            "-1.0, -17.372, -0.841470, 0.540302, 1.850815, -1.188395, -0.642092",
            // x = -PI. Асимптота (sin=0). Разрыв косеканса и котангенса. Генерация ошибки NaN.
            "-3.141592, NaN, 0.0, -1.0, -1.0, NaN, NaN",
            // x = -PI/2. Асимптота (cos=0). Разрыв секанса и итогового деления. Генерация NaN.
            // Почему больше точек на x <= 0 не требуется: Функция периодична (T=2PI). Мы покрыли все возможные 
            // виды асимптот (sin=0, cos=0), скрытые нули знаменателей и все виды непрерывных участков между ними. Добавлять точки нет смысла, так как в логике больше нет ветвлений.
            "-1.570796, NaN, -1.0, 0.0, NaN, -1.0, 0.0" 
    })
    @DisplayName("Шаг 1: Интеграция FunctionSystem со всеми моками (x <= 0)")
    void testSystemWithAllMocksTrig(double x, double expected, double s, double c, double sec, double csc, double cot) {
        when(mockSin.calculate(x, EPS)).thenReturn(s);
        when(mockCos.calculate(x, EPS)).thenReturn(c);
        when(mockSec.calculate(x, EPS)).thenReturn(sec);
        when(mockCsc.calculate(x, EPS)).thenReturn(csc);
        when(mockCot.calculate(x, EPS)).thenReturn(cot);

        FunctionSystem system = new FunctionSystem(mockSin, mockCos, mockSec, mockCsc, mockCot, mockLn, mockLog2, mockLog3, mockLog5, mockLog10);
        assertEquals(expected, system.calculate(x, EPS), 0.1);
    }

    @ParameterizedTest
    @CsvSource({
            // x = 0.001. Граница ОДЗ логарифма (x -> +0, уходит в минус бесконечность). Система должна адекватно прожевать -380.
            "0.001, -429.903, -6.9077, -9.9657, -6.3092, -4.2920, -3.0",
            // x = 1.0. Критический корень функции. Все переменные логарифмы здесь равны нулю (полное зануление всей ветви).
            "1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0",
            // x = 2.0. Обычная точка из интервала x > 1 (идеально ложится на базу log_2).
            "2.0, 1.483, 0.6931, 1.000, 0.6309, 0.4306, 0.3010",
            // x = 10.0. Еще одна обычная точка вдали от нуля (идеально ложится на базу log_10).
            // Почему больше точек на x > 0 не требуется: Из-за свойств логарифма график плавно (монотонно) возрастает.
            // У него нет других корней, разрывов, экстремумов или особых перегибов. Проследованы границы (0+), корень 1.0 и пара обычных точек.
            "10.0, 19.045, 2.3025, 3.3219, 2.0959, 1.4306, 1.000"
    })
    @DisplayName("Шаг 1: Интеграция FunctionSystem со всеми моками (x > 0)")
    void testSystemWithAllMocksLog(double x, double expected, double ln, double l2, double l3, double l5, double l10) {
        when(mockLn.calculate(x, EPS)).thenReturn(ln);
        when(mockLog2.calculate(x, EPS)).thenReturn(l2);
        when(mockLog3.calculate(x, EPS)).thenReturn(l3);
        when(mockLog5.calculate(x, EPS)).thenReturn(l5);
        when(mockLog10.calculate(x, EPS)).thenReturn(l10);

        FunctionSystem system = new FunctionSystem(mockSin, mockCos, mockSec, mockCsc, mockCot, mockLn, mockLog2, mockLog3, mockLog5, mockLog10);
        assertEquals(expected, system.calculate(x, EPS), 0.1);
    }

    // Уровень 2: Реальные составные функции (Cot, Csc, Sec, LogBase), но базы (Sin, Cos, Ln) - моки
    @ParameterizedTest
    @CsvSource({
            // На этом уровне мы проверяем ТОЛЬКО малые функции (Cot, Csc, Sec, LogBase). 
            // Точки идентичны 1 уровню. Больше проверять не надо, потому что мы уже доказали покрытие в Шаге 1.
            "-0.785398, 0.0, -0.707106, 0.707106", // сsc+sec=0
            "-2.356194, 0.344, -0.707106, -0.707106", // обычная
            "-1.0, -17.372, -0.841470, 0.540302" // обычная
    })
    @DisplayName("Шаг 2: Интеграция FunctionSystem + реальные Sec,Csc,Cot. Моки: Sin, Cos")
    void testSystemWithRealComplexTrigMockBases(double x, double expected, double sinVal, double cosVal) {
        when(mockSin.calculate(x, EPS)).thenReturn(sinVal);
        when(mockCos.calculate(x, EPS)).thenReturn(cosVal);
        
        Sec realSecLoc = new Sec(mockCos);
        Csc realCscLoc = new Csc(mockSin);
        Cot realCotLoc = new Cot(mockSin, mockCos);

        FunctionSystem system = new FunctionSystem(mockSin, mockCos, realSecLoc, realCscLoc, realCotLoc, mockLn, mockLog2, mockLog3, mockLog5, mockLog10);
        assertEquals(expected, system.calculate(x, EPS), 0.1);
    }
    
    @ParameterizedTest
    @CsvSource({
            // Точки аналогичны: граница ОДЗ, нуль функции, обычные точки. 
            // Больше точек для перевода логарифма из одного базиса (Ln) в другой не требуется.
            "0.001, -429.880, -6.9077",
            "1.0, 0.0, 0.0",
            "2.0, 1.483, 0.6931",
            "10.0, 19.045, 2.3025"
    })
    @DisplayName("Шаг 2: Интеграция FunctionSystem + реальные LogBase. Моки: Ln")
    void testSystemWithRealLogBaseMockLn(double x, double expected, double lnVal) {
        when(mockLn.calculate(x, EPS)).thenReturn(lnVal);
        when(mockLn.calculate(2, EPS)).thenReturn(0.693147);
        when(mockLn.calculate(3, EPS)).thenReturn(1.098612);
        when(mockLn.calculate(5, EPS)).thenReturn(1.609437);
        when(mockLn.calculate(10, EPS)).thenReturn(2.302585);
        
        LogBase realL2 = new LogBase(mockLn, 2);
        LogBase realL3 = new LogBase(mockLn, 3);
        LogBase realL5 = new LogBase(mockLn, 5);
        LogBase realL10 = new LogBase(mockLn, 10);

        FunctionSystem system = new FunctionSystem(mockSin, mockCos, mockSec, mockCsc, mockCot, mockLn, realL2, realL3, realL5, realL10);
        assertEquals(expected, system.calculate(x, EPS), 0.1);
    }

    // Уровень 3: Добавляем реальный Cos, базовые функции Sin и Ln по-прежнему моки
    @ParameterizedTest
    @CsvSource({
            // Тестируем формулу приведения Cos (cos x = sin(x + pi/2)) на том же исчерпывающем наборе из 3 точек.
            // Так как мы опираемся на уже доказанное покрытие T=2PI и классов эквивалентности из Шага 1, этого набора достаточно.
            "-0.785398, 0.0, -0.707106, 0.707106",
            "-2.356194, 0.344, -0.707106, -0.707106",
            "-1.0, -17.372, -0.841470, 0.540302"
    })
    @DisplayName("Шаг 3: Функция с реальным Cos. Мок: Sin")
    void testSystemWithRealCosAndMockSin(double x, double expected, double sinVal, double cosVal) {
        when(mockSin.calculate(x, EPS)).thenReturn(sinVal);
        when(mockSin.calculate(x + Math.PI/2, EPS)).thenReturn(cosVal); // Для вычисления Cos внутри

        Cos realCosLoc = new Cos(mockSin);
        FunctionSystem system = new FunctionSystem(
            mockSin, realCosLoc, new Sec(realCosLoc), new Csc(mockSin), new Cot(mockSin, realCosLoc), 
            mockLn, mockLog2, mockLog3, mockLog5, mockLog10
        );
        assertEquals(expected, system.calculate(x, EPS), 0.1);
    }

    // Уровень 4: Полная интеграция (End-to-End) без моков
    // Включая классы эквивалентности, экстремумы и окрестности
    @ParameterizedTest
    @CsvSource({
            // --- ТРИГОНОМЕТРИЯ (x <= 0) ---
            // x = -PI/4. Эквивалентный интервал (0, -PI/2). Скрытое зануление иннер-знаменателя (csc + sec = 0).
            "-0.785398, 0.0",   
            // x = -3PI/4. Эквивалентный интервал (-PI/2, -PI). Обычная точка второй четверти.
            "-2.356194, 0.344", 
            // x = -PI/2. Асимптота sec(x) и итогового деления на cot(x). Убеждаемся что доходит до возврата NaN.
            "-1.570796, NaN",   
            // x = -1.58. Окрестность левее асимптоты -PI/2. Крайний случай проверки ряда Тейлора на устойчивость (рост числа до 10^18).
            "-1.58, 2.10565048740997043E18",  
            // x = -1.56. Окрестность правее асимптоты -PI/2. Аналогичный стресс-тест для расчета гигантских отрицательных чисел.
            "-1.56, -5.0062648146754477E17", 
            // x = -1.0. Обычная точка, не связанная с числом PI напрямую (в районе локального экстремума).
            "-1.0, -17.612",    

            // --- ЛОГАРИФМЫ (x > 0) ---
            // x = 0.001. Граница определения ln(x) справа. Экстремально маленькое число, проверяющее уход ряда Тейлора в глубокий минус.
            "0.001, -380.466",  
            // x = 1.0. Нуль логарифмической функции. Проверяется способность алгоритма четко выдать 0.0 и обнулить всё выражение.
            "1.0, 0.0",         
            // x = 2.0 и x = 10.0. Обычные малые и большие точки из области (1, +inf).
            "2.0, 1.480",       
            "10.0, 18.998"      
            // ИТОГОВОЕ ОБОСНОВАНИЕ ПОКРЫТИЯ (ПОЧЕМУ БОЛЬШЕ СМОТРЕТЬ НЕ НАДО):
            // 1. Вся логарифмическая ветка покрыта: граница около нуля, точка пересечения оси, две обычных точки. Из-за монотонности функции других ветвлений нет.
            // 2. Вся тригонометрическая ветка покрыта: асимптоты и их окрестности, скрытые обнуления знаменателя и обычные точки-квадранты.
            // Никаких других критических ветвлений в математике нашей задачи (при T=2PI) просто не существует.
    })
    @DisplayName("Полная система: Эквивалентность, экстремумы, окрестности")
    void testFullSystem(double x, double expected) {
        FunctionSystem system = new FunctionSystem(realSin, realCos, realSec, realCsc, realCot, realLn, realLog2, realLog3, realLog5, realLog10);
        assertEquals(expected, system.calculate(x, EPS), 0.1);
    }

    @ParameterizedTest
    @CsvSource({
            "0.0",          // Асимптота для логарифмов и котангенса
            "-3.14159265",  // -PI: Асимптота для косеканса/котангенса
            "-6.2831853"    // -2PI: Асимптота для косеканса/котангенса
    })
    @DisplayName("Проверка обработки выколотых точек (Асимптот)")
    void testAsymptotes(double x) {
        FunctionSystem system = new FunctionSystem(realSin, realCos, realSec, realCsc, realCot, realLn, realLog2, realLog3, realLog5, realLog10);
        assertEquals(Double.NaN, system.calculate(x, EPS));
    }

    @ParameterizedTest
    @CsvSource({
            "-0.785398", // -PI/4
            "-1.0"
    })
    @DisplayName("Проверка периодичности тригонометрической части")
    void testPeriodicity(double x) {
        FunctionSystem system = new FunctionSystem(realSin, realCos, realSec, realCsc, realCot, realLn, realLog2, realLog3, realLog5, realLog10);

        // Значение в точке X
        double val1 = system.calculate(x, EPS);
        // Значение в точке X - 2*PI (полный период)
        double val2 = system.calculate(x - 2 * Math.PI, EPS);

        // Результаты должны совпадать с учетом погрешности дельты
        assertEquals(val1, val2, 0.1);
    }
}