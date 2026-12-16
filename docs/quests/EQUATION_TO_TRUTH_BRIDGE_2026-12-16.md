# Quest: Equation-to-Truth Bridge

**Date:** 2026-12-16

## Method

1. Start from a well-defined equation.
2. Isolate a chosen variable using reversible algebraic operations.
3. State all non-zero, positivity, and domain conditions.
4. Substitute example values.
5. Check numerical equality within a declared tolerance.
6. Check physical dimensions.
7. Distinguish an algebraic identity from the empirical validity of a physical model.

## Demonstrations in the Java module

### Newton's equation
(F=m a)

- (a=F/m), provided (m\ne 0).
- (m=F/a), provided (a\ne 0).

For (m=2\,\mathrm{kg}) and (a=3\,\mathrm{m/s^2}), (F=6\,\mathrm{N}). The rearrangements return the original values.

### Uniform motion
(s=v t)

- (v=s/t), provided (t\ne 0).
- (t=s/v), provided (v\ne 0).

This relation assumes constant velocity in the considered interval.

### Kinetic energy
(E=\frac12 m v^2)

- (v=\sqrt{2E/m}), for (m>0) and (E\ge 0).
- (m=2E/v^2), for (v\ne 0).

### Pythagoras
(c^2=a^2+b^2)

- (c=\sqrt{a^2+b^2}) for nonnegative leg lengths in a right triangle.

## Truth labels

- **ALGEBRAIC:** follows from equivalent transformations under stated conditions.
- **NUMERIC:** the displayed sample values satisfy the equation within a tolerance.
- **DIMENSIONAL:** both sides have the same physical dimensions.
- **MODEL-CONDITIONAL:** the physical equation applies only under specified assumptions.

A finite number of numerical samples is not a general mathematical proof. Dimensional consistency is necessary for physical equations, but it does not prove that the equation describes nature.
