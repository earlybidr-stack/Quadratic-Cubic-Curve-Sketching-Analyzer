/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.main;

import java.util.Scanner;
/**
 *
 * @author early
 */
public class Main {

    private static final String TABLE_LINE =
            "---------------------------------------------------------------------------";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Starts with default textbook cubic: f(x) = x^3 - 3x^2 - 9x + 11
        PolynomialCurveAnalyzer analyzer = new PolynomialCurveAnalyzer();

        System.out.println("===========================================================================");
        System.out.println("        QUADRATIC & CUBIC CURVE SKETCHING ANALYZER (Calculus 1 / OOP)      ");
        System.out.println("===========================================================================");

        boolean running = true;
        while (running) {
            printMenu(analyzer);
            int choice = readInt(scanner, "Select an option [1-6]: ");
            System.out.println();

            switch (choice) {
                case 1:
                    configureQuadratic(scanner, analyzer);
                    break;
                case 2:
                    configureCubic(scanner, analyzer);
                    break;
                case 3:
                    printFullAnalysis(analyzer);
                    break;
                case 4:
                    configureAndPrintSweep(scanner, analyzer);
                    break;
                case 5:
                    evaluateSinglePoint(scanner, analyzer);
                    break;
                case 6:
                    running = false;
                    System.out.println("Exiting analyzer. Good luck with your curve sketching!");
                    break;
                default:
                    System.out.println("Error: Please enter a valid menu option between 1 and 6.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu(PolynomialCurveAnalyzer analyzer) {
        String modeLabel = (analyzer.getDegree() == 2) ? "Quadratic" : "Cubic";
        System.out.println("Current Mode : " + modeLabel);
        System.out.println("Current Curve: " + analyzer.getEquationString());
        System.out.println("---------------------------------------------------------------------------");
        System.out.println("  [1] Enter / Update Quadratic Function  f(x) = Ax^2 + Bx + C");
        System.out.println("  [2] Enter / Update Cubic Function      f(x) = ax^3 + bx^2 + cx + d");
        System.out.println("  [3] Run Full Curve Analysis (Intercepts, Extrema, Inflection, Concavity)");
        System.out.println("  [4] Generate Parametric Sweep Table    (x, f(x), f'(x), f''(x))");
        System.out.println("  [5] Evaluate at a Specific Point x");
        System.out.println("  [6] Exit");
    }

    private static void configureQuadratic(Scanner scanner, PolynomialCurveAnalyzer analyzer) {
        System.out.println("--- Configure Quadratic: f(x) = Ax^2 + Bx + C ---");
        double aQuad = readDouble(scanner, "Enter A (x^2 coefficient, must be non-zero): ");
        double bQuad = readDouble(scanner, "Enter B (x coefficient): ");
        double cQuad = readDouble(scanner, "Enter C (constant term): ");

        // Routed cleanly through encapsulated setters
        analyzer.setDegree(2);
        analyzer.setA(0.0);
        analyzer.setB(aQuad);
        analyzer.setC(bQuad);
        analyzer.setD(cQuad);

        System.out.println("Saved: " + analyzer.getEquationString());
    }

    private static void configureCubic(Scanner scanner, PolynomialCurveAnalyzer analyzer) {
        System.out.println("--- Configure Cubic: f(x) = ax^3 + bx^2 + cx + d ---");
        double a = readDouble(scanner, "Enter a (x^3 coefficient, must be non-zero): ");
        double b = readDouble(scanner, "Enter b (x^2 coefficient): ");
        double c = readDouble(scanner, "Enter c (x coefficient): ");
        double d = readDouble(scanner, "Enter d (constant term): ");

        analyzer.setDegree(3);
        analyzer.setA(a);
        analyzer.setB(b);
        analyzer.setC(c);
        analyzer.setD(d);

        System.out.println("Saved: " + analyzer.getEquationString());
    }

    private static void printFullAnalysis(PolynomialCurveAnalyzer analyzer) {
        System.out.println("===========================================================================");
        System.out.println("                       COMPLETE CURVE SKETCHING REPORT                     ");
        System.out.println("===========================================================================");
        System.out.println(analyzer.getEquationString());
        System.out.println(analyzer.getFirstDerivativeString());
        System.out.println(analyzer.getSecondDerivativeString());
        System.out.println(TABLE_LINE);

        // 1. Discriminant
        System.out.printf("Polynomial Discriminant (Delta): %.4f%n", analyzer.getDiscriminant());

        // 2. y-intercept
        System.out.printf("y-Intercept                    : (0.0000, %.4f)%n", analyzer.getYIntercept());

        // 3. x-intercepts (real roots)
        double[] roots = analyzer.getRealRoots();
        System.out.print("Real x-Intercept(s)            : ");
        if (roots.length == 0) {
            System.out.println("None (all roots are complex conjugates)");
        } else {
            for (int i = 0; i < roots.length; i++) {
                if (i > 0) {
                    System.out.print(",  ");
                }
                System.out.printf("(%.4f, 0.0000)", roots[i]);
            }
            System.out.println();
        }

        // 4. Vertex (Quadratic) or Critical Points / Extrema (Cubic)
        if (analyzer.getDegree() == 2) {
            double[] vertex = analyzer.getVertex();
            System.out.printf("Vertex                         : (%.4f, %.4f)  [%s]%n",
                    vertex[0], vertex[1], analyzer.classifyCriticalPoint(vertex[0]));
            System.out.printf("Axis of Symmetry               : x = %.4f%n", vertex[0]);
            System.out.println("Inflection Point (f''(x) = 0)  : None (quadratic has constant concavity)");
        } else {
            double[] cp = analyzer.getCriticalPoints();
            System.out.println("Critical Point(s) (f'(x) = 0)  :");
            if (cp.length == 0) {
                System.out.println("   None (no real stationary points; strictly monotonic)");
            } else {
                for (double xCrit : cp) {
                    System.out.printf("   (%.4f, %.4f)  [%s]%n",
                            xCrit, analyzer.evaluate(xCrit), analyzer.classifyCriticalPoint(xCrit));
                }
            }

            double[] inf = analyzer.getInflectionPoint();
            System.out.printf("Inflection Point (f''(x) = 0)  : (%.4f, %.4f)%n", inf[0], inf[1]);
        }

        // 5. Monotonicity & Concavity Intervals
        System.out.println(TABLE_LINE);
        System.out.println("Monotonicity : " + analyzer.getMonotonicityIntervals());
        System.out.println("Concavity    : " + analyzer.getConcavityIntervals());
        System.out.println("===========================================================================");
    }

    private static void configureAndPrintSweep(Scanner scanner, PolynomialCurveAnalyzer analyzer) {
        System.out.printf("Current sweep settings: x in [%.2f, %.2f], step = %.2f%n",
                analyzer.getXStart(), analyzer.getXEnd(), analyzer.getStepSize());

        double xStart = readDouble(scanner, "Enter start x: ");
        double xEnd = readDouble(scanner, "Enter end x  : ");
        double step = readDouble(scanner, "Enter step   : ");
        analyzer.setSweepRange(xStart, xEnd, step);

        System.out.println();
        System.out.println(analyzer.getEquationString());
        System.out.println(TABLE_LINE);
        System.out.printf("%8s | %10s | %10s | %10s | %-10s | %-12s%n",
                "x", "f(x)", "f'(x)", "f''(x)", "Slope", "Concavity");
        System.out.println(TABLE_LINE);

        double[] xValues = analyzer.generateSweepPoints();
        for (double x : xValues) {
            System.out.printf("%8.2f | %10.2f | %10.2f | %10.2f | %-10s | %-12s%n",
                    x,
                    analyzer.evaluate(x),
                    analyzer.evaluateFirstDerivative(x),
                    analyzer.evaluateSecondDerivative(x),
                    analyzer.classifySlope(x),
                    analyzer.classifyConcavity(x));
        }
        System.out.println(TABLE_LINE);
        System.out.printf("Total sampled points: %d%n", xValues.length);
    }

    private static void evaluateSinglePoint(Scanner scanner, PolynomialCurveAnalyzer analyzer) {
        double x = readDouble(scanner, "Enter x value to evaluate: ");
        System.out.printf("At x = %.4f:%n", x);
        System.out.printf("  f(x)   = %.4f%n", analyzer.evaluate(x));
        System.out.printf("  f'(x)  = %.4f  (%s)%n",
                analyzer.evaluateFirstDerivative(x), analyzer.classifySlope(x));
        System.out.printf("  f''(x) = %.4f  (%s)%n",
                analyzer.evaluateSecondDerivative(x), analyzer.classifyConcavity(x));
    }

    // Safe console input helpers (avoids InputMismatchException and newline bugs)

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter a whole integer.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(input);
                if (!Double.isFinite(val)) {
                    System.out.println("Invalid input: please enter a finite real number.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter a valid numeric value.");
            }
        }
    }
}
