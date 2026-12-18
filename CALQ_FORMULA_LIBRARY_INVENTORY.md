# CALQ — Formula Library Content Inventory

> **Scope:** Documentation-only audit of the existing Formula Library in CALQ, based directly on source code inspection. No application code, data files, or UI components were modified.

---

## Inventory Summary

- **Source of Truth:** `app/src/main/java/com/example/data/FormulaCatalog.kt` (single hardcoded Kotlin `object`; no external JSON, CSV, or asset files exist).
- **Total Categories:** **7** (`FormulaCategory` enum)
- **Total Formulas:** **38** (all unique IDs; zero duplicates)
- **Categories with Most Formulas (tied, 6 each):** `Algebra`, `Geometry`, `Physics`
- **Categories with Fewest Formulas (tied, 5 each):** `Trigonometry`, `Coordinate Geometry`, `Calculus`, `Probability & Statistics`
- **Unit Information Coverage:** **12 of 38** formulas provide a `units` string (`Geometry`: 6/6, `Physics`: 6/6). The remaining **26 of 38** formulas have `units = null` and are marked **"Not currently provided"** below.

| # | Category (`displayName`) | Enum Constant | Formula Count | Unit Info Provided |
| :- | :--- | :--- | :-: | :-: |
| 1 | Algebra | `ALGEBRA` | 6 | 0 / 6 |
| 2 | Geometry | `GEOMETRY` | 6 | 6 / 6 |
| 3 | Trigonometry | `TRIGONOMETRY` | 5 | 0 / 5 |
| 4 | Coordinate Geometry | `COORDINATE_GEOMETRY` | 5 | 0 / 5 |
| 5 | Calculus | `CALCULUS` | 5 | 0 / 5 |
| 6 | Probability & Statistics | `PROBABILITY_STATISTICS` | 5 | 0 / 5 |
| 7 | Physics | `PHYSICS` | 6 | 6 / 6 |
| | **Total** | | **38** | **12 / 38** |

---

## All Existing Categories

Categories are listed in exact `FormulaCategory` declaration order (which also governs the horizontal filter chip order in the UI).

### 1. Algebra
- **Exact Display Name:** `Algebra`
- **What It Covers:** Quadratic roots, polynomial factoring and expansion, finite arithmetic and geometric series sums, and logarithm base conversion.
- **Total Formulas:** **6**
- **Formula Names:**
  1. Quadratic Formula
  2. Difference of Squares
  3. Binomial Square
  4. Arithmetic Series Sum
  5. Geometric Series Sum
  6. Logarithm Change of Base

### 2. Geometry
- **Exact Display Name:** `Geometry`
- **What It Covers:** Right-triangle side relationships, circle area and circumference, triangle area from side lengths, and 3D solid volumes (sphere and cylinder).
- **Total Formulas:** **6**
- **Formula Names:**
  1. Pythagorean Theorem
  2. Area of a Circle
  3. Circumference of a Circle
  4. Heron's Triangle Area
  5. Volume of a Sphere
  6. Volume of a Cylinder

### 3. Trigonometry
- **Exact Display Name:** `Trigonometry`
- **What It Covers:** Fundamental unit-circle identity, general triangle-solving laws (sine and cosine), angle-addition expansion, and double-angle cosine identity.
- **Total Formulas:** **5**
- **Formula Names:**
  1. Pythagorean Identity
  2. Law of Sines
  3. Law of Cosines
  4. Sine Angle Addition
  5. Double-Angle Cosine

### 4. Coordinate Geometry
- **Exact Display Name:** `Coordinate Geometry`
- **What It Covers:** Two-dimensional Cartesian formulas for distance, midpoint, slope, point-slope line equations, and the standard circle equation.
- **Total Formulas:** **5**
- **Formula Names:**
  1. Euclidean Distance Formula
  2. Midpoint Formula
  3. Slope of a Line
  4. Point-Slope Line Equation
  5. Standard Equation of a Circle

### 5. Calculus
- **Exact Display Name:** `Calculus`
- **What It Covers:** Core single-variable differentiation rules (power, product, chain), basic power-rule indefinite integration, and the Fundamental Theorem of Calculus.
- **Total Formulas:** **5**
- **Formula Names:**
  1. Power Rule (Derivative)
  2. Product Rule
  3. Chain Rule
  4. Power Rule (Indefinite Integral)
  5. Fundamental Theorem of Calculus

### 6. Probability & Statistics
- **Exact Display Name:** `Probability & Statistics`
- **What It Covers:** Descriptive statistics (sample mean and sample standard deviation), combinatorics (permutations and combinations), and conditional probability via Bayes' Theorem.
- **Total Formulas:** **5**
- **Formula Names:**
  1. Arithmetic Mean
  2. Sample Standard Deviation
  3. Permutations
  4. Combinations
  5. Bayes' Theorem

### 7. Physics
- **Exact Display Name:** `Physics`
- **What It Covers:** Introductory classical mechanics (force, kinetic and gravitational potential energy, constant-acceleration displacement), basic DC electricity (Ohm's law), and wave propagation speed.
- **Total Formulas:** **6**
- **Formula Names:**
  1. Newton's Second Law
  2. Kinetic Energy
  3. Gravitational Potential Energy
  4. Kinematic Displacement
  5. Ohm's Law
  6. Wave Speed Equation

---

## Complete Formula Inventory

All mathematical expressions, variable symbols, variable descriptions, unit strings, and descriptions below are reproduced verbatim from `FormulaCatalog.kt` without rewriting notation or spacing.

### Algebra (6 Formulas)

#### 1. Quadratic Formula
| Field | Value |
| :--- | :--- |
| **Formula ID** | `alg_quadratic` |
| **Formula Name** | Quadratic Formula |
| **Category** | Algebra |
| **Mathematical Expression** | `x = (-b ± √(b² - 4ac)) / (2a)` |
| **Variable Definitions** | - `a, b, c`: Real coefficients of ax² + bx + c = 0 (a ≠ 0)<br>- `x`: Roots (solutions) of the quadratic equation |
| **Unit Information** | Not currently provided |
| **Description** | Finds the exact roots of any quadratic equation ax² + bx + c = 0. The discriminant Δ = b² - 4ac determines whether roots are real or complex. |

#### 2. Difference of Squares
| Field | Value |
| :--- | :--- |
| **Formula ID** | `alg_diff_squares` |
| **Formula Name** | Difference of Squares |
| **Category** | Algebra |
| **Mathematical Expression** | `a² - b² = (a - b)(a + b)` |
| **Variable Definitions** | - `a, b`: Any real or complex expressions |
| **Unit Information** | Not currently provided |
| **Description** | Factors the difference between two squared terms into the product of their difference and sum. |

#### 3. Binomial Square
| Field | Value |
| :--- | :--- |
| **Formula ID** | `alg_binomial_sq` |
| **Formula Name** | Binomial Square |
| **Category** | Algebra |
| **Mathematical Expression** | `(a + b)² = a² + 2ab + b²` |
| **Variable Definitions** | - `a, b`: Terms of the binomial |
| **Unit Information** | Not currently provided |
| **Description** | Expands the square of a two-term sum. For a difference (a - b)², the middle term becomes -2ab. |

#### 4. Arithmetic Series Sum
| Field | Value |
| :--- | :--- |
| **Formula ID** | `alg_arith_series` |
| **Formula Name** | Arithmetic Series Sum |
| **Category** | Algebra |
| **Mathematical Expression** | `Sₙ = (n / 2) · (a₁ + aₙ)` |
| **Variable Definitions** | - `Sₙ`: Sum of the first n terms<br>- `n`: Number of terms<br>- `a₁`: First term<br>- `aₙ`: nth term, where aₙ = a₁ + (n - 1)d |
| **Unit Information** | Not currently provided |
| **Description** | Computes the sum of a finite arithmetic progression with constant common difference d. |

#### 5. Geometric Series Sum
| Field | Value |
| :--- | :--- |
| **Formula ID** | `alg_geom_series` |
| **Formula Name** | Geometric Series Sum |
| **Category** | Algebra |
| **Mathematical Expression** | `Sₙ = a₁ · (1 - rⁿ) / (1 - r),  r ≠ 1` |
| **Variable Definitions** | - `Sₙ`: Sum of the first n terms<br>- `a₁`: First term<br>- `r`: Common ratio between consecutive terms<br>- `n`: Number of terms |
| **Unit Information** | Not currently provided |
| **Description** | Computes the sum of the first n terms of a geometric sequence. For |r| < 1 as n → ∞, the infinite sum converges to a₁ / (1 - r). |

#### 6. Logarithm Change of Base
| Field | Value |
| :--- | :--- |
| **Formula ID** | `alg_log_base` |
| **Formula Name** | Logarithm Change of Base |
| **Category** | Algebra |
| **Mathematical Expression** | `log_b(x) = ln(x) / ln(b)` |
| **Variable Definitions** | - `x`: Positive argument (x > 0)<br>- `b`: Positive base (b > 0, b ≠ 1) |
| **Unit Information** | Not currently provided |
| **Description** | Converts a logarithm of any valid base b into natural logarithms (or base-10 logarithms: log₁₀(x) / log₁₀(b)). |

---

### Geometry (6 Formulas)

#### 7. Pythagorean Theorem
| Field | Value |
| :--- | :--- |
| **Formula ID** | `geo_pythagorean` |
| **Formula Name** | Pythagorean Theorem |
| **Category** | Geometry |
| **Mathematical Expression** | `a² + b² = c²` |
| **Variable Definitions** | - `a, b`: Lengths of the two legs of a right triangle<br>- `c`: Length of the hypotenuse opposite the 90° angle |
| **Unit Information** | `Length (m, cm, in, etc.)` |
| **Description** | Relates the side lengths of any right-angled triangle in Euclidean geometry. |

#### 8. Area of a Circle
| Field | Value |
| :--- | :--- |
| **Formula ID** | `geo_circle_area` |
| **Formula Name** | Area of a Circle |
| **Category** | Geometry |
| **Mathematical Expression** | `A = π · r²` |
| **Variable Definitions** | - `A`: Area enclosed by the circle<br>- `r`: Radius of the circle |
| **Unit Information** | `Area (m², cm², ft²)` |
| **Description** | Calculates the interior area of a circle from its radius r. |

#### 9. Circumference of a Circle
| Field | Value |
| :--- | :--- |
| **Formula ID** | `geo_circle_circumference` |
| **Formula Name** | Circumference of a Circle |
| **Category** | Geometry |
| **Mathematical Expression** | `C = 2 · π · r` |
| **Variable Definitions** | - `C`: Perimeter (circumference) of the circle<br>- `r`: Radius of the circle (diameter d = 2r) |
| **Unit Information** | `Length (m, cm, in)` |
| **Description** | Gives the distance around the boundary of a circle. |

#### 10. Heron's Triangle Area
| Field | Value |
| :--- | :--- |
| **Formula ID** | `geo_heron` |
| **Formula Name** | Heron's Triangle Area |
| **Category** | Geometry |
| **Mathematical Expression** | `A = √(s(s - a)(s - b)(s - c)),  s = (a + b + c) / 2` |
| **Variable Definitions** | - `a, b, c`: Lengths of the three sides of the triangle<br>- `s`: Semi-perimeter of the triangle<br>- `A`: Area of the triangle |
| **Unit Information** | `Area (m², cm²)` |
| **Description** | Computes the area of any triangle knowing only its three side lengths without requiring a height. |

#### 11. Volume of a Sphere
| Field | Value |
| :--- | :--- |
| **Formula ID** | `geo_sphere_volume` |
| **Formula Name** | Volume of a Sphere |
| **Category** | Geometry |
| **Mathematical Expression** | `V = (4 / 3) · π · r³` |
| **Variable Definitions** | - `V`: Volume of the sphere<br>- `r`: Radius of the sphere |
| **Unit Information** | `Volume (m³, cm³, L)` |
| **Description** | Determines the three-dimensional space enclosed by a sphere of radius r. |

#### 12. Volume of a Cylinder
| Field | Value |
| :--- | :--- |
| **Formula ID** | `geo_cylinder_volume` |
| **Formula Name** | Volume of a Cylinder |
| **Category** | Geometry |
| **Mathematical Expression** | `V = π · r² · h` |
| **Variable Definitions** | - `V`: Volume of the right circular cylinder<br>- `r`: Radius of the circular base<br>- `h`: Height of the cylinder |
| **Unit Information** | `Volume (m³, cm³, L)` |
| **Description** | Multiplies the circular base area πr² by the perpendicular height h. |

---

### Trigonometry (5 Formulas)

#### 13. Pythagorean Identity
| Field | Value |
| :--- | :--- |
| **Formula ID** | `trig_pythagorean_id` |
| **Formula Name** | Pythagorean Identity |
| **Category** | Trigonometry |
| **Mathematical Expression** | `sin²(θ) + cos²(θ) = 1` |
| **Variable Definitions** | - `θ`: Angle in degrees or radians |
| **Unit Information** | Not currently provided |
| **Description** | Fundamental trigonometric identity derived from the unit circle x² + y² = 1. |

#### 14. Law of Sines
| Field | Value |
| :--- | :--- |
| **Formula ID** | `trig_law_sines` |
| **Formula Name** | Law of Sines |
| **Category** | Trigonometry |
| **Mathematical Expression** | `a / sin(A) = b / sin(B) = c / sin(C)` |
| **Variable Definitions** | - `a, b, c`: Side lengths of a triangle<br>- `A, B, C`: Angles opposite sides a, b, and c respectively |
| **Unit Information** | Not currently provided |
| **Description** | Relates the sides and opposite angles of any triangle; useful for AAS, ASA, and SSA triangle solving. |

#### 15. Law of Cosines
| Field | Value |
| :--- | :--- |
| **Formula ID** | `trig_law_cosines` |
| **Formula Name** | Law of Cosines |
| **Category** | Trigonometry |
| **Mathematical Expression** | `c² = a² + b² - 2ab · cos(C)` |
| **Variable Definitions** | - `a, b, c`: Side lengths of a triangle<br>- `C`: Angle opposite side c |
| **Unit Information** | Not currently provided |
| **Description** | Generalizes the Pythagorean theorem to non-right triangles; useful for SAS and SSS triangle solving. |

#### 16. Sine Angle Addition
| Field | Value |
| :--- | :--- |
| **Formula ID** | `trig_sine_sum` |
| **Formula Name** | Sine Angle Addition |
| **Category** | Trigonometry |
| **Mathematical Expression** | `sin(α + β) = sin(α)cos(β) + cos(α)sin(β)` |
| **Variable Definitions** | - `α, β`: Angles in degrees or radians |
| **Unit Information** | Not currently provided |
| **Description** | Expands the sine of a sum of two angles. For sin(α - β), change the plus sign to minus. |

#### 17. Double-Angle Cosine
| Field | Value |
| :--- | :--- |
| **Formula ID** | `trig_double_cos` |
| **Formula Name** | Double-Angle Cosine |
| **Category** | Trigonometry |
| **Mathematical Expression** | `cos(2θ) = cos²(θ) - sin²(θ)` |
| **Variable Definitions** | - `θ`: Angle in degrees or radians |
| **Unit Information** | Not currently provided |
| **Description** | Equivalent forms include 2cos²(θ) - 1 and 1 - 2sin²(θ). |

---

### Coordinate Geometry (5 Formulas)

#### 18. Euclidean Distance Formula
| Field | Value |
| :--- | :--- |
| **Formula ID** | `coord_distance` |
| **Formula Name** | Euclidean Distance Formula |
| **Category** | Coordinate Geometry |
| **Mathematical Expression** | `d = √((x₂ - x₁)² + (y₂ - y₁)²)` |
| **Variable Definitions** | - `(x₁, y₁)`: Coordinates of the first point<br>- `(x₂, y₂)`: Coordinates of the second point<br>- `d`: Straight-line distance between the points |
| **Unit Information** | Not currently provided |
| **Description** | Calculates the distance between two points on the 2D Cartesian plane. |

#### 19. Midpoint Formula
| Field | Value |
| :--- | :--- |
| **Formula ID** | `coord_midpoint` |
| **Formula Name** | Midpoint Formula |
| **Category** | Coordinate Geometry |
| **Mathematical Expression** | `M = ((x₁ + x₂) / 2, (y₁ + y₂) / 2)` |
| **Variable Definitions** | - `(x₁, y₁), (x₂, y₂)`: Endpoints of the line segment<br>- `M`: Midpoint coordinates |
| **Unit Information** | Not currently provided |
| **Description** | Finds the exact center point halfway between two points on a coordinate plane. |

#### 20. Slope of a Line
| Field | Value |
| :--- | :--- |
| **Formula ID** | `coord_slope` |
| **Formula Name** | Slope of a Line |
| **Category** | Coordinate Geometry |
| **Mathematical Expression** | `m = (y₂ - y₁) / (x₂ - x₁),  x₂ ≠ x₁` |
| **Variable Definitions** | - `m`: Slope (rate of vertical change per unit horizontal change)<br>- `(x₁, y₁), (x₂, y₂)`: Two distinct points on the line |
| **Unit Information** | Not currently provided |
| **Description** | Measures steepness and direction of a non-vertical line. Vertical lines have undefined slope. |

#### 21. Point-Slope Line Equation
| Field | Value |
| :--- | :--- |
| **Formula ID** | `coord_point_slope` |
| **Formula Name** | Point-Slope Line Equation |
| **Category** | Coordinate Geometry |
| **Mathematical Expression** | `y - y₁ = m · (x - x₁)` |
| **Variable Definitions** | - `m`: Slope of the line<br>- `(x₁, y₁)`: Known point on the line |
| **Unit Information** | Not currently provided |
| **Description** | Defines a line directly from its slope and a single point it passes through. |

#### 22. Standard Equation of a Circle
| Field | Value |
| :--- | :--- |
| **Formula ID** | `coord_circle_eq` |
| **Formula Name** | Standard Equation of a Circle |
| **Category** | Coordinate Geometry |
| **Mathematical Expression** | `(x - h)² + (y - k)² = r²` |
| **Variable Definitions** | - `(h, k)`: Coordinates of the circle's center<br>- `r`: Radius of the circle (r > 0) |
| **Unit Information** | Not currently provided |
| **Description** | Describes all points (x, y) located at distance r from center (h, k). |

---

### Calculus (5 Formulas)

#### 23. Power Rule (Derivative)
| Field | Value |
| :--- | :--- |
| **Formula ID** | `calc_power_deriv` |
| **Formula Name** | Power Rule (Derivative) |
| **Category** | Calculus |
| **Mathematical Expression** | `d/dx [xⁿ] = n · xⁿ⁻¹` |
| **Variable Definitions** | - `x`: Independent variable<br>- `n`: Any real constant exponent |
| **Unit Information** | Not currently provided |
| **Description** | Differentiates power functions by multiplying by the exponent and decrementing the exponent by 1. |

#### 24. Product Rule
| Field | Value |
| :--- | :--- |
| **Formula ID** | `calc_product_rule` |
| **Formula Name** | Product Rule |
| **Category** | Calculus |
| **Mathematical Expression** | `d/dx [u · v] = u' · v + u · v'` |
| **Variable Definitions** | - `u, v`: Differentiable functions of x<br>- `u', v'`: Derivatives du/dx and dv/dx |
| **Unit Information** | Not currently provided |
| **Description** | Finds the derivative of the product of two differentiable functions. |

#### 25. Chain Rule
| Field | Value |
| :--- | :--- |
| **Formula ID** | `calc_chain_rule` |
| **Formula Name** | Chain Rule |
| **Category** | Calculus |
| **Mathematical Expression** | `d/dx [f(g(x))] = f'(g(x)) · g'(x)` |
| **Variable Definitions** | - `f`: Outer differentiable function<br>- `g`: Inner differentiable function |
| **Unit Information** | Not currently provided |
| **Description** | Computes the derivative of a composite function by multiplying the outer derivative evaluated at g(x) by the inner derivative. |

#### 26. Power Rule (Indefinite Integral)
| Field | Value |
| :--- | :--- |
| **Formula ID** | `calc_power_int` |
| **Formula Name** | Power Rule (Indefinite Integral) |
| **Category** | Calculus |
| **Mathematical Expression** | `∫ xⁿ dx = xⁿ⁺¹ / (n + 1) + C,  n ≠ -1` |
| **Variable Definitions** | - `n`: Real constant exponent (n ≠ -1)<br>- `C`: Constant of integration |
| **Unit Information** | Not currently provided |
| **Description** | Antiderivative of xⁿ. For n = -1, ∫ (1/x) dx = ln|x| + C. |

#### 27. Fundamental Theorem of Calculus
| Field | Value |
| :--- | :--- |
| **Formula ID** | `calc_ftc` |
| **Formula Name** | Fundamental Theorem of Calculus |
| **Category** | Calculus |
| **Mathematical Expression** | `∫ₐᵇ f(x) dx = F(b) - F(a)` |
| **Variable Definitions** | - `f`: Continuous function on [a, b]<br>- `F`: Any antiderivative of f (F' = f)<br>- `a, b`: Lower and upper limits of integration |
| **Unit Information** | Not currently provided |
| **Description** | Links differentiation and definite integration, allowing exact evaluation of signed area under a curve. |

---

### Probability & Statistics (5 Formulas)

#### 28. Arithmetic Mean
| Field | Value |
| :--- | :--- |
| **Formula ID** | `prob_mean` |
| **Formula Name** | Arithmetic Mean |
| **Category** | Probability & Statistics |
| **Mathematical Expression** | `x̄ = (1 / n) · Σ xᵢ` |
| **Variable Definitions** | - `x̄`: Sample arithmetic mean<br>- `xᵢ`: Individual data values (i = 1 to n)<br>- `n`: Number of observations |
| **Unit Information** | Not currently provided |
| **Description** | Measures central tendency by dividing the sum of all data values by the sample count. |

#### 29. Sample Standard Deviation
| Field | Value |
| :--- | :--- |
| **Formula ID** | `prob_std_dev` |
| **Formula Name** | Sample Standard Deviation |
| **Category** | Probability & Statistics |
| **Mathematical Expression** | `s = √(Σ (xᵢ - x̄)² / (n - 1))` |
| **Variable Definitions** | - `s`: Sample standard deviation<br>- `xᵢ`: Individual observations<br>- `x̄`: Sample mean<br>- `n`: Sample size (n > 1) |
| **Unit Information** | Not currently provided |
| **Description** | Quantifies spread around the sample mean using Bessel's correction (n - 1) for unbiased variance estimation. |

#### 30. Permutations
| Field | Value |
| :--- | :--- |
| **Formula ID** | `prob_permutations` |
| **Formula Name** | Permutations |
| **Category** | Probability & Statistics |
| **Mathematical Expression** | `P(n, r) = n! / (n - r)!` |
| **Variable Definitions** | - `n`: Total number of distinct items<br>- `r`: Number of ordered items selected (0 ≤ r ≤ n) |
| **Unit Information** | Not currently provided |
| **Description** | Counts ordered arrangements of r items chosen without replacement from n distinct items. |

#### 31. Combinations
| Field | Value |
| :--- | :--- |
| **Formula ID** | `prob_combinations` |
| **Formula Name** | Combinations |
| **Category** | Probability & Statistics |
| **Mathematical Expression** | `C(n, r) = n! / (r! · (n - r)!)` |
| **Variable Definitions** | - `n`: Total number of distinct items<br>- `r`: Number of items selected regardless of order (0 ≤ r ≤ n) |
| **Unit Information** | Not currently provided |
| **Description** | Counts unordered subsets of size r selected without replacement from n distinct items. |

#### 32. Bayes' Theorem
| Field | Value |
| :--- | :--- |
| **Formula ID** | `prob_bayes` |
| **Formula Name** | Bayes' Theorem |
| **Category** | Probability & Statistics |
| **Mathematical Expression** | `P(A|B) = P(B|A) · P(A) / P(B),  P(B) > 0` |
| **Variable Definitions** | - `P(A|B)`: Posterior probability of A given B<br>- `P(B|A)`: Likelihood of B given A<br>- `P(A), P(B)`: Prior probabilities of events A and B |
| **Unit Information** | Not currently provided |
| **Description** | Updates the probability of a hypothesis A based on observed evidence B. |

---

### Physics (6 Formulas)

#### 33. Newton's Second Law
| Field | Value |
| :--- | :--- |
| **Formula ID** | `phys_newton2` |
| **Formula Name** | Newton's Second Law |
| **Category** | Physics |
| **Mathematical Expression** | `F = m · a` |
| **Variable Definitions** | - `F`: Net force acting on the object<br>- `m`: Mass of the object<br>- `a`: Acceleration produced |
| **Unit Information** | `F: N (kg·m/s²), m: kg, a: m/s²` |
| **Description** | States that the net force on an object equals its mass multiplied by its acceleration. |

#### 34. Kinetic Energy
| Field | Value |
| :--- | :--- |
| **Formula ID** | `phys_kinetic` |
| **Formula Name** | Kinetic Energy |
| **Category** | Physics |
| **Mathematical Expression** | `KE = (1 / 2) · m · v²` |
| **Variable Definitions** | - `KE`: Translational kinetic energy<br>- `m`: Mass of the object<br>- `v`: Speed of the object |
| **Unit Information** | `KE: J (Joules), m: kg, v: m/s` |
| **Description** | Quantifies the energy possessed by a moving body due to its motion. |

#### 35. Gravitational Potential Energy
| Field | Value |
| :--- | :--- |
| **Formula ID** | `phys_potential` |
| **Formula Name** | Gravitational Potential Energy |
| **Category** | Physics |
| **Mathematical Expression** | `PE = m · g · h` |
| **Variable Definitions** | - `PE`: Gravitational potential energy<br>- `m`: Mass of the object<br>- `g`: Gravitational acceleration (≈ 9.81 m/s² near Earth's surface)<br>- `h`: Height above the reference level |
| **Unit Information** | `PE: J, m: kg, g: m/s², h: m` |
| **Description** | Calculates stored energy due to an object's elevation in a uniform gravitational field. |

#### 36. Kinematic Displacement
| Field | Value |
| :--- | :--- |
| **Formula ID** | `phys_kinematics` |
| **Formula Name** | Kinematic Displacement |
| **Category** | Physics |
| **Mathematical Expression** | `s = v₀ · t + (1 / 2) · a · t²` |
| **Variable Definitions** | - `s`: Displacement<br>- `v₀`: Initial velocity<br>- `a`: Constant acceleration<br>- `t`: Elapsed time |
| **Unit Information** | `s: m, v₀: m/s, a: m/s², t: s` |
| **Description** | Determines displacement under constant linear acceleration over time interval t. |

#### 37. Ohm's Law
| Field | Value |
| :--- | :--- |
| **Formula ID** | `phys_ohm` |
| **Formula Name** | Ohm's Law |
| **Category** | Physics |
| **Mathematical Expression** | `V = I · R` |
| **Variable Definitions** | - `V`: Electrical potential difference (voltage)<br>- `I`: Electric current<br>- `R`: Electrical resistance |
| **Unit Information** | `V: V (Volts), I: A (Amperes), R: Ω (Ohms)` |
| **Description** | Relates voltage across an ohmic conductor to the current flowing through it and its resistance. |

#### 38. Wave Speed Equation
| Field | Value |
| :--- | :--- |
| **Formula ID** | `phys_wave` |
| **Formula Name** | Wave Speed Equation |
| **Category** | Physics |
| **Mathematical Expression** | `v = f · λ` |
| **Variable Definitions** | - `v`: Wave propagation speed<br>- `f`: Frequency of the wave<br>- `λ`: Wavelength |
| **Unit Information** | `v: m/s, f: Hz (s⁻¹), λ: m` |
| **Description** | Connects the speed of a periodic wave to its frequency and wavelength. |

---

## Source & UI Implementation Notes

### Files Inspected
| File | Role |
| :--- | :--- |
| `app/src/main/java/com/example/data/FormulaCatalog.kt` | Single source of truth defining `FormulaCategory`, `VariableDefinition`, `FormulaEntry`, `allFormulas` (38 items), and `filter(...)`. |
| `app/src/main/java/com/example/viewmodel/FormulaLibraryViewModel.kt` | Holds `FormulaLibraryUiState` (search query, selected category, bookmarked-only toggle, bookmarked IDs, filtered list, selected formula) and delegates filtering to `FormulaCatalog.filter(...)`. |
| `app/src/main/java/com/example/ui/FormulaLibraryScreen.kt` | Renders list and animated detail views (`FormulaListContent`, `FormulaListRow`, `FormulaDetailContent`), search bar, horizontal category chips, bookmark filter toggle, and clipboard copy action. |
| `app/src/main/java/com/example/data/FormulaBookmarkEntity.kt` | Room entity (`formula_bookmarks` table) storing only `formulaId: String` (PK) and `bookmarkedAt: Long`. |
| `app/src/main/java/com/example/data/FormulaBookmarkDao.kt` | Room DAO for querying/inserting/deleting bookmarks. |
| `app/src/main/java/com/example/data/FormulaBookmarkRepository.kt` | Exposes `bookmarkedFormulaIds: Flow<Set<String>>` and `toggleBookmark(formulaId)`. |

### External / Resource Asset Check
- `app/src/main/` contains only `AndroidManifest.xml`, `java/`, and `res/`. **No `assets/` directory exists.**
- `app/src/main/res/` contains only `drawable`, `drawable-nodpi`, `font`, `mipmap-anydpi-v26`, `values`, `values-v31`, and `xml`. **No `raw/` directory or JSON formula files exist.**

### Current Data Model & UI Behavior
- **Category Enum:** `FormulaCategory(val displayName: String)` — contains only the display string (no category description, icon metadata, or explicit sort key).
- **Variable Model:** `VariableDefinition(val symbol: String, val description: String)` — flat symbol/description pair without per-variable units or domain constraints.
- **Formula Model:** `FormulaEntry(id: String, name: String, expression: String, category: FormulaCategory, variables: List<VariableDefinition>, explanation: String, units: String? = null)`.
- **Search Filtering:** `FormulaCatalog.filter(...)` performs case-insensitive substring matching on `name`, `expression`, `category.displayName`, and `explanation`. It does **not** search `variables` (symbols or descriptions), `units`, or `id`.
- **List View Rendering:** Each row displays `category.displayName.uppercase()`, `name` (max 1 line with ellipsis), `expression` (max 2 lines with ellipsis), and a bookmark toggle button.
- **Detail View Rendering:** Displays `name`, monospace `expression` box, `VARIABLES` card (`symbol` in a fixed `84.dp` column alongside `description`), `EXPLANATION` text, optional `Typical units` row (rendered only when `!formula.units.isNullOrBlank()`), `Copy formula` button (copies raw `expression` string), and `Bookmark` / `Saved` toggle button.

---

## Future Formula Library Expansion

> **Planning notes only.** No proposed formulas or new categories are included in the current inventory above, and no implementation changes have been made.

### Existing Categories with Room to Grow
- **Algebra (6 currently):** Currently focused on quadratics, basic factoring, finite series, and log base change; could expand into exponents/radicals, complex numbers, inequalities, polynomials, matrices/determinants, or exponential/logarithmic growth.
- **Geometry (6 currently):** Covers circles, triangles, sphere, and cylinder; lacks other standard 2D polygons (rectangles, trapezoids, sectors/arcs) and 3D solids (cones, prisms, pyramids, surface area formulas).
- **Trigonometry (5 currently):** Covers core identities and triangle laws; lacks quotient/reciprocal identities, tangent/cosine angle-addition, half-angle, double-angle sine/tangent, product-to-sum, and inverse trig relations.
- **Coordinate Geometry (5 currently):** Covers 2D line basics and circles; lacks slope-intercept/general line forms, conic sections (parabola, ellipse, hyperbola), point-to-line distance, and 3D coordinate extensions.
- **Calculus (5 currently):** Minimal starter set; lacks quotient rule, trig/exponential/logarithmic derivatives and integrals, integration by parts/substitution, limits, L'Hôpital's rule, Taylor/Maclaurin series, and vector/multivariable basics.
- **Probability & Statistics (5 currently):** Covers only mean, sample std dev, permutations, combinations, and Bayes' theorem; lacks variance, z-score, median/IQR concepts, expected value, probability distributions (binomial, normal, Poisson), correlation, and linear regression.
- **Physics (6 currently):** Broad introductory discipline with only 6 entries; lacks remaining kinematics equations, momentum/impulse, work/power, circular motion/gravitation, thermodynamics, optics, electrostatics, magnetism, circuits (series/parallel, power), and modern physics.

### Areas with Limited Current Coverage
- **Unit metadata consistency:** Only `Geometry` and `Physics` include `units` (12/38 total). `Coordinate Geometry` (distance, radius) and `Trigonometry` (angle units: degrees vs. radians) contain dimensional quantities without structured `units` metadata.
- **Domain & edge-case representation:** Conditions like `a ≠ 0`, `r ≠ 1`, `x > 0`, `n ≠ -1`, `P(B) > 0` are embedded inconsistently across `expression`, `variables`, and `explanation` rather than modeled explicitly.
- **Visual/notation fidelity:** Expressions rely on plain Unicode strings (e.g., `log_b(x)` uses ASCII underscore rather than a subscript, and stacked fractions or multi-line piecewise conditions cannot be represented cleanly).

### Structural Limitations in the Current Data Model & UI
1. **Hardcoded Kotlin Collection:** All 38 entries live inside `FormulaCatalog.allFormulas` in a single 514-line Kotlin file. Scaling to hundreds of formulas will make source review, diffing, testing, and external content updates unwieldy compared to a structured asset (e.g., JSON/SQLite).
2. **Flat `units: String?` Field:** Cannot distinguish SI vs. imperial units, per-variable unit bindings, or unit-converter links.
3. **No Metadata for Discovery & Study:** `FormulaEntry` has no tags, aliases/synonyms, subcategories, difficulty level, prerequisites, related-formula IDs, worked examples, or derivation notes.
4. **No Interactive Solver Linkage:** Entries are strictly static reference text with clipboard copy; there is no schema linking a formula to an interactive variable solver or calculator expression template.
5. **Search Scope Gaps:** `FormulaCatalog.filter(...)` ignores variable symbols/descriptions, units, and IDs, and lacks ranking/fuzzy matching (e.g., typing `"hypotenuse"` works only if in `explanation`—it misses `variables`, so `"hypotenuse"` returns no match for Pythagorean Theorem).
6. **UI Layout Scalability:**
   - The horizontal `Row` of filter chips (`FormulaLibraryScreen.kt`) will become harder to browse if category count grows significantly.
   - `VariableDefinition.symbol` uses a fixed `84.dp` column width, which may wrap awkwardly for longer composite symbols (e.g., `(x₁, y₁), (x₂, y₂)` or `P(A|B)`).
   - The `Typical units` row uses `Arrangement.SpaceBetween` without a `weight` modifier or wrapping fallback, which can crowd/truncate long unit strings on compact screens or large font scales.
7. **Localization & Accessibility:** All formula text, category names, and UI strings in `FormulaCatalog.kt` and `FormulaLibraryScreen.kt` are hardcoded in English rather than externalized to `strings.xml`. Screen-reader pronunciation of Unicode math glyphs (`∫ₐᵇ`, `xⁿ⁻¹`, `·`) is also unmanaged.
8. **Bookmark Integrity on Future Edits:** `formula_bookmarks` persists raw `formulaId` strings (`String` primary key) with no catalog versioning or migration/pruning logic if IDs are renamed or retired.
