package com.example.formula.solvers

import com.example.data.catalog.AngleUnit
import com.example.data.catalog.CalculationReadiness
import com.example.data.catalog.FormulaCalculationSpec
import com.example.data.catalog.FormulaConstant
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.SolverMode
import com.example.data.catalog.UnitDimension
import com.example.data.catalog.VariableDataType
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaModeRegistration
import com.example.formula.FormulaRegistration
import com.example.formula.FormulaSolveRequest
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import com.example.formula.solvers.SolverDsl.executeSafe
import com.example.formula.solvers.SolverDsl.point2DInput
import com.example.formula.solvers.SolverDsl.point3DInput
import com.example.formula.solvers.SolverDsl.reqNonNegative
import com.example.formula.solvers.SolverDsl.reqPositive
import com.example.formula.solvers.SolverDsl.reqPositiveInt
import com.example.formula.solvers.SolverDsl.reqScalar
import com.example.formula.solvers.SolverDsl.scalarInput
import com.example.formula.solvers.SolverDsl.scalarOutput
import com.example.formula.solvers.SolverDsl.success
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.sqrt

/**
 * Explicit Kotlin solvers for Geometry (13), Mensuration (11), Trigonometry (6),
 * and Coordinate Geometry (6). Total: 36 executable formulas.
 */
internal object GeometryAndTrigSolvers {

    private val piConst = FormulaConstant(
        id = "const_pi",
        symbol = "π",
        value = PI,
        description = "Mathematical constant π (≈ 3.141592653589793)",
        isUserEditable = false
    )

    val registrations: List<FormulaRegistration> = listOf(
        // ==================== GEOMETRY (13 executable) ====================
        multiMode(
            formulaId = "geo_pythagorean",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            modes = listOf(
                modeDef(
                    modeId = "solve_hypotenuse",
                    label = "Find Hypotenuse (c)",
                    inputs = listOf(
                        scalarInput("leg_a", "Leg a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                        scalarInput("leg_b", "Leg b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
                    ),
                    outputIds = listOf("hyp_c")
                ) { req ->
                    val a = reqPositive(req, "leg_a", "Leg a", UnitDimension.LENGTH)
                    val b = reqPositive(req, "leg_b", "Leg b", UnitDimension.LENGTH)
                    success(scalarOutput(req, "hyp_c", "Hypotenuse", "c", FormulaMathHelpers.safeHypot2(a, b), UnitDimension.LENGTH))
                },
                modeDef(
                    modeId = "solve_leg_a",
                    label = "Find Leg (a)",
                    inputs = listOf(
                        scalarInput("hyp_c", "Hypotenuse c (> b)", "c", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                        scalarInput("leg_b", "Leg b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
                    ),
                    outputIds = listOf("leg_a")
                ) { req ->
                    val c = reqPositive(req, "hyp_c", "Hypotenuse c", UnitDimension.LENGTH)
                    val b = reqPositive(req, "leg_b", "Leg b", UnitDimension.LENGTH)
                    if (c <= b) throw DomainFailureException("For a right triangle, the hypotenuse c must be strictly greater than leg b.")
                    val a = sqrt(c - b) * sqrt(c + b)
                    success(scalarOutput(req, "leg_a", "Leg a", "a", a, UnitDimension.LENGTH))
                },
                modeDef(
                    modeId = "solve_leg_b",
                    label = "Find Leg (b)",
                    inputs = listOf(
                        scalarInput("hyp_c", "Hypotenuse c (> a)", "c", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                        scalarInput("leg_a", "Leg a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
                    ),
                    outputIds = listOf("leg_b")
                ) { req ->
                    val c = reqPositive(req, "hyp_c", "Hypotenuse c", UnitDimension.LENGTH)
                    val a = reqPositive(req, "leg_a", "Leg a", UnitDimension.LENGTH)
                    if (c <= a) throw DomainFailureException("For a right triangle, the hypotenuse c must be strictly greater than leg a.")
                    val b = sqrt(c - a) * sqrt(c + a)
                    success(scalarOutput(req, "leg_b", "Leg b", "b", b, UnitDimension.LENGTH))
                }
            )
        ),

        singleMode(
            formulaId = "geo_triangle_area",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("base_b", "Base b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val b = reqPositive(req, "base_b", "Base b", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "area_a", "Area", "A", 0.5 * b * h, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "geo_heron",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("side_a", "Side a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("side_b", "Side b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("side_c", "Side c", "c", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a", "semi_s")
        ) { req ->
            val a = reqPositive(req, "side_a", "Side a", UnitDimension.LENGTH)
            val b = reqPositive(req, "side_b", "Side b", UnitDimension.LENGTH)
            val c = reqPositive(req, "side_c", "Side c", UnitDimension.LENGTH)
            val area = FormulaMathHelpers.heronAreaStable(a, b, c)
            val s = 0.5 * (a + b + c)
            success(
                scalarOutput(req, "area_a", "Triangle Area", "A", area, UnitDimension.AREA),
                scalarOutput(req, "semi_s", "Semi-perimeter", "s", s, UnitDimension.LENGTH, note = "Intermediate value")
            )
        },

        singleMode(
            formulaId = "geo_equilateral_area",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("side_a", "Side length a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_A")
        ) { req ->
            val a = reqPositive(req, "side_a", "Side a", UnitDimension.LENGTH)
            val area = (sqrt(3.0) / 4.0) * a * a
            success(scalarOutput(req, "area_A", "Area", "A", area, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "geo_rectangle_area",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("length_l", "Length l", "l", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("width_w", "Width w", "w", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a", "perim_p")
        ) { req ->
            val l = reqPositive(req, "length_l", "Length l", UnitDimension.LENGTH)
            val w = reqPositive(req, "width_w", "Width w", UnitDimension.LENGTH)
            success(
                scalarOutput(req, "area_a", "Area", "A", l * w, UnitDimension.AREA),
                scalarOutput(req, "perim_p", "Perimeter", "P", 2.0 * (l + w), UnitDimension.LENGTH)
            )
        },

        singleMode(
            formulaId = "geo_parallelogram_area",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("base_b", "Base b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val b = reqPositive(req, "base_b", "Base b", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "area_a", "Area", "A", b * h, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "geo_trapezoid_area",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("base_a", "Base a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("base_b", "Base b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val a = reqPositive(req, "base_a", "Base a", UnitDimension.LENGTH)
            val b = reqPositive(req, "base_b", "Base b", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "area_a", "Area", "A", 0.5 * (a + b) * h, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "geo_rhombus_area",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("diag_d1", "Diagonal d₁", "d₁", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("diag_d2", "Diagonal d₂", "d₂", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val d1 = reqPositive(req, "diag_d1", "Diagonal d₁", UnitDimension.LENGTH)
            val d2 = reqPositive(req, "diag_d2", "Diagonal d₂", UnitDimension.LENGTH)
            success(scalarOutput(req, "area_a", "Area", "A", 0.5 * d1 * d2, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "geo_circle_area",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            success(scalarOutput(req, "area_a", "Area", "A", PI * r * r, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "geo_circle_circumference",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("circ_c")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            success(scalarOutput(req, "circ_c", "Circumference", "C", 2.0 * PI * r, UnitDimension.LENGTH))
        },

        singleMode(
            formulaId = "geo_sector_area",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            requiresAngleUnit = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("angle_theta", "Central angle θ", "θ", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true)
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            val theta = reqPositive(req, "angle_theta", "Central angle θ")
            val thetaRad = FormulaMathHelpers.toRadians(theta, req.angleUnit)
            val warnings = if (thetaRad > 2.0 * PI + 1e-12) {
                listOf("Angle exceeds a full circle (360° / 2π rad).")
            } else emptyList()
            success(scalarOutput(req, "area_a", "Sector Area", "A", 0.5 * r * r * thetaRad, UnitDimension.AREA), warnings = warnings)
        },

        singleMode(
            formulaId = "geo_arc_length",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            requiresAngleUnit = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("angle_theta", "Central angle θ", "θ", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true)
            ),
            outputIds = listOf("arc_l")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            val theta = reqPositive(req, "angle_theta", "Central angle θ")
            val thetaRad = FormulaMathHelpers.toRadians(theta, req.angleUnit)
            val warnings = if (thetaRad > 2.0 * PI + 1e-12) {
                listOf("Angle exceeds a full circle (360° / 2π rad).")
            } else emptyList()
            success(scalarOutput(req, "arc_l", "Arc Length", "L", r * thetaRad, UnitDimension.LENGTH), warnings = warnings)
        },

        singleMode(
            formulaId = "geo_polygon_angles",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            inputs = listOf(
                scalarInput("sides_n", "Number of sides n (≥ 3)", "n", VariableDataType.POSITIVE_INTEGER)
            ),
            outputIds = listOf("sum_s", "regular_angle")
        ) { req ->
            val n = reqPositiveInt(req, "sides_n", "Number of sides n")
            if (n < 3L) throw FieldValidationException("sides_n", "A polygon must have at least 3 sides (n ≥ 3).")
            val total = (n - 2L).toDouble() * 180.0
            val eachRegular = total / n.toDouble()
            success(
                scalarOutput(req, "sum_s", "Sum of Interior Angles", "S", total, defaultUnit = "°"),
                scalarOutput(req, "regular_angle", "Each Regular Interior Angle", "S/n", eachRegular, defaultUnit = "°")
            )
        },

        // ==================== MENSURATION (11 executable) ====================
        singleMode(
            formulaId = "men_cube_volume_sa",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("edge_a", "Edge length a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v", "surface_sa")
        ) { req ->
            val a = reqPositive(req, "edge_a", "Edge a", UnitDimension.LENGTH)
            success(
                scalarOutput(req, "volume_v", "Volume", "V", a * a * a, UnitDimension.VOLUME),
                scalarOutput(req, "surface_sa", "Surface Area", "SA", 6.0 * a * a, UnitDimension.AREA)
            )
        },

        singleMode(
            formulaId = "men_cuboid_volume_sa",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("length_l", "Length l", "l", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("width_w", "Width w", "w", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v", "surface_sa")
        ) { req ->
            val l = reqPositive(req, "length_l", "Length l", UnitDimension.LENGTH)
            val w = reqPositive(req, "width_w", "Width w", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(
                scalarOutput(req, "volume_v", "Volume", "V", l * w * h, UnitDimension.VOLUME),
                scalarOutput(req, "surface_sa", "Surface Area", "SA", 2.0 * (l * w + w * h + h * l), UnitDimension.AREA)
            )
        },

        singleMode(
            formulaId = "geo_cylinder_volume",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "volume_v", "Volume", "V", PI * r * r * h, UnitDimension.VOLUME))
        },

        singleMode(
            formulaId = "men_cylinder_sa",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("surface_sa")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "surface_sa", "Total Surface Area", "SA", 2.0 * PI * r * (r + h), UnitDimension.AREA))
        },

        singleMode(
            formulaId = "men_cone_volume",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Base radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "volume_v", "Volume", "V", (PI / 3.0) * r * r * h, UnitDimension.VOLUME))
        },

        multiMode(
            formulaId = "men_cone_sa",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            modes = listOf(
                modeDef(
                    modeId = "from_height",
                    label = "From Radius & Height",
                    inputs = listOf(
                        scalarInput("radius_r", "Base radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                        scalarInput("height_h", "Perpendicular height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
                    ),
                    outputIds = listOf("surface_sa", "slant_l")
                ) { req ->
                    val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
                    val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
                    val l = FormulaMathHelpers.safeHypot2(r, h)
                    success(
                        scalarOutput(req, "surface_sa", "Total Surface Area", "SA", PI * r * (r + l), UnitDimension.AREA),
                        scalarOutput(req, "slant_l", "Derived Slant Height", "l", l, UnitDimension.LENGTH)
                    )
                },
                modeDef(
                    modeId = "from_slant",
                    label = "From Radius & Slant Height",
                    inputs = listOf(
                        scalarInput("radius_r", "Base radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                        scalarInput("slant_l", "Slant height l (≥ r)", "l", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
                    ),
                    outputIds = listOf("surface_sa")
                ) { req ->
                    val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
                    val l = reqPositive(req, "slant_l", "Slant height l", UnitDimension.LENGTH)
                    if (l < r) throw DomainFailureException("Slant height l must be greater than or equal to base radius r.")
                    success(scalarOutput(req, "surface_sa", "Total Surface Area", "SA", PI * r * (r + l), UnitDimension.AREA))
                }
            )
        ),

        singleMode(
            formulaId = "geo_sphere_volume",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            success(scalarOutput(req, "volume_v", "Volume", "V", (4.0 / 3.0) * PI * r * r * r, UnitDimension.VOLUME))
        },

        singleMode(
            formulaId = "men_sphere_sa",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("surface_sa")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            success(scalarOutput(req, "surface_sa", "Surface Area", "SA", 4.0 * PI * r * r, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "men_hemisphere_volume_sa",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("radius_r", "Radius r", "r", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v", "surface_tsa")
        ) { req ->
            val r = reqPositive(req, "radius_r", "Radius r", UnitDimension.LENGTH)
            success(
                scalarOutput(req, "volume_v", "Volume", "V", (2.0 / 3.0) * PI * r * r * r, UnitDimension.VOLUME),
                scalarOutput(req, "surface_tsa", "Total Surface Area", "TSA", 3.0 * PI * r * r, UnitDimension.AREA)
            )
        },

        singleMode(
            formulaId = "men_pyramid_volume",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            inputs = listOf(
                scalarInput("base_area_b", "Base area B", "B", VariableDataType.POSITIVE_REAL, UnitDimension.AREA, "m²"),
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v")
        ) { req ->
            val b = reqPositive(req, "base_area_b", "Base area B", UnitDimension.AREA)
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            success(scalarOutput(req, "volume_v", "Volume", "V", (b * h) / 3.0, UnitDimension.VOLUME))
        },

        singleMode(
            formulaId = "men_frustum_volume",
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            supportsUnitConversion = true,
            constants = listOf(piConst),
            inputs = listOf(
                scalarInput("height_h", "Height h", "h", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("radius_R", "Larger radius R", "R", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("radius_r", "Smaller radius r (≥ 0)", "r", VariableDataType.NON_NEGATIVE_REAL, UnitDimension.LENGTH, "m")
            ),
            outputIds = listOf("volume_v")
        ) { req ->
            val h = reqPositive(req, "height_h", "Height h", UnitDimension.LENGTH)
            val bigR = reqPositive(req, "radius_R", "Larger radius R", UnitDimension.LENGTH)
            val smallR = reqNonNegative(req, "radius_r", "Smaller radius r", UnitDimension.LENGTH)
            val volume = (PI / 3.0) * h * (bigR * bigR + bigR * smallR + smallR * smallR)
            val note = when {
                smallR == 0.0 -> "r = 0: reduces to cone volume"
                bigR == smallR -> "R = r: reduces to cylinder volume"
                else -> null
            }
            val warnings = if (smallR > bigR) {
                listOf("Entered r > R; the conical frustum volume formula is symmetric in R and r, so the swapped frustum volume is shown.")
            } else emptyList()
            success(scalarOutput(req, "volume_v", "Volume", "V", volume, UnitDimension.VOLUME, note = note), warnings = warnings)
        },

        // ==================== TRIGONOMETRY (6 executable) ====================
        multiMode(
            formulaId = "trig_law_sines",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            requiresAngleUnit = true,
            modes = listOf(
                modeDef(
                    modeId = "find_side",
                    label = "Find Side (b from a, A, B)",
                    requiresAngleUnit = true,
                    inputs = listOf(
                        scalarInput("side_a", "Side a", "a", VariableDataType.POSITIVE_REAL),
                        scalarInput("angle_A", "Angle A (opposite a)", "A", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true),
                        scalarInput("angle_B", "Angle B (opposite b)", "B", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true)
                    ),
                    outputIds = listOf("side_b", "angle_C", "side_c")
                ) { req ->
                    val a = reqPositive(req, "side_a", "Side a")
                    val angleA = reqPositive(req, "angle_A", "Angle A")
                    val angleB = reqPositive(req, "angle_B", "Angle B")
                    val degA = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(angleA, req.angleUnit), AngleUnit.DEG)
                    val degB = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(angleB, req.angleUnit), AngleUnit.DEG)
                    if (degA >= 180.0 || degB >= 180.0 || degA + degB >= 180.0) {
                        throw DomainFailureException("Triangle angles must be positive and satisfy A + B < 180°.")
                    }
                    val degC = 180.0 - degA - degB
                    val sinA = FormulaMathHelpers.sinSafe(angleA, req.angleUnit)
                    val sinB = FormulaMathHelpers.sinSafe(angleB, req.angleUnit)
                    val sinC = FormulaMathHelpers.sinSafe(degC, AngleUnit.DEG)
                    val b = a * sinB / sinA
                    val c = a * sinC / sinA
                    val angleCDisplay = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(degC, AngleUnit.DEG), req.angleUnit)
                    success(
                        scalarOutput(req, "side_b", "Side b", "b", b),
                        scalarOutput(req, "angle_C", "Angle C", "C", angleCDisplay, defaultUnit = req.angleUnit.symbol),
                        scalarOutput(req, "side_c", "Side c", "c", c)
                    )
                },
                modeDef(
                    modeId = "ssa_ambiguous",
                    label = "SSA (Find Angle B)",
                    requiresAngleUnit = true,
                    inputs = listOf(
                        scalarInput("side_a", "Side a (opposite A)", "a", VariableDataType.POSITIVE_REAL),
                        scalarInput("side_b", "Side b (opposite B)", "b", VariableDataType.POSITIVE_REAL),
                        scalarInput("angle_A", "Angle A", "A", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true)
                    ),
                    outputIds = listOf("angle_B", "angle_C")
                ) { req ->
                    val a = reqPositive(req, "side_a", "Side a")
                    val b = reqPositive(req, "side_b", "Side b")
                    val angleA = reqPositive(req, "angle_A", "Angle A")
                    val degA = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(angleA, req.angleUnit), AngleUnit.DEG)
                    if (degA >= 180.0) throw DomainFailureException("Triangle angle A must satisfy 0° < A < 180°.")
                    val sinB = (b * FormulaMathHelpers.sinSafe(angleA, req.angleUnit)) / a
                    if (sinB > 1.0 + 1e-12) {
                        throw DomainFailureException("No valid triangle exists (sin(B) = ${FormulaMathHelpers.formatDouble(sinB)} > 1).")
                    }
                    val clamped = FormulaMathHelpers.clampUnitIntervalOrThrow(sinB, 1e-12, "sin(B)")
                    val degB1 = FormulaMathHelpers.fromRadians(asin(clamped), AngleUnit.DEG)
                    val degB2 = 180.0 - degB1
                    val valid1 = degA + degB1 < 180.0 - 1e-10
                    val valid2 = abs(degB2 - degB1) > 1e-9 && degA + degB2 < 180.0 - 1e-10
                    if (!valid1 && !valid2) {
                        throw DomainFailureException("No valid triangle exists for the given SSA values.")
                    }
                    val b1Disp = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(degB1, AngleUnit.DEG), req.angleUnit)
                    val c1Disp = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(180.0 - degA - degB1, AngleUnit.DEG), req.angleUnit)
                    if (valid2) {
                        val b2Disp = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(degB2, AngleUnit.DEG), req.angleUnit)
                        val c2Disp = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(180.0 - degA - degB2, AngleUnit.DEG), req.angleUnit)
                        success(
                            OutputItem(
                                "angle_B", "Angle B (Ambiguous SSA)", "B",
                                SolverValue.RootSet("2 valid triangles", listOf(SolverValue.Scalar(b1Disp), SolverValue.Scalar(b2Disp))),
                                unit = req.angleUnit.symbol
                            ),
                            OutputItem(
                                "angle_C", "Corresponding Angle C", "C",
                                SolverValue.RootSet("2 valid values", listOf(SolverValue.Scalar(c1Disp), SolverValue.Scalar(c2Disp))),
                                unit = req.angleUnit.symbol
                            ),
                            warnings = listOf("Ambiguous SSA case yields two distinct valid triangles.")
                        )
                    } else {
                        success(
                            scalarOutput(req, "angle_B", "Angle B", "B", b1Disp, defaultUnit = req.angleUnit.symbol, note = "1 unique triangle"),
                            scalarOutput(req, "angle_C", "Angle C", "C", c1Disp, defaultUnit = req.angleUnit.symbol)
                        )
                    }
                }
            )
        ),

        multiMode(
            formulaId = "trig_law_cosines",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            requiresAngleUnit = true,
            modes = listOf(
                modeDef(
                    modeId = "sas_find_side",
                    label = "SAS (Find Side c)",
                    requiresAngleUnit = true,
                    inputs = listOf(
                        scalarInput("side_a", "Side a", "a", VariableDataType.POSITIVE_REAL),
                        scalarInput("side_b", "Side b", "b", VariableDataType.POSITIVE_REAL),
                        scalarInput("angle_C", "Included angle C", "C", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true)
                    ),
                    outputIds = listOf("side_c")
                ) { req ->
                    val a = reqPositive(req, "side_a", "Side a")
                    val b = reqPositive(req, "side_b", "Side b")
                    val angleC = reqPositive(req, "angle_C", "Angle C")
                    val degC = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(angleC, req.angleUnit), AngleUnit.DEG)
                    if (degC >= 180.0) throw DomainFailureException("Included angle C must be strictly between 0° and 180°.")
                    val c2 = (a * a + b * b - 2.0 * a * b * FormulaMathHelpers.cosSafe(angleC, req.angleUnit)).coerceAtLeast(0.0)
                    success(scalarOutput(req, "side_c", "Side c", "c", sqrt(c2)))
                },
                modeDef(
                    modeId = "sss_find_angle",
                    label = "SSS (Find Angle C)",
                    requiresAngleUnit = true,
                    inputs = listOf(
                        scalarInput("side_a", "Side a", "a", VariableDataType.POSITIVE_REAL),
                        scalarInput("side_b", "Side b", "b", VariableDataType.POSITIVE_REAL),
                        scalarInput("side_c", "Side c (opposite C)", "c", VariableDataType.POSITIVE_REAL)
                    ),
                    outputIds = listOf("angle_C")
                ) { req ->
                    val a = reqPositive(req, "side_a", "Side a")
                    val b = reqPositive(req, "side_b", "Side b")
                    val c = reqPositive(req, "side_c", "Side c")
                    if (a + b <= c || a + c <= b || b + c <= a) {
                        throw DomainFailureException("Triangle inequality violated: the sum of any two sides must exceed the third.")
                    }
                    val maxSide = maxOf(a, b, c)
                    val sa = a / maxSide
                    val sb = b / maxSide
                    val sc = c / maxSide
                    val cosC = FormulaMathHelpers.clampUnitIntervalOrThrow(
                        (sa * sa + sb * sb - sc * sc) / (2.0 * sa * sb),
                        tolerance = 1e-12,
                        label = "cos(C)"
                    )
                    val angleC = FormulaMathHelpers.fromRadians(acos(cosC), req.angleUnit)
                    success(scalarOutput(req, "angle_C", "Angle C", "C", angleC, defaultUnit = req.angleUnit.symbol))
                }
            )
        ),

        singleMode(
            formulaId = "trig_triangle_sas_area",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            supportsUnitConversion = true,
            requiresAngleUnit = true,
            inputs = listOf(
                scalarInput("side_a", "Side a", "a", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("side_b", "Side b", "b", VariableDataType.POSITIVE_REAL, UnitDimension.LENGTH, "m"),
                scalarInput("angle_C", "Included angle C", "C", VariableDataType.POSITIVE_REAL, requiresAngleUnit = true)
            ),
            outputIds = listOf("area_a")
        ) { req ->
            val a = reqPositive(req, "side_a", "Side a", UnitDimension.LENGTH)
            val b = reqPositive(req, "side_b", "Side b", UnitDimension.LENGTH)
            val angleC = reqPositive(req, "angle_C", "Angle C")
            val degC = FormulaMathHelpers.fromRadians(FormulaMathHelpers.toRadians(angleC, req.angleUnit), AngleUnit.DEG)
            if (degC >= 180.0) throw DomainFailureException("Included angle C must be strictly between 0° and 180°.")
            val area = 0.5 * a * b * FormulaMathHelpers.sinSafe(angleC, req.angleUnit)
            success(scalarOutput(req, "area_a", "Triangle Area", "A", area, UnitDimension.AREA))
        },

        singleMode(
            formulaId = "trig_tan_sum",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            requiresAngleUnit = true,
            inputs = listOf(
                scalarInput("angle_alpha", "Angle α", "α", requiresAngleUnit = true),
                scalarInput("angle_beta", "Angle β", "β", requiresAngleUnit = true)
            ),
            outputIds = listOf("tan_sum_out")
        ) { req ->
            val alpha = reqScalar(req, "angle_alpha", "Angle α")
            val beta = reqScalar(req, "angle_beta", "Angle β")
            val tanA = FormulaMathHelpers.tanSafe(alpha, req.angleUnit)
            val tanB = FormulaMathHelpers.tanSafe(beta, req.angleUnit)
            val denom = 1.0 - tanA * tanB
            if (abs(denom) < 1e-12 || FormulaMathHelpers.isTanSingular(alpha + beta, req.angleUnit)) {
                throw DomainFailureException("tan(α + β) is undefined because 1 - tan(α)·tan(β) = 0.")
            }
            success(scalarOutput(req, "tan_sum_out", "tan(α + β)", "tan(α+β)", (tanA + tanB) / denom))
        },

        singleMode(
            formulaId = "trig_double_sin",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            requiresAngleUnit = true,
            inputs = listOf(
                scalarInput("angle_theta", "Angle θ", "θ", requiresAngleUnit = true)
            ),
            outputIds = listOf("sin_2theta_out")
        ) { req ->
            val theta = reqScalar(req, "angle_theta", "Angle θ")
            val result = 2.0 * FormulaMathHelpers.sinSafe(theta, req.angleUnit) * FormulaMathHelpers.cosSafe(theta, req.angleUnit)
            success(scalarOutput(req, "sin_2theta_out", "sin(2θ)", "sin(2θ)", result))
        },

        multiMode(
            formulaId = "trig_deg_rad",
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(piConst),
            modes = listOf(
                modeDef(
                    modeId = "deg_to_rad",
                    label = "Degrees → Radians",
                    inputs = listOf(scalarInput("theta_deg", "Angle in degrees", "θ_deg", unitLabel = "°")),
                    outputIds = listOf("theta_rad")
                ) { req ->
                    val deg = reqScalar(req, "theta_deg", "Angle in degrees")
                    success(scalarOutput(req, "theta_rad", "Radians", "θ_rad", deg * (PI / 180.0), defaultUnit = "rad"))
                },
                modeDef(
                    modeId = "rad_to_deg",
                    label = "Radians → Degrees",
                    inputs = listOf(scalarInput("theta_rad", "Angle in radians", "θ_rad", unitLabel = "rad")),
                    outputIds = listOf("theta_deg")
                ) { req ->
                    val rad = reqScalar(req, "theta_rad", "Angle in radians")
                    success(scalarOutput(req, "theta_deg", "Degrees", "θ_deg", rad * (180.0 / PI), defaultUnit = "°"))
                }
            )
        ),

        // ==================== COORDINATE GEOMETRY (6 executable T3) ====================
        singleMode(
            formulaId = "coord_distance",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                point2DInput("pt_1", "Point 1", "P₁", "x1", "x₁", "y1", "y₁"),
                point2DInput("pt_2", "Point 2", "P₂", "x2", "x₂", "y2", "y₂")
            ),
            outputIds = listOf("dist_d")
        ) { req ->
            val x1 = reqScalar(req, "x1", "x₁")
            val y1 = reqScalar(req, "y1", "y₁")
            val x2 = reqScalar(req, "x2", "x₂")
            val y2 = reqScalar(req, "y2", "y₂")
            val d = FormulaMathHelpers.safeHypot2(x2 - x1, y2 - y1)
            success(scalarOutput(req, "dist_d", "Distance", "d", d))
        },

        singleMode(
            formulaId = "coord_distance_3d",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                point3DInput("pt_1", "Point 1", "P₁", "x1", "x₁", "y1", "y₁", "z1", "z₁"),
                point3DInput("pt_2", "Point 2", "P₂", "x2", "x₂", "y2", "y₂", "z2", "z₂")
            ),
            outputIds = listOf("dist_d")
        ) { req ->
            val x1 = reqScalar(req, "x1", "x₁")
            val y1 = reqScalar(req, "y1", "y₁")
            val z1 = reqScalar(req, "z1", "z₁")
            val x2 = reqScalar(req, "x2", "x₂")
            val y2 = reqScalar(req, "y2", "y₂")
            val z2 = reqScalar(req, "z2", "z₂")
            val d = FormulaMathHelpers.safeHypot3(x2 - x1, y2 - y1, z2 - z1)
            success(scalarOutput(req, "dist_d", "3D Distance", "d", d))
        },

        singleMode(
            formulaId = "coord_midpoint",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                point2DInput("pt_1", "Endpoint 1", "P₁", "x1", "x₁", "y1", "y₁"),
                point2DInput("pt_2", "Endpoint 2", "P₂", "x2", "x₂", "y2", "y₂")
            ),
            outputIds = listOf("midpoint_m")
        ) { req ->
            val x1 = reqScalar(req, "x1", "x₁")
            val y1 = reqScalar(req, "y1", "y₁")
            val x2 = reqScalar(req, "x2", "x₂")
            val y2 = reqScalar(req, "y2", "y₂")
            val mx = FormulaMathHelpers.ensureFinite(x1 + 0.5 * (x2 - x1), "Midpoint x")
            val my = FormulaMathHelpers.ensureFinite(y1 + 0.5 * (y2 - y1), "Midpoint y")
            success(OutputItem("midpoint_m", "Midpoint", "M", SolverValue.Point2D(mx, my)))
        },

        singleMode(
            formulaId = "coord_section",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                point2DInput("pt_1", "Endpoint 1", "P₁", "x1", "x₁", "y1", "y₁"),
                point2DInput("pt_2", "Endpoint 2", "P₂", "x2", "x₂", "y2", "y₂"),
                scalarInput("ratio_m", "Ratio m", "m", VariableDataType.POSITIVE_REAL),
                scalarInput("ratio_n", "Ratio n", "n", VariableDataType.POSITIVE_REAL)
            ),
            outputIds = listOf("point_p")
        ) { req ->
            val x1 = reqScalar(req, "x1", "x₁")
            val y1 = reqScalar(req, "y1", "y₁")
            val x2 = reqScalar(req, "x2", "x₂")
            val y2 = reqScalar(req, "y2", "y₂")
            val m = reqPositive(req, "ratio_m", "Ratio m")
            val n = reqPositive(req, "ratio_n", "Ratio n")
            val denom = m + n
            val px = FormulaMathHelpers.ensureFinite((m / denom) * x2 + (n / denom) * x1, "Point x")
            val py = FormulaMathHelpers.ensureFinite((m / denom) * y2 + (n / denom) * y1, "Point y")
            success(OutputItem("point_p", "Dividing Point", "P", SolverValue.Point2D(px, py)))
        },

        singleMode(
            formulaId = "coord_slope",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                point2DInput("pt_1", "Point 1", "P₁", "x1", "x₁", "y1", "y₁"),
                point2DInput("pt_2", "Point 2", "P₂", "x2", "x₂", "y2", "y₂")
            ),
            outputIds = listOf("slope_m")
        ) { req ->
            val x1 = reqScalar(req, "x1", "x₁")
            val y1 = reqScalar(req, "y1", "y₁")
            val x2 = reqScalar(req, "x2", "x₂")
            val y2 = reqScalar(req, "y2", "y₂")
            val dx = x2 - x1
            if (dx == 0.0) throw DomainFailureException("Vertical line (x₂ = x₁): slope is undefined.")
            val dy = y2 - y1
            val note = if (dy == 0.0) "Horizontal line" else null
            success(scalarOutput(req, "slope_m", "Slope", "m", dy / dx, note = note))
        },

        singleMode(
            formulaId = "coord_point_line_dist",
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            inputs = listOf(
                point2DInput("pt_0", "Point", "P₀", "x0", "x₀", "y0", "y₀"),
                scalarInput("line_a", "Line coeff A", "A"),
                scalarInput("line_b", "Line coeff B", "B"),
                scalarInput("line_c", "Line const C", "C")
            ),
            outputIds = listOf("dist_d")
        ) { req ->
            val x0 = reqScalar(req, "x0", "x₀")
            val y0 = reqScalar(req, "y0", "y₀")
            val a = reqScalar(req, "line_a", "A")
            val b = reqScalar(req, "line_b", "B")
            val c = reqScalar(req, "line_c", "C")
            val norm = FormulaMathHelpers.safeHypot2(a, b)
            if (norm == 0.0) throw DomainFailureException("Invalid line: coefficients A and B cannot both be zero (A² + B² > 0).")
            val d = abs(a * x0 + b * y0 + c) / norm
            success(scalarOutput(req, "dist_d", "Perpendicular Distance", "d", d))
        }
    )

    private fun modeDef(
        modeId: String,
        label: String,
        inputs: List<FormulaInputSchema>,
        outputIds: List<String>,
        requiresAngleUnit: Boolean = false,
        block: (FormulaSolveRequest) -> FormulaCalculationResult
    ): FormulaModeRegistration {
        val mode = SolverMode(
            modeId = modeId,
            label = label,
            inputs = inputs,
            outputVariableIds = outputIds,
            requiresAngleUnit = requiresAngleUnit
        )
        return FormulaModeRegistration(mode = mode, solver = { req -> executeSafe { block(req) } })
    }

    private fun singleMode(
        formulaId: String,
        readiness: CalculationReadiness,
        inputs: List<FormulaInputSchema>,
        outputIds: List<String>,
        supportsUnitConversion: Boolean = false,
        constants: List<FormulaConstant> = emptyList(),
        requiresAngleUnit: Boolean = false,
        block: (FormulaSolveRequest) -> FormulaCalculationResult
    ): FormulaRegistration {
        val reg = modeDef("default", "Calculate", inputs, outputIds, requiresAngleUnit, block)
        return FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = formulaId,
                readiness = readiness,
                modes = listOf(reg.mode),
                supportsUnitConversion = supportsUnitConversion,
                constants = constants
            ),
            modeSolvers = listOf(reg)
        )
    }

    private fun multiMode(
        formulaId: String,
        readiness: CalculationReadiness,
        modes: List<FormulaModeRegistration>,
        supportsUnitConversion: Boolean = false,
        constants: List<FormulaConstant> = emptyList(),
        requiresAngleUnit: Boolean = false
    ): FormulaRegistration {
        val specModes = modes.map { it.mode.copy(requiresAngleUnit = it.mode.requiresAngleUnit || requiresAngleUnit) }
        return FormulaRegistration(
            spec = FormulaCalculationSpec(
                formulaId = formulaId,
                readiness = readiness,
                modes = specModes,
                supportsUnitConversion = supportsUnitConversion,
                constants = constants
            ),
            modeSolvers = modes
        )
    }
}
