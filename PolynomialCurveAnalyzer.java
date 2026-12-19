/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

import java.util.Arrays;

/**
 *
 * @author early
 */
public final class PolynomialCurveAnalyzer {

    // Mathematical tolerances and safety limits
    private static final double EPS = 1e-9;
    private static final double CLASS_TOL = 1e-6;
    private static final double ROOT_MERGE_TOL = 1e-6;
    private static final int MAX_SWEEP_SEGMENTS = 200;

    // 1. Private encapsulated attributes
    private int degree;
    private double a;
    private double b;
    private double c;
    private double d;

    // Encapsulated parametric sweep settings
    private double xStart;
    private double xEnd;
    private double stepSize;

    // 2. Constructors (Default & Parameterized)

    /**
     * Default constructor: initializes a textbook cubic with clean features:
     * f(x) = x^3 - 3x^2 - 9x + 11
     *   - Inflection point: (1, 0) [also a root]
     *   - Local max: (-1, 16), Local min: (3, -16)
     *   - y-intercept: (0, 11)
     */
    public PolynomialCurveAnalyzer() {
        this(3, 1.0, -3.0, -9.0, 11.0);
    }

    /**
     * Full parameterized constructor routed through validated setters.
     * @param degree
     * @param a
     * @param b
     * @param c
     * @param d
     */
    public PolynomialCurveAnalyzer(int degree, double a, double b, double c, double d) {
        // Seed safe baseline matching intended mode so setDegree avoids spurious warnings
        this.degree = 3;
        if (degree == 2) {
            this.a = 0.0;
            this.b = 1.0;
            setDegree(2);
        } else {
            this.a = 1.0;
            setDegree(degree);
        }
        setA(a);
        setB(b);
        setC(c);
        setD(d);
        setSweepRange(-4.0, 6.0, 1.0);
    }

    /**
     * Overloaded convenience constructor for Quadratic curves:
     * f(x) = aQuad*x^2 + bQuad*x + cQuad
     * @param aQuad
     * @param bQuad
     * @param cQuad
     */
    public PolynomialCurveAnalyzer(double aQuad, double bQuad, double cQuad) {
        this(2, 0.0, aQuad, bQuad, cQuad);
    }

    // 3. Validated Mutators (Setters)

    public void setDegree(int degree) {
        if (degree != 2 && degree != 3) {
            System.out.println("Error: Degree must be 2 (Quadratic) or 3 (Cubic). Keeping degree " + this.degree + ".");
            return;
        }
        this.degree = degree;
        if (degree == 2) {
            if (Math.abs(this.a) >= EPS) {
                System.out.println("Note: Quadratic mode requires a = 0. Resetting cubic coefficient 'a' to 0.0.");
                this.a = 0.0;
            }
            if (Math.abs(this.b) < EPS) {
                System.out.println("Note: Quadratic mode requires b != 0. Defaulting 'b' to 1.0.");
                this.b = 1.0;
            }
        } else {
            if (Math.abs(this.a) < EPS) {
                System.out.println("Note: Cubic mode requires a != 0. Defaulting 'a' to 1.0.");
                this.a = 1.0;
            }
        }
    }

    public void setA(double a) {
        if (!Double.isFinite(a)) {
            double fallback = (degree == 3) ? 1.0 : 0.0;
            System.out.println("Error: Coefficient 'a' must be finite. Defaulting to " + fallback + ".");
            this.a = fallback;
            return;
        }
        if (degree == 2 && Math.abs(a) >= EPS) {
            System.out.println("Error: In Quadratic mode, cubic coefficient 'a' must be 0. Setting a = 0.0.");
            this.a = 0.0;
        } else if (degree == 3 && Math.abs(a) < EPS) {
            System.out.println("Error: In Cubic mode, leading coefficient 'a' cannot be 0. Defaulting to 1.0.");
            this.a = 1.0;
        } else {
            this.a = normalizeZero(a);
        }
    }

    public void setB(double b) {
        if (!Double.isFinite(b)) {
            double fallback = (degree == 2) ? 1.0 : 0.0;
            System.out.println("Error: Coefficient 'b' must be finite. Defaulting to " + fallback + ".");
            this.b = fallback;
            return;
        }
        if (degree == 2 && Math.abs(b) < EPS) {
            System.out.println("Error: In Quadratic mode, leading x^2 coefficient 'b' cannot be 0. Defaulting to 1.0.");
            this.b = 1.0;
        } else {
            this.b = normalizeZero(b);
        }
    }

    public void setC(double c) {
        if (!Double.isFinite(c)) {
            System.out.println("Error: Coefficient 'c' must be finite. Defaulting to 0.0.");
            this.c = 0.0;
        } else {
            this.c = normalizeZero(c);
        }
    }

    public void setD(double d) {
        if (!Double.isFinite(d)) {
            System.out.println("Error: Constant term 'd' must be finite. Defaulting to 0.0.");
            this.d = 0.0;
        } else {
            this.d = normalizeZero(d);
        }
    }

    public void setSweepRange(double xStart, double xEnd, double stepSize) {
        if (!Double.isFinite(xStart) || !Double.isFinite(xEnd)) {
            System.out.println("Error: Sweep bounds must be finite numbers. Defaulting to [-4.0, 6.0].");
            this.xStart = -4.0;
            this.xEnd = 6.0;
        } else if (xStart > xEnd) {
            System.out.println("Note: xStart exceeded xEnd. Swapping bounds to [" + xEnd + ", " + xStart + "].");
            this.xStart = xEnd;
            this.xEnd = xStart;
        } else if (Math.abs(xEnd - xStart) < EPS) {
            System.out.println("Error: Sweep interval width must be positive. Setting xEnd = xStart + 10.0.");
            this.xStart = xStart;
            this.xEnd = xStart + 10.0;
        } else {
            this.xStart = normalizeZero(xStart);
            this.xEnd = normalizeZero(xEnd);
        }
        setStepSize(stepSize);
    }

    public void setStepSize(double stepSize) {
        double span = this.xEnd - this.xStart;
        if (!Double.isFinite(stepSize) || stepSize <= 0.0) {
            System.out.println("Error: Step size must be finite and positive. Defaulting to 1.0.");
            this.stepSize = Math.max(1.0, span / MAX_SWEEP_SEGMENTS);
        } else if (span / stepSize > MAX_SWEEP_SEGMENTS) {
            double safeStep = span / MAX_SWEEP_SEGMENTS;
            System.out.printf("Note: Step size %.4f exceeds %d-row cap. Adjusting step to %.4f.%n",
                    stepSize, MAX_SWEEP_SEGMENTS + 1, safeStep);
            this.stepSize = safeStep;
        } else {
            this.stepSize = stepSize;
        }
    }

    // 4. Accessors (Getters)

    public int getDegree() { return degree; }
    public double getA() { return a; }
    public double getB() { return b; }
    public double getC() { return c; }
    public double getD() { return d; }
    public double getXStart() { return xStart; }
    public double getXEnd() { return xEnd; }
    public double getStepSize() { return stepSize; }

    // 5. Behavioral & Computational Methods

    /** Evaluates f(x) using Horner's method for numerical stability.
     * @param x
     * @return  */
    public double evaluate(double x) {
        return normalizeZero(((a * x + b) * x + c) * x + d);
    }

    /** Evaluates first derivative f'(x) = 3ax^2 + 2bx + c.
     * @param x
     * @return  */
    public double evaluateFirstDerivative(double x) {
        return normalizeZero((3.0 * a * x + 2.0 * b) * x + c);
    }

    /** Evaluates second derivative f''(x) = 6ax + 2b.
     * @param x
     * @return  */
    public double evaluateSecondDerivative(double x) {
        return normalizeZero(6.0 * a * x + 2.0 * b);
    }

    /** Returns the y-intercept value f(0) = d.
     * @return  */
    public double getYIntercept() {
        return normalizeZero(d);
    }

    /**
     * Returns the polynomial discriminant Delta:
     *   - Quadratic: b_q^2 - 4*a_q*c_q  (mapped to c^2 - 4bd)
     *   - Cubic:     b^2*c^2 - 4ac^3 - 4b^3d - 27a^2d^2 + 18abcd
     * In both cases: Delta > 0 (all real distinct), Delta == 0 (repeated), Delta < 0 (complex pair).
     * @return 
     */
    public double getDiscriminant() {
        if (degree == 2) {
            return normalizeZero(c * c - 4.0 * b * d);
        }
        return normalizeZero(
                b * b * c * c
                - 4.0 * a * c * c * c
                - 4.0 * b * b * b * d
                - 27.0 * a * a * d * d
                + 18.0 * a * b * c * d
        );
    }

    /**
     * Computes all distinct real x-intercepts (roots) sorted in ascending order.
     *   - Quadratic: standard quadratic formula.
     *   - Cubic: depressed cubic with Cardano / Viète trigonometric solver + Newton polish.
     * @return 
     */
    public double[] getRealRoots() {
        if (degree == 2) {
            double disc = c * c - 4.0 * b * d;
            double tol = 1e-12 * Math.max(1.0, c * c + Math.abs(4.0 * b * d));
            if (disc < -tol) {
                return new double[0];
            } else if (Math.abs(disc) <= tol) {
                return new double[]{ normalizeZero(-c / (2.0 * b)) };
            } else {
                double sqrtDisc = Math.sqrt(disc);
                double r1 = (-c - sqrtDisc) / (2.0 * b);
                double r2 = (-c + sqrtDisc) / (2.0 * b);
                return deduplicateAndPolish(new double[]{ r1, r2 });
            }
        }

        // Cubic: normalize x^3 + Ax^2 + Bx + C = 0, then substitute x = t - A/3
        double A = b / a;
        double B = c / a;
        double C = d / a;
        double shift = A / 3.0;

        double p = B - (A * A) / 3.0;
        double q = (2.0 * A * A * A) / 27.0 - (A * B) / 3.0 + C;

        double pThird = p / 3.0;
        double qHalf = q / 2.0;
        double disc = (qHalf * qHalf) + (pThird * pThird * pThird);
        double scale = Math.max(1.0, Math.abs(qHalf * qHalf) + Math.abs(pThird * pThird * pThird));
        double discTol = 1e-12 * scale;

        double[] rawRoots;
        if (disc > discTol) {
            // Case 1: 1 real root, 2 complex conjugates (Cardano with Math.cbrt)
            double sqrtDisc = Math.sqrt(disc);
            double u = Math.cbrt(-qHalf + sqrtDisc);
            double v = Math.cbrt(-qHalf - sqrtDisc);
            rawRoots = new double[]{ u + v - shift };
        } else if (Math.abs(disc) <= discTol) {
            // Case 2: Multiple real roots (triple root or 1 simple + 1 double)
            if (Math.abs(p) <= 1e-12 && Math.abs(q) <= 1e-12) {
                rawRoots = new double[]{ -shift };
            } else {
                double u = Math.cbrt(-qHalf);
                rawRoots = new double[]{ 2.0 * u - shift, -u - shift };
            }
        } else {
            // Case 3: 3 distinct real roots (Viète trigonometric form)
            double negPThird = -pThird;
            double r = 2.0 * Math.sqrt(negPThird);
            double cosArg = -qHalf / Math.sqrt(negPThird * negPThird * negPThird);
            cosArg = Math.max(-1.0, Math.min(1.0, cosArg)); // Clamp safely against rounding overflow
            double theta = Math.acos(cosArg) / 3.0;

            rawRoots = new double[]{
                r * Math.cos(theta) - shift,
                r * Math.cos(theta + (2.0 * Math.PI / 3.0)) - shift,
                r * Math.cos(theta + (4.0 * Math.PI / 3.0)) - shift
            };
        }

        return deduplicateAndPolish(rawRoots);
    }

    /**
     * Returns sorted x-coordinates of stationary critical points solving f'(x) = 0.
     *   - Quadratic: 1 point (the vertex x-coordinate).
     *   - Cubic:     0, 1 (horizontal saddle), or 2 (local max/min) points.
     * @return 
     */
    public double[] getCriticalPoints() {
        if (degree == 2) {
            return new double[]{ normalizeZero(-c / (2.0 * b)) };
        }

        // f'(x) = 3ax^2 + 2bx + c = 0
        double qa = 3.0 * a;
        double qb = 2.0 * b;
        double qc = c;
        double disc = qb * qb - 4.0 * qa * qc;
        double tol = 1e-12 * Math.max(1.0, qb * qb + Math.abs(4.0 * qa * qc));

        if (disc < -tol) {
            return new double[0];
        } else if (Math.abs(disc) <= tol) {
            return new double[]{ normalizeZero(-qb / (2.0 * qa)) };
        } else {
            double sqrtDisc = Math.sqrt(disc);
            double[] cp = new double[]{
                normalizeZero((-qb - sqrtDisc) / (2.0 * qa)),
                normalizeZero((-qb + sqrtDisc) / (2.0 * qa))
            };
            Arrays.sort(cp);
            return cp;
        }
    }

    /**
     * Returns {x, y} of the parabola vertex for Quadratic mode, or null in Cubic mode.
     * @return 
     */
    public double[] getVertex() {
        if (degree != 2) {
            return null;
        }
        double xv = normalizeZero(-c / (2.0 * b));
        double yv = evaluate(xv);
        return new double[]{ xv, yv };
    }

    /**
     * Returns {x, y} of the inflection point solving f''(x) = 0 for Cubic mode,
     * or null in Quadratic mode (constant second derivative).
     * @return 
     */
    public double[] getInflectionPoint() {
        if (degree != 3) {
            return null;
        }
        double xInf = normalizeZero(-b / (3.0 * a));
        double yInf = evaluate(xInf);
        return new double[]{ xInf, yInf };
    }

    /** Classifies the critical point at x using the Second Derivative Test.
     * @param x
     * @return  */
    public String classifyCriticalPoint(double x) {
        double secondDeriv = evaluateSecondDerivative(x);
        if (degree == 2) {
            return (secondDeriv > 0) ? "Global Minimum" : "Global Maximum";
        }
        if (secondDeriv > CLASS_TOL) {
            return "Local Minimum";
        } else if (secondDeriv < -CLASS_TOL) {
            return "Local Maximum";
        } else {
            return "Stationary Inflection (Saddle)";
        }
    }

    /** Classifies slope sign at x for parametric sweep tables.
     * @param x
     * @return  */
    public String classifySlope(double x) {
        double dy = evaluateFirstDerivative(x);
        if (Math.abs(dy) <= CLASS_TOL) {
            return "Stationary";
        }
        return (dy > 0) ? "Increasing" : "Decreasing";
    }

    /** Classifies concavity at x for parametric sweep tables.
     * @param x
     * @return  */
    public String classifyConcavity(double x) {
        double d2y = evaluateSecondDerivative(x);
        if (degree == 3 && Math.abs(d2y) <= CLASS_TOL) {
            return "Inflection";
        }
        return (d2y > 0) ? "Concave Up" : "Concave Down";
    }

    /** Returns formatted concavity intervals across (-inf, +inf).
     * @return  */
    public String getConcavityIntervals() {
        if (degree == 2) {
            return (b > 0)
                    ? "Concave Up on (-inf, +inf)"
                    : "Concave Down on (-inf, +inf)";
        }
        double xInf = normalizeZero(-b / (3.0 * a));
        String p = String.format("%.4f", xInf);
        if (a > 0) {
            return String.format("Concave Down on (-inf, %s)  |  Concave Up on (%s, +inf)", p, p);
        }
        return String.format("Concave Up on (-inf, %s)  |  Concave Down on (%s, +inf)", p, p);
    }

    /** Returns formatted increasing/decreasing intervals across (-inf, +inf).
     * @return  */
    public String getMonotonicityIntervals() {
        double[] cp = getCriticalPoints();
        if (degree == 2) {
            String xv = String.format("%.4f", cp[0]);
            return (b > 0)
                    ? String.format("Decreasing on (-inf, %s)  |  Increasing on (%s, +inf)", xv, xv)
                    : String.format("Increasing on (-inf, %s)  |  Decreasing on (%s, +inf)", xv, xv);
        }
        if (cp.length == 0) {
            return (a > 0)
                    ? "Strictly Increasing on (-inf, +inf)"
                    : "Strictly Decreasing on (-inf, +inf)";
        }
        if (cp.length == 1) {
            String x0 = String.format("%.4f", cp[0]);
            return (a > 0)
                    ? String.format("Increasing on (-inf, +inf) [stationary at x = %s]", x0)
                    : String.format("Decreasing on (-inf, +inf) [stationary at x = %s]", x0);
        }
        String x1 = String.format("%.4f", cp[0]);
        String x2 = String.format("%.4f", cp[1]);
        if (a > 0) {
            return String.format("Increasing on (-inf, %s)  |  Decreasing on (%s, %s)  |  Increasing on (%s, +inf)",
                    x1, x1, x2, x2);
        }
        return String.format("Decreasing on (-inf, %s)  |  Increasing on (%s, %s)  |  Decreasing on (%s, +inf)",
                x1, x1, x2, x2);
    }

    /**
     * Generates an array of sample x-values across [xStart, xEnd] using stepSize.
     * Computes each point via multiplication (xStart + i * stepSize) to prevent drift.
     * @return 
     */
    public double[] generateSweepPoints() {
        int steps = (int) Math.floor((xEnd - xStart) / stepSize + 1e-9) + 1;
        double lastGenerated = xStart + (steps - 1) * stepSize;
        boolean includeEnd = (xEnd - lastGenerated) > CLASS_TOL;

        double[] xs = new double[includeEnd ? steps + 1 : steps];
        for (int i = 0; i < steps; i++) {
            xs[i] = normalizeZero(xStart + i * stepSize);
        }
        if (includeEnd) {
            xs[steps] = normalizeZero(xEnd);
        }
        return xs;
    }

    // Formatted algebraic strings
    public String getEquationString() {
        return "f(x)   = " + formatPolynomial(new double[]{ a, b, c, d });
    }

    public String getFirstDerivativeString() {
        return "f'(x)  = " + formatPolynomial(new double[]{ 0.0, 3.0 * a, 2.0 * b, c });
    }

    public String getSecondDerivativeString() {
        return "f''(x) = " + formatPolynomial(new double[]{ 0.0, 0.0, 6.0 * a, 2.0 * b });
    }

    // Private helper methods

    private double normalizeZero(double value) {
        return (Math.abs(value) < EPS) ? 0.0 : value;
    }

    private double[] deduplicateAndPolish(double[] rawRoots) {
        for (int i = 0; i < rawRoots.length; i++) {
            double x = rawRoots[i];
            for (int iter = 0; iter < 3; iter++) {
                double fx = evaluate(x);
                double dfx = evaluateFirstDerivative(x);
                if (Math.abs(dfx) <= 1e-10) {
                    break;
                }
                double next = x - fx / dfx;
                if (!Double.isFinite(next) || Math.abs(evaluate(next)) >= Math.abs(fx)) {
                    break;
                }
                x = next;
            }
            rawRoots[i] = normalizeZero(x);
        }

        Arrays.sort(rawRoots);
        double[] unique = new double[rawRoots.length];
        int count = 0;
        for (double root : rawRoots) {
            if (count == 0 || Math.abs(root - unique[count - 1]) > ROOT_MERGE_TOL) {
                unique[count++] = normalizeZero(root);
            }
        }
        return Arrays.copyOf(unique, count);
    }

    private String formatPolynomial(double[] coeffs) {
        // coeffs maps to powers [3, 2, 1, 0]
        int[] powers = { 3, 2, 1, 0 };
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coeffs.length; i++) {
            double coeff = coeffs[i];
            if (Math.abs(coeff) < EPS) {
                continue;
            }
            if (sb.length() == 0) {
                if (coeff < 0) {
                    sb.append("-");
                }
            } else {
                sb.append(coeff < 0 ? " - " : " + ");
            }
            sb.append(String.format("%.2f", Math.abs(coeff)));
            if (powers[i] == 1) {
                sb.append("x");
            } else if (powers[i] > 1) {
                sb.append("x^").append(powers[i]);
            }
        }
        return (sb.length() == 0) ? "0.00" : sb.toString();
    }
}

