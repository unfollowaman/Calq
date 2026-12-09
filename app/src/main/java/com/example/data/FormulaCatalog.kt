package com.example.data

enum class FormulaCategory(val displayName: String) {
    ALGEBRA("Algebra"),
    GEOMETRY("Geometry"),
    TRIGONOMETRY("Trigonometry"),
    COORDINATE_GEOMETRY("Coordinate Geometry"),
    CALCULUS("Calculus"),
    PROBABILITY_STATISTICS("Probability & Statistics"),
    PHYSICS("Physics")
}

data class VariableDefinition(
    val symbol: String,
    val description: String
)

data class FormulaEntry(
    val id: String,
    val name: String,
    val expression: String,
    val category: FormulaCategory,
    val variables: List<VariableDefinition>,
    val explanation: String,
    val units: String? = null
)

/**
 * Curated offline educational formula catalog separated from UI code.
 * Every formula uses verified standard mathematical notation and explicit domain conditions.
 */
object FormulaCatalog {

    val allFormulas: List<FormulaEntry> = listOf(
        // ==================== ALGEBRA ====================
        FormulaEntry(
            id = "alg_quadratic",
            name = "Quadratic Formula",
            expression = "x = (-b ± √(b² - 4ac)) / (2a)",
            category = FormulaCategory.ALGEBRA,
            variables = listOf(
                VariableDefinition("a, b, c", "Real coefficients of ax² + bx + c = 0 (a ≠ 0)"),
                VariableDefinition("x", "Roots (solutions) of the quadratic equation")
            ),
            explanation = "Finds the exact roots of any quadratic equation ax² + bx + c = 0. The discriminant Δ = b² - 4ac determines whether roots are real or complex."
        ),
        FormulaEntry(
            id = "alg_diff_squares",
            name = "Difference of Squares",
            expression = "a² - b² = (a - b)(a + b)",
            category = FormulaCategory.ALGEBRA,
            variables = listOf(
                VariableDefinition("a, b", "Any real or complex expressions")
            ),
            explanation = "Factors the difference between two squared terms into the product of their difference and sum."
        ),
        FormulaEntry(
            id = "alg_binomial_sq",
            name = "Binomial Square",
            expression = "(a + b)² = a² + 2ab + b²",
            category = FormulaCategory.ALGEBRA,
            variables = listOf(
                VariableDefinition("a, b", "Terms of the binomial")
            ),
            explanation = "Expands the square of a two-term sum. For a difference (a - b)², the middle term becomes -2ab."
        ),
        FormulaEntry(
            id = "alg_arith_series",
            name = "Arithmetic Series Sum",
            expression = "Sₙ = (n / 2) · (a₁ + aₙ)",
            category = FormulaCategory.ALGEBRA,
            variables = listOf(
                VariableDefinition("Sₙ", "Sum of the first n terms"),
                VariableDefinition("n", "Number of terms"),
                VariableDefinition("a₁", "First term"),
                VariableDefinition("aₙ", "nth term, where aₙ = a₁ + (n - 1)d")
            ),
            explanation = "Computes the sum of a finite arithmetic progression with constant common difference d."
        ),
        FormulaEntry(
            id = "alg_geom_series",
            name = "Geometric Series Sum",
            expression = "Sₙ = a₁ · (1 - rⁿ) / (1 - r),  r ≠ 1",
            category = FormulaCategory.ALGEBRA,
            variables = listOf(
                VariableDefinition("Sₙ", "Sum of the first n terms"),
                VariableDefinition("a₁", "First term"),
                VariableDefinition("r", "Common ratio between consecutive terms"),
                VariableDefinition("n", "Number of terms")
            ),
            explanation = "Computes the sum of the first n terms of a geometric sequence. For |r| < 1 as n → ∞, the infinite sum converges to a₁ / (1 - r)."
        ),
        FormulaEntry(
            id = "alg_log_base",
            name = "Logarithm Change of Base",
            expression = "log_b(x) = ln(x) / ln(b)",
            category = FormulaCategory.ALGEBRA,
            variables = listOf(
                VariableDefinition("x", "Positive argument (x > 0)"),
                VariableDefinition("b", "Positive base (b > 0, b ≠ 1)")
            ),
            explanation = "Converts a logarithm of any valid base b into natural logarithms (or base-10 logarithms: log₁₀(x) / log₁₀(b))."
        ),

        // ==================== GEOMETRY ====================
        FormulaEntry(
            id = "geo_pythagorean",
            name = "Pythagorean Theorem",
            expression = "a² + b² = c²",
            category = FormulaCategory.GEOMETRY,
            variables = listOf(
                VariableDefinition("a, b", "Lengths of the two legs of a right triangle"),
                VariableDefinition("c", "Length of the hypotenuse opposite the 90° angle")
            ),
            explanation = "Relates the side lengths of any right-angled triangle in Euclidean geometry.",
            units = "Length (m, cm, in, etc.)"
        ),
        FormulaEntry(
            id = "geo_circle_area",
            name = "Area of a Circle",
            expression = "A = π · r²",
            category = FormulaCategory.GEOMETRY,
            variables = listOf(
                VariableDefinition("A", "Area enclosed by the circle"),
                VariableDefinition("r", "Radius of the circle")
            ),
            explanation = "Calculates the interior area of a circle from its radius r.",
            units = "Area (m², cm², ft²)"
        ),
        FormulaEntry(
            id = "geo_circle_circumference",
            name = "Circumference of a Circle",
            expression = "C = 2 · π · r",
            category = FormulaCategory.GEOMETRY,
            variables = listOf(
                VariableDefinition("C", "Perimeter (circumference) of the circle"),
                VariableDefinition("r", "Radius of the circle (diameter d = 2r)")
            ),
            explanation = "Gives the distance around the boundary of a circle.",
            units = "Length (m, cm, in)"
        ),
        FormulaEntry(
            id = "geo_heron",
            name = "Heron's Triangle Area",
            expression = "A = √(s(s - a)(s - b)(s - c)),  s = (a + b + c) / 2",
            category = FormulaCategory.GEOMETRY,
            variables = listOf(
                VariableDefinition("a, b, c", "Lengths of the three sides of the triangle"),
                VariableDefinition("s", "Semi-perimeter of the triangle"),
                VariableDefinition("A", "Area of the triangle")
            ),
            explanation = "Computes the area of any triangle knowing only its three side lengths without requiring a height.",
            units = "Area (m², cm²)"
        ),
        FormulaEntry(
            id = "geo_sphere_volume",
            name = "Volume of a Sphere",
            expression = "V = (4 / 3) · π · r³",
            category = FormulaCategory.GEOMETRY,
            variables = listOf(
                VariableDefinition("V", "Volume of the sphere"),
                VariableDefinition("r", "Radius of the sphere")
            ),
            explanation = "Determines the three-dimensional space enclosed by a sphere of radius r.",
            units = "Volume (m³, cm³, L)"
        ),
        FormulaEntry(
            id = "geo_cylinder_volume",
            name = "Volume of a Cylinder",
            expression = "V = π · r² · h",
            category = FormulaCategory.GEOMETRY,
            variables = listOf(
                VariableDefinition("V", "Volume of the right circular cylinder"),
                VariableDefinition("r", "Radius of the circular base"),
                VariableDefinition("h", "Height of the cylinder")
            ),
            explanation = "Multiplies the circular base area πr² by the perpendicular height h.",
            units = "Volume (m³, cm³, L)"
        ),

        // ==================== TRIGONOMETRY ====================
        FormulaEntry(
            id = "trig_pythagorean_id",
            name = "Pythagorean Identity",
            expression = "sin²(θ) + cos²(θ) = 1",
            category = FormulaCategory.TRIGONOMETRY,
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians")
            ),
            explanation = "Fundamental trigonometric identity derived from the unit circle x² + y² = 1."
        ),
        FormulaEntry(
            id = "trig_law_sines",
            name = "Law of Sines",
            expression = "a / sin(A) = b / sin(B) = c / sin(C)",
            category = FormulaCategory.TRIGONOMETRY,
            variables = listOf(
                VariableDefinition("a, b, c", "Side lengths of a triangle"),
                VariableDefinition("A, B, C", "Angles opposite sides a, b, and c respectively")
            ),
            explanation = "Relates the sides and opposite angles of any triangle; useful for AAS, ASA, and SSA triangle solving."
        ),
        FormulaEntry(
            id = "trig_law_cosines",
            name = "Law of Cosines",
            expression = "c² = a² + b² - 2ab · cos(C)",
            category = FormulaCategory.TRIGONOMETRY,
            variables = listOf(
                VariableDefinition("a, b, c", "Side lengths of a triangle"),
                VariableDefinition("C", "Angle opposite side c")
            ),
            explanation = "Generalizes the Pythagorean theorem to non-right triangles; useful for SAS and SSS triangle solving."
        ),
        FormulaEntry(
            id = "trig_sine_sum",
            name = "Sine Angle Addition",
            expression = "sin(α + β) = sin(α)cos(β) + cos(α)sin(β)",
            category = FormulaCategory.TRIGONOMETRY,
            variables = listOf(
                VariableDefinition("α, β", "Angles in degrees or radians")
            ),
            explanation = "Expands the sine of a sum of two angles. For sin(α - β), change the plus sign to minus."
        ),
        FormulaEntry(
            id = "trig_double_cos",
            name = "Double-Angle Cosine",
            expression = "cos(2θ) = cos²(θ) - sin²(θ)",
            category = FormulaCategory.TRIGONOMETRY,
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians")
            ),
            explanation = "Equivalent forms include 2cos²(θ) - 1 and 1 - 2sin²(θ)."
        ),

        // ==================== COORDINATE GEOMETRY ====================
        FormulaEntry(
            id = "coord_distance",
            name = "Euclidean Distance Formula",
            expression = "d = √((x₂ - x₁)² + (y₂ - y₁)²)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            variables = listOf(
                VariableDefinition("(x₁, y₁)", "Coordinates of the first point"),
                VariableDefinition("(x₂, y₂)", "Coordinates of the second point"),
                VariableDefinition("d", "Straight-line distance between the points")
            ),
            explanation = "Calculates the distance between two points on the 2D Cartesian plane."
        ),
        FormulaEntry(
            id = "coord_midpoint",
            name = "Midpoint Formula",
            expression = "M = ((x₁ + x₂) / 2, (y₁ + y₂) / 2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            variables = listOf(
                VariableDefinition("(x₁, y₁), (x₂, y₂)", "Endpoints of the line segment"),
                VariableDefinition("M", "Midpoint coordinates")
            ),
            explanation = "Finds the exact center point halfway between two points on a coordinate plane."
        ),
        FormulaEntry(
            id = "coord_slope",
            name = "Slope of a Line",
            expression = "m = (y₂ - y₁) / (x₂ - x₁),  x₂ ≠ x₁",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            variables = listOf(
                VariableDefinition("m", "Slope (rate of vertical change per unit horizontal change)"),
                VariableDefinition("(x₁, y₁), (x₂, y₂)", "Two distinct points on the line")
            ),
            explanation = "Measures steepness and direction of a non-vertical line. Vertical lines have undefined slope."
        ),
        FormulaEntry(
            id = "coord_point_slope",
            name = "Point-Slope Line Equation",
            expression = "y - y₁ = m · (x - x₁)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            variables = listOf(
                VariableDefinition("m", "Slope of the line"),
                VariableDefinition("(x₁, y₁)", "Known point on the line")
            ),
            explanation = "Defines a line directly from its slope and a single point it passes through."
        ),
        FormulaEntry(
            id = "coord_circle_eq",
            name = "Standard Equation of a Circle",
            expression = "(x - h)² + (y - k)² = r²",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            variables = listOf(
                VariableDefinition("(h, k)", "Coordinates of the circle's center"),
                VariableDefinition("r", "Radius of the circle (r > 0)")
            ),
            explanation = "Describes all points (x, y) located at distance r from center (h, k)."
        ),

        // ==================== CALCULUS ====================
        FormulaEntry(
            id = "calc_power_deriv",
            name = "Power Rule (Derivative)",
            expression = "d/dx [xⁿ] = n · xⁿ⁻¹",
            category = FormulaCategory.CALCULUS,
            variables = listOf(
                VariableDefinition("x", "Independent variable"),
                VariableDefinition("n", "Any real constant exponent")
            ),
            explanation = "Differentiates power functions by multiplying by the exponent and decrementing the exponent by 1."
        ),
        FormulaEntry(
            id = "calc_product_rule",
            name = "Product Rule",
            expression = "d/dx [u · v] = u' · v + u · v'",
            category = FormulaCategory.CALCULUS,
            variables = listOf(
                VariableDefinition("u, v", "Differentiable functions of x"),
                VariableDefinition("u', v'", "Derivatives du/dx and dv/dx")
            ),
            explanation = "Finds the derivative of the product of two differentiable functions."
        ),
        FormulaEntry(
            id = "calc_chain_rule",
            name = "Chain Rule",
            expression = "d/dx [f(g(x))] = f'(g(x)) · g'(x)",
            category = FormulaCategory.CALCULUS,
            variables = listOf(
                VariableDefinition("f", "Outer differentiable function"),
                VariableDefinition("g", "Inner differentiable function")
            ),
            explanation = "Computes the derivative of a composite function by multiplying the outer derivative evaluated at g(x) by the inner derivative."
        ),
        FormulaEntry(
            id = "calc_power_int",
            name = "Power Rule (Indefinite Integral)",
            expression = "∫ xⁿ dx = xⁿ⁺¹ / (n + 1) + C,  n ≠ -1",
            category = FormulaCategory.CALCULUS,
            variables = listOf(
                VariableDefinition("n", "Real constant exponent (n ≠ -1)"),
                VariableDefinition("C", "Constant of integration")
            ),
            explanation = "Antiderivative of xⁿ. For n = -1, ∫ (1/x) dx = ln|x| + C."
        ),
        FormulaEntry(
            id = "calc_ftc",
            name = "Fundamental Theorem of Calculus",
            expression = "∫ₐᵇ f(x) dx = F(b) - F(a)",
            category = FormulaCategory.CALCULUS,
            variables = listOf(
                VariableDefinition("f", "Continuous function on [a, b]"),
                VariableDefinition("F", "Any antiderivative of f (F' = f)"),
                VariableDefinition("a, b", "Lower and upper limits of integration")
            ),
            explanation = "Links differentiation and definite integration, allowing exact evaluation of signed area under a curve."
        ),

        // ==================== PROBABILITY & STATISTICS ====================
        FormulaEntry(
            id = "prob_mean",
            name = "Arithmetic Mean",
            expression = "x̄ = (1 / n) · Σ xᵢ",
            category = FormulaCategory.PROBABILITY_STATISTICS,
            variables = listOf(
                VariableDefinition("x̄", "Sample arithmetic mean"),
                VariableDefinition("xᵢ", "Individual data values (i = 1 to n)"),
                VariableDefinition("n", "Number of observations")
            ),
            explanation = "Measures central tendency by dividing the sum of all data values by the sample count."
        ),
        FormulaEntry(
            id = "prob_std_dev",
            name = "Sample Standard Deviation",
            expression = "s = √(Σ (xᵢ - x̄)² / (n - 1))",
            category = FormulaCategory.PROBABILITY_STATISTICS,
            variables = listOf(
                VariableDefinition("s", "Sample standard deviation"),
                VariableDefinition("xᵢ", "Individual observations"),
                VariableDefinition("x̄", "Sample mean"),
                VariableDefinition("n", "Sample size (n > 1)")
            ),
            explanation = "Quantifies spread around the sample mean using Bessel's correction (n - 1) for unbiased variance estimation."
        ),
        FormulaEntry(
            id = "prob_permutations",
            name = "Permutations",
            expression = "P(n, r) = n! / (n - r)!",
            category = FormulaCategory.PROBABILITY_STATISTICS,
            variables = listOf(
                VariableDefinition("n", "Total number of distinct items"),
                VariableDefinition("r", "Number of ordered items selected (0 ≤ r ≤ n)")
            ),
            explanation = "Counts ordered arrangements of r items chosen without replacement from n distinct items."
        ),
        FormulaEntry(
            id = "prob_combinations",
            name = "Combinations",
            expression = "C(n, r) = n! / (r! · (n - r)!)",
            category = FormulaCategory.PROBABILITY_STATISTICS,
            variables = listOf(
                VariableDefinition("n", "Total number of distinct items"),
                VariableDefinition("r", "Number of items selected regardless of order (0 ≤ r ≤ n)")
            ),
            explanation = "Counts unordered subsets of size r selected without replacement from n distinct items."
        ),
        FormulaEntry(
            id = "prob_bayes",
            name = "Bayes' Theorem",
            expression = "P(A|B) = P(B|A) · P(A) / P(B),  P(B) > 0",
            category = FormulaCategory.PROBABILITY_STATISTICS,
            variables = listOf(
                VariableDefinition("P(A|B)", "Posterior probability of A given B"),
                VariableDefinition("P(B|A)", "Likelihood of B given A"),
                VariableDefinition("P(A), P(B)", "Prior probabilities of events A and B")
            ),
            explanation = "Updates the probability of a hypothesis A based on observed evidence B."
        ),

        // ==================== PHYSICS ====================
        FormulaEntry(
            id = "phys_newton2",
            name = "Newton's Second Law",
            expression = "F = m · a",
            category = FormulaCategory.PHYSICS,
            variables = listOf(
                VariableDefinition("F", "Net force acting on the object"),
                VariableDefinition("m", "Mass of the object"),
                VariableDefinition("a", "Acceleration produced")
            ),
            explanation = "States that the net force on an object equals its mass multiplied by its acceleration.",
            units = "F: N (kg·m/s²), m: kg, a: m/s²"
        ),
        FormulaEntry(
            id = "phys_kinetic",
            name = "Kinetic Energy",
            expression = "KE = (1 / 2) · m · v²",
            category = FormulaCategory.PHYSICS,
            variables = listOf(
                VariableDefinition("KE", "Translational kinetic energy"),
                VariableDefinition("m", "Mass of the object"),
                VariableDefinition("v", "Speed of the object")
            ),
            explanation = "Quantifies the energy possessed by a moving body due to its motion.",
            units = "KE: J (Joules), m: kg, v: m/s"
        ),
        FormulaEntry(
            id = "phys_potential",
            name = "Gravitational Potential Energy",
            expression = "PE = m · g · h",
            category = FormulaCategory.PHYSICS,
            variables = listOf(
                VariableDefinition("PE", "Gravitational potential energy"),
                VariableDefinition("m", "Mass of the object"),
                VariableDefinition("g", "Gravitational acceleration (≈ 9.81 m/s² near Earth's surface)"),
                VariableDefinition("h", "Height above the reference level")
            ),
            explanation = "Calculates stored energy due to an object's elevation in a uniform gravitational field.",
            units = "PE: J, m: kg, g: m/s², h: m"
        ),
        FormulaEntry(
            id = "phys_kinematics",
            name = "Kinematic Displacement",
            expression = "s = v₀ · t + (1 / 2) · a · t²",
            category = FormulaCategory.PHYSICS,
            variables = listOf(
                VariableDefinition("s", "Displacement"),
                VariableDefinition("v₀", "Initial velocity"),
                VariableDefinition("a", "Constant acceleration"),
                VariableDefinition("t", "Elapsed time")
            ),
            explanation = "Determines displacement under constant linear acceleration over time interval t.",
            units = "s: m, v₀: m/s, a: m/s², t: s"
        ),
        FormulaEntry(
            id = "phys_ohm",
            name = "Ohm's Law",
            expression = "V = I · R",
            category = FormulaCategory.PHYSICS,
            variables = listOf(
                VariableDefinition("V", "Electrical potential difference (voltage)"),
                VariableDefinition("I", "Electric current"),
                VariableDefinition("R", "Electrical resistance")
            ),
            explanation = "Relates voltage across an ohmic conductor to the current flowing through it and its resistance.",
            units = "V: V (Volts), I: A (Amperes), R: Ω (Ohms)"
        ),
        FormulaEntry(
            id = "phys_wave",
            name = "Wave Speed Equation",
            expression = "v = f · λ",
            category = FormulaCategory.PHYSICS,
            variables = listOf(
                VariableDefinition("v", "Wave propagation speed"),
                VariableDefinition("f", "Frequency of the wave"),
                VariableDefinition("λ", "Wavelength")
            ),
            explanation = "Connects the speed of a periodic wave to its frequency and wavelength.",
            units = "v: m/s, f: Hz (s⁻¹), λ: m"
        )
    )

    fun filter(
        query: String = "",
        category: FormulaCategory? = null,
        bookmarkedOnly: Boolean = false,
        bookmarkedIds: Set<String> = emptySet()
    ): List<FormulaEntry> {
        val trimmed = query.trim().lowercase()
        return allFormulas.filter { entry ->
            val matchesCategory = category == null || entry.category == category
            val matchesBookmark = !bookmarkedOnly || entry.id in bookmarkedIds
            val matchesQuery = trimmed.isEmpty() ||
                entry.name.lowercase().contains(trimmed) ||
                entry.expression.lowercase().contains(trimmed) ||
                entry.category.displayName.lowercase().contains(trimmed) ||
                entry.explanation.lowercase().contains(trimmed)
            matchesCategory && matchesBookmark && matchesQuery
        }
    }
}
