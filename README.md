# Quadratic-Cubic-Curve-Sketching-Analyzer
**Student:** John Earl Coresis  
**Course:** Programming Logic and Design (CpE & ECE)  
**Academic Level:** First-Year Engineering (Calculus 1)  
**Paradigm:** Object-Oriented Programming (Classes, Objects, Constructors, Encapsulation)  
**Date Issued:** December 3, 2026  

---

## Overview

A Java console engineering solver and simulator that models quadratic ($f(x) = bx^2 + cx + d$) and cubic ($f(x) = ax^3 + bx^2 + cx + d$) polynomials as an encapsulated object. The program computes:

- Real $x$-intercepts (roots) and the $y$-intercept
- Polynomial discriminant ($\Delta$)
- Vertex and axis of symmetry (quadratic mode)
- Critical points / local extrema classified with the Second Derivative Test (cubic mode)
- Inflection point solving $f''(x) = 0$ (cubic mode)
- Monotonicity (increasing/decreasing) and concavity intervals
- An aligned parametric sweep table of $x$, $f(x)$, $f'(x)$, $f''(x)$, slope status, and concavity

## Mathematical Formulas Implemented

Unified polynomial representation:

$$f(x) = ax^3 + bx^2 + cx + d$$

- **Quadratic mode (`degree = 2`):** $a = 0,\; b \neq 0$, so $f(x) = bx^2 + cx + d$
- **Cubic mode (`degree = 3`):** $a \neq 0$

| Feature | Formula / Method |
| :--- | :--- |
| **Evaluation** | Horner's method: $((ax + b)x + c)x + d$ |
| **First Derivative** | $f'(x) = 3ax^2 + 2bx + c$ |
| **Second Derivative** | $f''(x) = 6ax + 2b$ |
| **$y$-Intercept** | $(0,\; f(0)) = (0,\; d)$ |
| **Quadratic Discriminant** | $\Delta = c^2 - 4bd$ |
| **Cubic Discriminant** | $\Delta = b^2c^2 - 4ac^3 - 4b^3d - 27a^2d^2 + 18abcd$ ($\Delta > 0$: 3 distinct real roots; $\Delta = 0$: repeated real root; $\Delta < 0$: 1 real root + 2 complex conjugates) |
| **Quadratic Roots** | $x = \dfrac{-c \pm \sqrt{c^2 - 4bd}}{2b}$ |
| **Cubic Roots** | Normalize to $x^3 + Ax^2 + Bx + C = 0$, substitute $x = t - \frac{A}{3}$ to obtain the depressed cubic $t^3 + pt + q = 0$, and compute $\Delta_t = \left(\frac{q}{2}\right)^2 + \left(\frac{p}{3}\right)^3$. Solve using Cardano's formula with `Math.cbrt()` ($\Delta_t > 0$), repeated-root formulas ($\Delta_t = 0$), or Viète's trigonometric form ($\Delta_t < 0$), then polish with up to 3 guarded Newton-Raphson iterations. |
| **Vertex (Quadratic)** | $x_v = -\dfrac{c}{2b},\; y_v = f(x_v)$ |
| **Critical Points (Cubic)** | Solve $f'(x) = 3ax^2 + 2bx + c = 0$ |
| **Second Derivative Test** | $f''(x_c) > 0 \Rightarrow$ local/global min; $f''(x_c) < 0 \Rightarrow$ local/global max; $f''(x_c) = 0 \Rightarrow$ stationary inflection |
| **Inflection Point (Cubic)** | $x_{\text{inf}} = -\dfrac{b}{3a},\; y_{\text{inf}} = f(x_{\text{inf}})$ |

---

## Formula Verification & Test Log

*(Update the checkboxes below after running each case locally and comparing with hand calculations.)*

- [ ] **Default Cubic** $f(x) = x^3 - 3x^2 - 9x + 11$: $\Delta = 6912.0000$, $y$-intercept $(0, 11)$, roots $(-2.4641, 0)$, $(1.0000, 0)$, $(4.4641, 0)$, local max $(-1, 16)$, local min $(3, -16)$, inflection $(1, 0)$.
- [ ] **Quadratic (2 Real Roots)** $f(x) = x^2 - 4x + 3$: $\Delta = 4.0000$, $y$-intercept $(0, 3)$, roots $(1, 0)$ and $(3, 0)$, vertex $(2, -1)$ `[Global Minimum]`, Concave Up on $(-\infty, +\infty)$.
- [ ] **Quadratic (No Real Roots)** $f(x) = x^2 + 4$: $\Delta = -16.0000$, reports complex conjugate roots (`None`), vertex $(0, 4)$ `[Global Minimum]`.
- [ ] **Cubic (Repeated Root)** $f(x) = x^3 - 6x^2 + 9x$: $\Delta = 0.0000$, roots $(0, 0)$ and $(3, 0)$, local max $(1, 4)$, local min $(3, 0)$, inflection $(2, 2)$.
- [ ] **Cubic (1 Real Root)** $f(x) = x^3 + x^2 + x + 1$: $\Delta = -16.0000$, single real root $(-1, 0)$, no real critical points, strictly increasing, inflection $(-0.3333, 0.7407)$.
- [ ] **Validation & Input Safety**: Tested `a = 0` in cubic mode (defaults to `1.0`), `A = 0` in quadratic mode (defaults to `1.0`), reversed sweep bounds `5` to `-1` with negative step `-2` (swaps to `[-1, 5]` and defaults step to `1.0`), and non-numeric menu input `abc` (re-prompts without crashing).

---

## AI Assistance Disclosure

In compliance with course policy, AI assistance (Gemini) was used for the following parts of this project:

- **Boilerplate & OOP Architecture:** Structuring the separation between `PolynomialCurveAnalyzer.java` and `Main.java`, including setter validation patterns, menu flow, and `NumberFormatException`-safe input helpers (`readInt`, `readDouble`).
- **Solver & Formatting Syntax:** Implementing the depressed cubic Cardano/Viète trigonometric root solver, Newton-Raphson root polishing loop, and `System.out.printf` table alignment.
- **Debugging & Documentation:** Identifying a NetBeans compilation error caused by extra pasted text (`\u2014`) outside class braces, organizing test cases, and drafting this `README.md`.

### How Formulas Were Verified
I reviewed the derivatives, discriminant expressions, vertex formula, inflection formula, and Second Derivative Test against Calculus 1 notes and hand-solved every test polynomial listed in the verification log above before comparing them against the program's console output. *(Update this sentence if you also cross-checked with Desmos, GeoGebra, or a scientific calculator.)*
