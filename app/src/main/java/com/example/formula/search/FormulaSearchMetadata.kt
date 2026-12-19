package com.example.formula.search

/**
 * Targeted search-only supplemental synonyms, abbreviations, symbol patterns, and
 * everyday terminology keyed strictly by stable catalogue formula IDs.
 *
 * Kept separate from `FormulaEntry` so Phase 1 catalogue files and Phase 2B mathematical
 * expressions remain completely untouched. Every ID is validated against
 * `FormulaCatalog.allFormulaIds` by automated tests.
 */
internal object FormulaSearchMetadata {

    val byFormulaId: Map<String, SupplementalSearchMetadata> = mapOf(
        // Arithmetic
        "arith_percentage" to SupplementalSearchMetadata(
            synonyms = listOf("percent", "pct", "percentage calculation", "part of whole"),
            abbreviations = listOf("pct"),
            symbolPatterns = listOf("%"),
            unitTerms = listOf("percent", "percentage")
        ),
        "arith_percent_change" to SupplementalSearchMetadata(
            synonyms = listOf("growth rate percent", "percentage increase", "percentage decrease", "change %"),
            abbreviations = listOf("% change", "pct change")
        ),
        "arith_percent_error" to SupplementalSearchMetadata(
            synonyms = listOf("percentage error", "experimental error", "approx error"),
            abbreviations = listOf("% error")
        ),
        "arith_ratio_proportion" to SupplementalSearchMetadata(
            synonyms = listOf("ratio", "proportion", "cross multiply", "cross multiplication")
        ),
        "arith_unit_rate" to SupplementalSearchMetadata(
            synonyms = listOf("rate", "per unit", "price per item", "speed distance time", "distance divided by time", "distance / time"),
            symbolPatterns = listOf("Q/t", "d/t")
        ),
        "arith_average_speed" to SupplementalSearchMetadata(
            synonyms = listOf("average speed", "avg speed", "speed distance time", "distance time speed", "equal distance speed"),
            variableTerms = listOf("speed", "distance", "time", "velocity"),
            unitTerms = listOf("km/h", "kmh", "kph", "mph", "m/s", "speed")
        ),
        "arith_weighted_avg" to SupplementalSearchMetadata(
            synonyms = listOf("weighted average", "weighted mean", "grade point average", "weighted avg"),
            abbreviations = listOf("GPA", "w avg"),
            symbolPatterns = listOf("Σwx/Σw")
        ),
        "arith_lcm_gcd" to SupplementalSearchMetadata(
            synonyms = listOf("LCM", "GCD", "HCF", "highest common factor", "lowest common multiple"),
            abbreviations = listOf("LCM", "GCD", "HCF")
        ),
        "arith_exponent_product" to SupplementalSearchMetadata(
            synonyms = listOf("exponents", "powers", "multiply powers", "divide powers", "exponent product", "exponent quotient"),
            symbolPatterns = listOf("a^m*a^n", "a^m/a^n")
        ),

        // Algebra
        "alg_quadratic" to SupplementalSearchMetadata(
            synonyms = listOf("quadratic equation", "solve quadratic", "roots of quadratic", "abc formula", "quadratic roots"),
            symbolPatterns = listOf("ax^2+bx+c=0", "ax²+bx+c=0", "(-b±√(b²-4ac))/2a", "sqrt(b^2-4ac)"),
            variableTerms = listOf("roots", "discriminant", "coefficients")
        ),
        "alg_discriminant" to SupplementalSearchMetadata(
            synonyms = listOf("quadratic discriminant", "b squared minus 4ac", "real or complex roots"),
            symbolPatterns = listOf("b^2-4ac", "b²-4ac", "Δ=b²-4ac")
        ),
        "alg_vieta" to SupplementalSearchMetadata(
            synonyms = listOf("vieta", "sum of roots", "product of roots", "quadratic roots relation")
        ),
        "alg_diff_squares" to SupplementalSearchMetadata(
            synonyms = listOf("a squared minus b squared", "difference squares"),
            symbolPatterns = listOf("a^2-b^2", "a²-b²", "(a-b)(a+b)")
        ),
        "alg_binomial_sq" to SupplementalSearchMetadata(
            synonyms = listOf("a plus b squared", "a minus b squared", "binomial expansion square"),
            symbolPatterns = listOf("(a+b)^2", "(a+b)²", "(a-b)^2", "(a-b)²", "a^2+2ab+b^2")
        ),
        "alg_binomial_cube" to SupplementalSearchMetadata(
            synonyms = listOf("a plus b cubed", "a minus b cubed"),
            symbolPatterns = listOf("(a+b)^3", "(a+b)³", "(a-b)^3", "(a-b)³")
        ),
        "alg_sum_diff_cubes" to SupplementalSearchMetadata(
            synonyms = listOf("sum of cubes", "difference of cubes"),
            symbolPatterns = listOf("a^3+b^3", "a^3-b^3", "a³+b³", "a³-b³")
        ),
        "alg_binomial_theorem" to SupplementalSearchMetadata(
            synonyms = listOf("pascal triangle", "expand (a+b)^n"),
            symbolPatterns = listOf("(a+b)^n")
        ),
        "alg_exponent_power" to SupplementalSearchMetadata(
            synonyms = listOf("power of power", "power rule", "exponent raised to exponent"),
            symbolPatterns = listOf("(a^m)^n")
        ),
        "alg_radical_rule" to SupplementalSearchMetadata(
            synonyms = listOf("radicals", "roots", "fractional power", "square root rule", "cube root rule"),
            symbolPatterns = listOf("a^(m/n)", "sqrt")
        ),
        "alg_det_2x2" to SupplementalSearchMetadata(
            synonyms = listOf("matrix determinant", "2x2 determinant", "ad minus bc"),
            symbolPatterns = listOf("ad-bc")
        ),
        "alg_cramer_2x2" to SupplementalSearchMetadata(
            synonyms = listOf("cramer", "cramers rule", "2x2 system", "linear system", "solve two equations")
        ),

        // Logarithms
        "alg_log_base" to SupplementalSearchMetadata(
            synonyms = listOf("logarithm", "logarithms", "log base change", "convert log base", "log formula"),
            abbreviations = listOf("log", "ln"),
            symbolPatterns = listOf("log_b(x)", "ln(x)/ln(b)")
        ),
        "log_definition" to SupplementalSearchMetadata(
            synonyms = listOf("logarithm", "logarithms", "log exponent", "inverse of exponent"),
            abbreviations = listOf("log")
        ),
        "log_product_rule" to SupplementalSearchMetadata(
            synonyms = listOf("logarithm", "logarithms", "log product", "log multiplication"),
            abbreviations = listOf("log")
        ),
        "log_quotient_rule" to SupplementalSearchMetadata(
            synonyms = listOf("logarithm", "logarithms", "log quotient", "log division"),
            abbreviations = listOf("log")
        ),
        "log_power_rule" to SupplementalSearchMetadata(
            synonyms = listOf("logarithm", "logarithms", "log power", "log exponent rule"),
            abbreviations = listOf("log")
        ),
        "log_natural_identities" to SupplementalSearchMetadata(
            synonyms = listOf("logarithm", "logarithms", "natural logarithm", "ln formula", "euler number"),
            abbreviations = listOf("ln", "e^x"),
            symbolPatterns = listOf("ln(e^x)", "e^(ln(x))")
        ),
        "log_exp_growth" to SupplementalSearchMetadata(
            synonyms = listOf("exponential growth", "exponential decay", "growth rate", "decay formula", "population growth"),
            symbolPatterns = listOf("N0*e^(kt)")
        ),
        "log_half_life" to SupplementalSearchMetadata(
            synonyms = listOf("half-life", "half life", "radioactive", "decay time", "exponential decay")
        ),

        // Sequences & Series
        "seq_arith_nth" to SupplementalSearchMetadata(
            synonyms = listOf("arithmetic progression", "nth term", "common difference", "sequence term"),
            abbreviations = listOf("AP")
        ),
        "alg_arith_series" to SupplementalSearchMetadata(
            synonyms = listOf("arithmetic series", "arithmetic progression sum", "sum of AP"),
            abbreviations = listOf("AP")
        ),
        "seq_geom_nth" to SupplementalSearchMetadata(
            synonyms = listOf("geometric progression", "nth term GP", "common ratio"),
            abbreviations = listOf("GP")
        ),
        "alg_geom_series" to SupplementalSearchMetadata(
            synonyms = listOf("geometric series", "geometric progression sum", "sum of GP"),
            abbreviations = listOf("GP")
        ),
        "seq_geom_infinite" to SupplementalSearchMetadata(
            synonyms = listOf("infinite geometric series", "infinite GP", "sum to infinity"),
            abbreviations = listOf("GP", "S_inf")
        ),
        "seq_harmonic_mean" to SupplementalSearchMetadata(
            synonyms = listOf("harmonic mean", "harmonic progression", "average of rates", "mean"),
            abbreviations = listOf("HM", "HP")
        ),
        "seq_sum_natural" to SupplementalSearchMetadata(
            synonyms = listOf("sum of natural numbers", "1+2+3+n", "consecutive integers sum"),
            symbolPatterns = listOf("n(n+1)/2", "Σk")
        ),
        "seq_sum_squares" to SupplementalSearchMetadata(
            synonyms = listOf("sum of squares", "1^2+2^2+n^2"),
            symbolPatterns = listOf("Σk^2", "Σk²")
        ),
        "seq_sum_cubes" to SupplementalSearchMetadata(
            synonyms = listOf("sum of cubes", "1^3+2^3+n^3"),
            symbolPatterns = listOf("Σk^3", "Σk³")
        ),

        // Geometry
        "geo_pythagorean" to SupplementalSearchMetadata(
            synonyms = listOf("pythagoras", "pythagorean theorem", "right triangle", "hypotenuse", "find hypotenuse", "a squared plus b squared"),
            symbolPatterns = listOf("a^2+b^2=c^2", "a²+b²=c²", "c=√(a²+b²)", "sqrt(a^2+b^2)")
        ),
        "geo_triangle_area" to SupplementalSearchMetadata(
            synonyms = listOf("area triangle", "base height triangle"),
            symbolPatterns = listOf("1/2bh", "0.5bh", "bh/2")
        ),
        "geo_heron" to SupplementalSearchMetadata(
            synonyms = listOf("heron", "herons formula", "triangle three sides", "semi perimeter"),
            symbolPatterns = listOf("sqrt(s(s-a)(s-b)(s-c))")
        ),
        "geo_equilateral_area" to SupplementalSearchMetadata(
            synonyms = listOf("equilateral triangle", "area equilateral")
        ),
        "geo_rectangle_area" to SupplementalSearchMetadata(
            synonyms = listOf("area rectangle", "perimeter rectangle", "square area", "square perimeter"),
            symbolPatterns = listOf("l*w", "2(l+w)")
        ),
        "geo_parallelogram_area" to SupplementalSearchMetadata(
            synonyms = listOf("area parallelogram", "base times height")
        ),
        "geo_trapezoid_area" to SupplementalSearchMetadata(
            synonyms = listOf("trapezoid", "trapezium", "area trapezium")
        ),
        "geo_rhombus_area" to SupplementalSearchMetadata(
            synonyms = listOf("rhombus area", "kite area", "diagonals area")
        ),
        "geo_circle_area" to SupplementalSearchMetadata(
            synonyms = listOf("area of circle", "circular area", "area circle", "pi r squared", "pi r square"),
            symbolPatterns = listOf("πr²", "π*r²", "pi*r^2", "pir^2", "πr^2")
        ),
        "geo_circle_circumference" to SupplementalSearchMetadata(
            synonyms = listOf("circumference", "circular perimeter", "perimeter of circle", "circle perimeter", "2 pi r", "pi d"),
            symbolPatterns = listOf("2πr", "2*π*r", "2*pi*r", "2pir", "πd", "pi*d")
        ),
        "geo_sector_area" to SupplementalSearchMetadata(
            synonyms = listOf("area of sector", "circular sector", "circle slice area")
        ),
        "geo_arc_length" to SupplementalSearchMetadata(
            synonyms = listOf("arc length", "length of arc", "circle arc")
        ),
        "geo_polygon_angles" to SupplementalSearchMetadata(
            synonyms = listOf("polygon interior angles", "regular polygon angle", "sum of angles")
        ),

        // Mensuration
        "men_cube_volume_sa" to SupplementalSearchMetadata(
            synonyms = listOf("volume of cube", "surface area of cube"),
            symbolPatterns = listOf("a^3", "a³", "6a^2", "6a²")
        ),
        "men_cuboid_volume_sa" to SupplementalSearchMetadata(
            synonyms = listOf("cuboid volume", "rectangular prism volume", "box surface area"),
            symbolPatterns = listOf("l*w*h", "lwh")
        ),
        "geo_cylinder_volume" to SupplementalSearchMetadata(
            synonyms = listOf("volume of cylinder", "tube volume", "pipe volume"),
            symbolPatterns = listOf("πr²h", "pi*r^2*h")
        ),
        "men_cylinder_sa" to SupplementalSearchMetadata(
            synonyms = listOf("surface area of cylinder", "curved surface area cylinder"),
            abbreviations = listOf("TSA", "CSA")
        ),
        "men_cone_volume" to SupplementalSearchMetadata(
            synonyms = listOf("volume of cone"),
            symbolPatterns = listOf("(1/3)πr²h", "1/3pi*r^2*h")
        ),
        "men_cone_sa" to SupplementalSearchMetadata(
            synonyms = listOf("surface area of cone", "cone slant height"),
            abbreviations = listOf("TSA", "CSA")
        ),
        "geo_sphere_volume" to SupplementalSearchMetadata(
            synonyms = listOf("volume of sphere", "sphere capacity"),
            symbolPatterns = listOf("(4/3)πr³", "4/3*pi*r^3")
        ),
        "men_sphere_sa" to SupplementalSearchMetadata(
            synonyms = listOf("surface area of sphere", "ball surface area"),
            symbolPatterns = listOf("4πr²", "4*pi*r^2")
        ),
        "men_hemisphere_volume_sa" to SupplementalSearchMetadata(
            synonyms = listOf("hemisphere volume", "hemisphere surface area", "half sphere")
        ),
        "men_pyramid_volume" to SupplementalSearchMetadata(
            synonyms = listOf("volume of pyramid")
        ),
        "men_frustum_volume" to SupplementalSearchMetadata(
            synonyms = listOf("frustum volume", "truncated cone")
        ),

        // Trigonometry
        "trig_pythagorean_id" to SupplementalSearchMetadata(
            synonyms = listOf("sin squared plus cos squared", "trig identity", "unit circle identity"),
            symbolPatterns = listOf("sin^2(θ)+cos^2(θ)=1", "sin²θ+cos²θ=1", "sin^2+cos^2=1")
        ),
        "trig_tangent_secant_id" to SupplementalSearchMetadata(
            synonyms = listOf("tan sec identity"),
            symbolPatterns = listOf("1+tan^2=sec^2", "1+tan²θ=sec²θ")
        ),
        "trig_cot_cosec_id" to SupplementalSearchMetadata(
            synonyms = listOf("cot csc identity", "cot cosec"),
            symbolPatterns = listOf("1+cot^2=csc^2", "1+cot²θ=csc²θ")
        ),
        "trig_law_sines" to SupplementalSearchMetadata(
            synonyms = listOf("sine rule", "triangle sines", "ASA", "AAS", "SSA")
        ),
        "trig_law_cosines" to SupplementalSearchMetadata(
            synonyms = listOf("cosine rule", "triangle cosines", "SAS", "SSS")
        ),
        "trig_triangle_sas_area" to SupplementalSearchMetadata(
            synonyms = listOf("trig triangle area", "area two sides included angle")
        ),
        "trig_sine_sum" to SupplementalSearchMetadata(
            synonyms = listOf("sin(a+b)", "sin addition", "angle sum sine")
        ),
        "trig_cos_sum" to SupplementalSearchMetadata(
            synonyms = listOf("cos(a+b)", "cos addition", "angle sum cosine")
        ),
        "trig_tan_sum" to SupplementalSearchMetadata(
            synonyms = listOf("tan(a+b)", "tan addition", "angle sum tangent")
        ),
        "trig_double_sin" to SupplementalSearchMetadata(
            synonyms = listOf("double angle sine", "sin(2θ)", "sin 2theta")
        ),
        "trig_double_cos" to SupplementalSearchMetadata(
            synonyms = listOf("double angle cosine", "cos(2θ)", "cos 2theta")
        ),
        "trig_deg_rad" to SupplementalSearchMetadata(
            synonyms = listOf("degrees to radians", "radians to degrees", "convert angle", "deg rad"),
            unitTerms = listOf("degree", "radian", "degrees", "radians", "deg", "rad")
        ),

        // Coordinate Geometry
        "coord_distance" to SupplementalSearchMetadata(
            synonyms = listOf("distance formula", "cartesian distance", "two points distance"),
            symbolPatterns = listOf("sqrt((x2-x1)^2+(y2-y1)^2)")
        ),
        "coord_distance_3d" to SupplementalSearchMetadata(
            synonyms = listOf("3D distance formula", "three dimensional distance")
        ),
        "coord_midpoint" to SupplementalSearchMetadata(
            synonyms = listOf("midpoint", "halfway point", "center of segment")
        ),
        "coord_section" to SupplementalSearchMetadata(
            synonyms = listOf("section formula", "divide line segment ratio")
        ),
        "coord_slope" to SupplementalSearchMetadata(
            synonyms = listOf("slope formula", "line gradient", "steepness of line"),
            symbolPatterns = listOf("(y2-y1)/(x2-x1)")
        ),
        "coord_slope_intercept" to SupplementalSearchMetadata(
            synonyms = listOf("straight line equation", "slope intercept form"),
            symbolPatterns = listOf("y=mx+b", "y=mx+c")
        ),
        "coord_point_slope" to SupplementalSearchMetadata(
            synonyms = listOf("point slope form")
        ),
        "coord_point_line_dist" to SupplementalSearchMetadata(
            synonyms = listOf("perpendicular distance", "point to line distance")
        ),
        "coord_circle_eq" to SupplementalSearchMetadata(
            synonyms = listOf("equation of circle", "circle standard form"),
            symbolPatterns = listOf("(x-h)^2+(y-k)^2=r^2", "x^2+y^2=r^2")
        ),
        "coord_ellipse_eq" to SupplementalSearchMetadata(
            synonyms = listOf("equation of ellipse", "ellipse standard form")
        ),
        "coord_parabola_vertex" to SupplementalSearchMetadata(
            synonyms = listOf("parabola vertex form", "equation of parabola")
        ),

        // Calculus
        "calc_power_deriv" to SupplementalSearchMetadata(
            synonyms = listOf("derivative power rule", "differentiate x^n", "differentiation"),
            symbolPatterns = listOf("d/dx")
        ),
        "calc_product_rule" to SupplementalSearchMetadata(
            synonyms = listOf("product rule derivative", "differentiate product")
        ),
        "calc_quotient_rule" to SupplementalSearchMetadata(
            synonyms = listOf("quotient rule derivative", "differentiate fraction")
        ),
        "calc_chain_rule" to SupplementalSearchMetadata(
            synonyms = listOf("chain rule derivative", "nested function derivative")
        ),
        "calc_exp_log_deriv" to SupplementalSearchMetadata(
            synonyms = listOf("derivative exponential", "derivative natural log", "ln derivative")
        ),
        "calc_trig_deriv" to SupplementalSearchMetadata(
            synonyms = listOf("derivative of sin", "derivative of cos", "trig differentiation")
        ),
        "calc_power_int" to SupplementalSearchMetadata(
            synonyms = listOf("integration power rule", "integral of x^n", "antiderivative"),
            symbolPatterns = listOf("∫x^n")
        ),
        "calc_reciprocal_int" to SupplementalSearchMetadata(
            synonyms = listOf("integral 1/x", "reciprocal integral", "ln integral")
        ),
        "calc_exp_int" to SupplementalSearchMetadata(
            synonyms = listOf("integral exponential", "antiderivative e^x")
        ),
        "calc_by_parts" to SupplementalSearchMetadata(
            synonyms = listOf("integration by parts", "u dv formula"),
            abbreviations = listOf("IBP"),
            symbolPatterns = listOf("∫udv")
        ),
        "calc_ftc" to SupplementalSearchMetadata(
            synonyms = listOf("fundamental theorem calculus", "definite integral"),
            abbreviations = listOf("FTC")
        ),
        "calc_taylor" to SupplementalSearchMetadata(
            synonyms = listOf("taylor series", "maclaurin series", "taylor expansion")
        ),

        // Statistics
        "prob_mean" to SupplementalSearchMetadata(
            synonyms = listOf("mean", "average", "avg", "arithmetic average", "simple average", "data average"),
            symbolPatterns = listOf("x_bar", "x̄")
        ),
        "stat_pop_variance" to SupplementalSearchMetadata(
            synonyms = listOf("variance", "population variance", "population spread", "pop variance"),
            symbolPatterns = listOf("σ²", "sigma^2")
        ),
        "stat_sample_variance" to SupplementalSearchMetadata(
            synonyms = listOf("variance", "sample variance", "sample spread", "bessel correction"),
            symbolPatterns = listOf("s²", "s^2")
        ),
        "prob_std_dev" to SupplementalSearchMetadata(
            synonyms = listOf("standard deviation", "stddev", "std dev", "spread", "dispersion"),
            abbreviations = listOf("SD", "STD")
        ),
        "stat_z_score" to SupplementalSearchMetadata(
            synonyms = listOf("z score", "z-score", "normal score", "standardized score"),
            symbolPatterns = listOf("(x-μ)/σ", "(x-mu)/sigma")
        ),
        "stat_coeff_variation" to SupplementalSearchMetadata(
            synonyms = listOf("coefficient of variation", "relative dispersion"),
            abbreviations = listOf("CV", "RSD")
        ),
        "stat_iqr" to SupplementalSearchMetadata(
            synonyms = listOf("interquartile range", "outlier fence", "quartiles"),
            abbreviations = listOf("IQR")
        ),
        "stat_pearson_r" to SupplementalSearchMetadata(
            synonyms = listOf("pearson correlation", "correlation coefficient", "r squared"),
            abbreviations = listOf("r", "r²")
        ),
        "stat_linear_regression" to SupplementalSearchMetadata(
            synonyms = listOf("linear regression", "line of best fit", "OLS", "slope intercept regression"),
            abbreviations = listOf("OLS")
        ),

        // Probability
        "prob_classical" to SupplementalSearchMetadata(
            synonyms = listOf("probability formula", "odds", "chance", "likely outcomes")
        ),
        "prob_complement" to SupplementalSearchMetadata(
            synonyms = listOf("complement probability", "not A")
        ),
        "prob_addition" to SupplementalSearchMetadata(
            synonyms = listOf("addition rule probability", "A or B probability")
        ),
        "prob_conditional" to SupplementalSearchMetadata(
            synonyms = listOf("conditional probability", "given probability", "P(A|B)")
        ),
        "prob_bayes" to SupplementalSearchMetadata(
            synonyms = listOf("bayes", "bayes theorem", "prior posterior")
        ),
        "prob_permutations" to SupplementalSearchMetadata(
            synonyms = listOf("permutation", "nPr", "arrangements", "factorial order"),
            abbreviations = listOf("nPr"),
            symbolPatterns = listOf("P(n,r)")
        ),
        "prob_combinations" to SupplementalSearchMetadata(
            synonyms = listOf("combination", "nCr", "choose", "selections", "subset count"),
            abbreviations = listOf("nCr"),
            symbolPatterns = listOf("C(n,r)")
        ),
        "prob_expected_value" to SupplementalSearchMetadata(
            synonyms = listOf("expected value", "expectation", "mean random variable", "E[X]")
        ),
        "prob_binomial_dist" to SupplementalSearchMetadata(
            synonyms = listOf("binomial distribution", "binomial probability", "PMF binomial")
        ),
        "prob_poisson_dist" to SupplementalSearchMetadata(
            synonyms = listOf("poisson distribution", "poisson probability", "lambda rate")
        ),

        // Commercial Math
        "fin_simple_interest" to SupplementalSearchMetadata(
            synonyms = listOf("simple interest", "interest calculation", "loan interest", "SI"),
            abbreviations = listOf("SI"),
            symbolPatterns = listOf("P*r*t", "PRT")
        ),
        "fin_compound_interest" to SupplementalSearchMetadata(
            synonyms = listOf("compound interest", "accumulated interest", "CI", "compounding"),
            abbreviations = listOf("CI")
        ),
        "fin_continuous_compound" to SupplementalSearchMetadata(
            synonyms = listOf("continuous interest", "continuous compound"),
            abbreviations = listOf("PERT"),
            symbolPatterns = listOf("Pe^(rt)")
        ),
        "fin_profit_loss_pct" to SupplementalSearchMetadata(
            synonyms = listOf("profit percentage", "loss percentage", "profit and loss", "markup")
        ),
        "fin_gross_margin" to SupplementalSearchMetadata(
            synonyms = listOf("gross margin", "margin percentage", "revenue margin")
        ),
        "fin_discount" to SupplementalSearchMetadata(
            synonyms = listOf("discount formula", "sale price", "percent off", "markdown")
        ),
        "fin_cagr" to SupplementalSearchMetadata(
            synonyms = listOf("compound annual growth rate", "investment growth"),
            abbreviations = listOf("CAGR")
        ),
        "fin_emi" to SupplementalSearchMetadata(
            synonyms = listOf("EMI", "EMI formula", "loan EMI", "monthly loan payment", "equated monthly installment", "mortgage payment"),
            abbreviations = listOf("EMI", "PMT")
        ),
        "fin_present_value" to SupplementalSearchMetadata(
            synonyms = listOf("present value", "discounting", "future value to present"),
            abbreviations = listOf("PV", "FV", "TVM")
        ),

        // Physics
        "phys_kinematics_v" to SupplementalSearchMetadata(
            synonyms = listOf("kinematics", "velocity", "acceleration", "final velocity", "speed time acceleration"),
            symbolPatterns = listOf("v=u+at", "v=v0+at")
        ),
        "phys_kinematics" to SupplementalSearchMetadata(
            synonyms = listOf("kinematics", "displacement", "distance acceleration time", "motion equation"),
            symbolPatterns = listOf("s=ut+1/2at^2", "s=v0t+0.5at^2")
        ),
        "phys_kinematics_v2" to SupplementalSearchMetadata(
            synonyms = listOf("kinematics", "velocity displacement", "stopping distance"),
            symbolPatterns = listOf("v^2=u^2+2as", "v²=v0²+2as")
        ),
        "phys_newton2" to SupplementalSearchMetadata(
            synonyms = listOf("force", "mass acceleration", "force mass acceleration", "newtons law", "newton second law"),
            symbolPatterns = listOf("F=ma", "F=m*a"),
            unitTerms = listOf("newton", "newtons", "N", "kg", "m/s2")
        ),
        "phys_momentum" to SupplementalSearchMetadata(
            synonyms = listOf("momentum", "mass velocity"),
            symbolPatterns = listOf("p=mv")
        ),
        "phys_work" to SupplementalSearchMetadata(
            synonyms = listOf("work done", "work force distance", "energy transfer"),
            unitTerms = listOf("joule", "joules", "J", "newton", "N")
        ),
        "phys_kinetic" to SupplementalSearchMetadata(
            synonyms = listOf("kinetic energy", "energy of motion", "KE"),
            abbreviations = listOf("KE"),
            symbolPatterns = listOf("1/2mv^2", "0.5mv^2", "1/2mv²"),
            unitTerms = listOf("joule", "joules", "J")
        ),
        "phys_potential" to SupplementalSearchMetadata(
            synonyms = listOf("potential energy", "gravitational energy", "mgh", "gravitation energy"),
            abbreviations = listOf("PE", "GPE"),
            symbolPatterns = listOf("mgh", "PE=mgh"),
            unitTerms = listOf("joule", "joules", "J")
        ),
        "phys_power" to SupplementalSearchMetadata(
            synonyms = listOf("mechanical power", "power work time", "force velocity power"),
            unitTerms = listOf("watt", "watts", "W", "horsepower", "hp")
        ),
        "phys_gravitation" to SupplementalSearchMetadata(
            synonyms = listOf("gravitation", "gravity", "universal gravitation", "newtons gravitation", "gravitational force"),
            symbolPatterns = listOf("Gm1m2/r^2", "G*m1*m2/r^2")
        ),
        "phys_density" to SupplementalSearchMetadata(
            synonyms = listOf("density", "mass per volume", "mass volume density"),
            symbolPatterns = listOf("m/V", "rho=m/V", "ρ=m/V"),
            unitTerms = listOf("kg/m3", "kg/m³", "g/cm3", "g/cm³", "g/L")
        ),
        "phys_ohm" to SupplementalSearchMetadata(
            synonyms = listOf("electricity", "electrical", "resistance", "electric resistance", "voltage", "current", "ohm", "ohms law", "resistor", "circuit"),
            symbolPatterns = listOf("V=IR", "V=I*R", "I=V/R", "R=V/I"),
            unitTerms = listOf("volt", "volts", "V", "amp", "amps", "ampere", "A", "ohm", "ohms", "Ω")
        ),
        "phys_electric_power" to SupplementalSearchMetadata(
            synonyms = listOf("electricity", "electrical", "resistance", "electric power", "circuit power", "wattage", "voltage current power"),
            symbolPatterns = listOf("P=VI", "P=I^2R", "P=V^2/R", "P=I²R", "P=V²/R"),
            unitTerms = listOf("watt", "watts", "W", "volt", "V", "amp", "A", "ohm", "ohms", "Ω")
        ),
        "phys_wave" to SupplementalSearchMetadata(
            synonyms = listOf("wave speed", "wave equation", "wavelength frequency", "frequency wave"),
            symbolPatterns = listOf("v=fλ", "v=f*lambda"),
            unitTerms = listOf("hertz", "Hz", "m/s")
        )
    )
}
