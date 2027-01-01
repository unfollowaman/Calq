package com.example.formula.examples

import com.example.data.catalog.AngleUnit
import com.example.formula.SolverValue

/**
 * Offline worked examples covering all 36 executable Geometry (13), Mensuration (11),
 * Trigonometry (6), and Coordinate Geometry (6) formulas, plus 6 conceptual T4 examples.
 */
internal object GeometryAndTrigWorkedExamples {

    val examples: List<FormulaWorkedExample> = listOf(
        // ==================== GEOMETRY (13 executable) ====================
        FormulaWorkedExample(
            id = "ex_geo_pythagorean_hyp",
            formulaId = "geo_pythagorean",
            modeId = "solve_hypotenuse",
            title = "Find hypotenuse of a 3-4-5 right triangle",
            problemStatement = "A rectangular garden bed is 3 m wide and 4 m long. Find the length of its diagonal.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("leg_a", "a", "Width", "3", "m"),
                givenVar("leg_b", "b", "Length", "4", "m")
            ),
            scalarInputs = mapOf("leg_a" to "3", "leg_b" to "4"),
            assumptions = listOf("Right angle (90°) between legs a and b."),
            steps = listOf(
                step(1, "Square both legs", "Compute a² and b².", "3² = 9,   4² = 16"),
                step(2, "Add the squares", "Evaluate a² + b².", "9 + 16 = 25", intermediateResult = "25", unit = "m²"),
                step(3, "Take the square root", "Keep the positive geometric length.", "c = √25 = 5", intermediateResult = "5", unit = "m")
            ),
            expectedOutputs = listOf(expectScalar("hyp_c", "Hypotenuse", "c", 5.0, "5 m", unit = "m")),
            finalAnswerSummary = "c = 5 m",
            interpretation = "The diagonal measures exactly 5 m — the classic 3-4-5 Pythagorean triple."
        ),
        FormulaWorkedExample(
            id = "ex_geo_pythagorean_leg_a",
            formulaId = "geo_pythagorean",
            modeId = "solve_leg_a",
            title = "Find missing leg a from c and b",
            problemStatement = "A 13 m ladder leans against a vertical wall with its base 12 m from the wall. How high up the wall does it reach?",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("hyp_c", "c", "Ladder length", "13", "m"),
                givenVar("leg_b", "b", "Base distance", "12", "m")
            ),
            scalarInputs = mapOf("hyp_c" to "13", "leg_b" to "12"),
            assumptions = listOf("Hypotenuse c > b."),
            steps = listOf(
                step(1, "Rearrange for leg a", "Subtract b² from c².", "a = √(c² - b²) = √((c - b)(c + b))"),
                step(2, "Factor difference of squares", "Compute (13 - 12)(13 + 12).", "1 × 25 = 25", intermediateResult = "25", unit = "m²"),
                step(3, "Take square root", "Compute √25.", "a = 5", intermediateResult = "5", unit = "m")
            ),
            expectedOutputs = listOf(expectScalar("leg_a", "Leg a", "a", 5.0, "5 m", unit = "m")),
            finalAnswerSummary = "a = 5 m",
            interpretation = "The top of the ladder rests 5 m above the ground."
        ),
        FormulaWorkedExample(
            id = "ex_geo_pythagorean_leg_b",
            formulaId = "geo_pythagorean",
            modeId = "solve_leg_b",
            title = "Find missing leg b from c and a",
            problemStatement = "A right triangle has hypotenuse 10 cm and one leg measuring 6 cm. Find the other leg.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("hyp_c", "c", "Hypotenuse", "10", "cm"),
                givenVar("leg_a", "a", "Known leg", "6", "cm")
            ),
            scalarInputs = mapOf("hyp_c" to "10", "leg_a" to "6"),
            inputUnits = mapOf("hyp_c" to "cm", "leg_a" to "cm"),
            outputUnits = mapOf("leg_b" to "cm"),
            steps = listOf(
                step(1, "Rearrange for b", "Use b = √(c² - a²).", "b = √(10² - 6²) = √(100 - 36)"),
                step(2, "Simplify", "Take the positive square root of 64.", "b = √64 = 8", intermediateResult = "8", unit = "cm")
            ),
            expectedOutputs = listOf(expectScalar("leg_b", "Leg b", "b", 8.0, "8 cm", unit = "cm")),
            finalAnswerSummary = "b = 8 cm",
            interpretation = "6-8-10 is simply twice the 3-4-5 right triangle."
        ),
        FormulaWorkedExample(
            id = "ex_geo_triangle_area",
            formulaId = "geo_triangle_area",
            modeId = "default",
            title = "Area of a triangle with base and height",
            problemStatement = "Calculate the area of a triangular banner with base 10 m and perpendicular height 6 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("base_b", "b", "Base", "10", "m"),
                givenVar("height_h", "h", "Height", "6", "m")
            ),
            scalarInputs = mapOf("base_b" to "10", "height_h" to "6"),
            steps = listOf(
                step(1, "Apply A = ½ · b · h", "Multiply base by height and divide by 2.", "A = 0.5 × 10 × 6 = 30", intermediateResult = "30", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Area", "A", 30.0, "30 m²", unit = "m²")),
            finalAnswerSummary = "A = 30 m²",
            interpretation = "A triangle occupies half the area of a rectangle with the same base and height."
        ),
        FormulaWorkedExample(
            id = "ex_geo_heron",
            formulaId = "geo_heron",
            modeId = "default",
            title = "Area of a 7-8-9 triangle (SSS)",
            problemStatement = "Find the area of a triangle whose three sides measure 7 m, 8 m, and 9 m.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("side_a", "a", "Side a", "7", "m"),
                givenVar("side_b", "b", "Side b", "8", "m"),
                givenVar("side_c", "c", "Side c", "9", "m")
            ),
            scalarInputs = mapOf("side_a" to "7", "side_b" to "8", "side_c" to "9"),
            assumptions = listOf("Triangle inequality holds: 7 + 8 > 9."),
            steps = listOf(
                step(1, "Find semi-perimeter s", "Add all sides and halve.", "s = (7 + 8 + 9) / 2 = 12", intermediateResult = "12", unit = "m"),
                step(2, "Compute product inside radical", "Multiply s(s-a)(s-b)(s-c).", "12 × 5 × 4 × 3 = 720", intermediateResult = "720", unit = "m⁴"),
                step(3, "Take square root", "Evaluate √720 = 12√5.", "A ≈ 26.8328", intermediateResult = "26.8328", unit = "m²")
            ),
            expectedOutputs = listOf(
                expectScalar("area_a", "Triangle Area", "A", 26.832815729997478, "≈ 26.83 m²", unit = "m²", absTol = 1e-4),
                expectScalar("semi_s", "Semi-perimeter", "s", 12.0, "12 m", unit = "m")
            ),
            finalAnswerSummary = "A ≈ 26.83 m² (s = 12 m)",
            interpretation = "Heron's formula computes triangle area without needing the height or any angle."
        ),
        FormulaWorkedExample(
            id = "ex_geo_equilateral_area",
            formulaId = "geo_equilateral_area",
            modeId = "default",
            title = "Equilateral triangle of side 6 m",
            problemStatement = "Find the area of an equilateral triangle whose sides are each 6 m long.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("side_a", "a", "Side length", "6", "m")),
            scalarInputs = mapOf("side_a" to "6"),
            steps = listOf(
                step(1, "Square the side", "Compute a².", "6² = 36", intermediateResult = "36", unit = "m²"),
                step(2, "Multiply by √3 / 4", "Evaluate 9√3.", "(√3 / 4) × 36 = 9√3 ≈ 15.5885", intermediateResult = "15.5885", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_A", "Area", "A", 15.588457268119894, "≈ 15.59 m²", unit = "m²", absTol = 1e-4)),
            finalAnswerSummary = "A ≈ 15.59 m² (9√3 m²)",
            interpretation = "All three angles are 60° and all three sides are equal."
        ),
        FormulaWorkedExample(
            id = "ex_geo_rectangle_area",
            formulaId = "geo_rectangle_area",
            modeId = "default",
            title = "Area and perimeter of an 8 m × 5 m floor",
            problemStatement = "A rectangular room is 8 m long and 5 m wide. Calculate its floor area and perimeter.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("length_l", "l", "Length", "8", "m"),
                givenVar("width_w", "w", "Width", "5", "m")
            ),
            scalarInputs = mapOf("length_l" to "8", "width_w" to "5"),
            steps = listOf(
                step(1, "Compute area", "Multiply length by width.", "A = 8 × 5 = 40", intermediateResult = "40", unit = "m²"),
                step(2, "Compute perimeter", "Double the sum of length and width.", "P = 2(8 + 5) = 26", intermediateResult = "26", unit = "m")
            ),
            expectedOutputs = listOf(
                expectScalar("area_a", "Area", "A", 40.0, "40 m²", unit = "m²"),
                expectScalar("perim_p", "Perimeter", "P", 26.0, "26 m", unit = "m")
            ),
            finalAnswerSummary = "A = 40 m², P = 26 m",
            interpretation = "You need 40 m² of flooring and 26 m of baseboard trim."
        ),
        FormulaWorkedExample(
            id = "ex_geo_parallelogram_area",
            formulaId = "geo_parallelogram_area",
            modeId = "default",
            title = "Area of a parallelogram",
            problemStatement = "Find the area of a parallelogram with base 12 m and perpendicular height 7 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("base_b", "b", "Base", "12", "m"),
                givenVar("height_h", "h", "Perpendicular height", "7", "m")
            ),
            scalarInputs = mapOf("base_b" to "12", "height_h" to "7"),
            assumptions = listOf("Use perpendicular height h, not slant side length."),
            steps = listOf(
                step(1, "Apply A = b · h", "Multiply base and perpendicular height.", "A = 12 × 7 = 84", intermediateResult = "84", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Area", "A", 84.0, "84 m²", unit = "m²")),
            finalAnswerSummary = "A = 84 m²",
            interpretation = "Rearranging the slanted triangle transforms the parallelogram into a 12 × 7 rectangle."
        ),
        FormulaWorkedExample(
            id = "ex_geo_trapezoid_area",
            formulaId = "geo_trapezoid_area",
            modeId = "default",
            title = "Area of a trapezoid",
            problemStatement = "A trapezoidal garden has parallel bases of 6 m and 10 m, separated by a height of 4 m. Find its area.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("base_a", "a", "Parallel base a", "6", "m"),
                givenVar("base_b", "b", "Parallel base b", "10", "m"),
                givenVar("height_h", "h", "Height", "4", "m")
            ),
            scalarInputs = mapOf("base_a" to "6", "base_b" to "10", "height_h" to "4"),
            steps = listOf(
                step(1, "Average the parallel bases", "Compute (a + b) / 2.", "(6 + 10) / 2 = 8", intermediateResult = "8", unit = "m"),
                step(2, "Multiply by height", "Scale the average width by h = 4 m.", "A = 8 × 4 = 32", intermediateResult = "32", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Area", "A", 32.0, "32 m²", unit = "m²")),
            finalAnswerSummary = "A = 32 m²",
            interpretation = "Multiplying the average base length by the height yields the exact area."
        ),
        FormulaWorkedExample(
            id = "ex_geo_rhombus_area",
            formulaId = "geo_rhombus_area",
            modeId = "default",
            title = "Area of a rhombus from its diagonals",
            problemStatement = "A diamond-shaped kite has diagonals measuring 8 m and 6 m. Find its area.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("diag_d1", "d₁", "First diagonal", "8", "m"),
                givenVar("diag_d2", "d₂", "Second diagonal", "6", "m")
            ),
            scalarInputs = mapOf("diag_d1" to "8", "diag_d2" to "6"),
            steps = listOf(
                step(1, "Apply A = ½ · d₁ · d₂", "Multiply the diagonals and halve.", "A = 0.5 × 8 × 6 = 24", intermediateResult = "24", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Area", "A", 24.0, "24 m²", unit = "m²")),
            finalAnswerSummary = "A = 24 m²",
            interpretation = "The rhombus fills half of the bounding d₁ × d₂ rectangle."
        ),
        FormulaWorkedExample(
            id = "ex_geo_circle_area",
            formulaId = "geo_circle_area",
            modeId = "default",
            title = "Area of a circle with radius 5 m",
            problemStatement = "Calculate the area of a circular patio with radius 5 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("radius_r", "r", "Radius", "5", "m")),
            scalarInputs = mapOf("radius_r" to "5"),
            steps = listOf(
                step(1, "Square the radius", "Compute r².", "5² = 25", intermediateResult = "25", unit = "m²"),
                step(2, "Multiply by π", "Use π ≈ 3.1415927.", "A = 25π ≈ 78.5398", intermediateResult = "78.5398", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Area", "A", 78.53981633974483, "≈ 78.54 m²", unit = "m²", absTol = 1e-4)),
            finalAnswerSummary = "A ≈ 78.54 m² (25π m²)",
            interpretation = "Doubling the radius quadruples the area because area grows as r²."
        ),
        FormulaWorkedExample(
            id = "ex_geo_circle_circ",
            formulaId = "geo_circle_circumference",
            modeId = "default",
            title = "Circumference of a circle with radius 5 m",
            problemStatement = "Find the distance around the edge of a circular patio with radius 5 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("radius_r", "r", "Radius", "5", "m")),
            scalarInputs = mapOf("radius_r" to "5"),
            steps = listOf(
                step(1, "Apply C = 2πr", "Double the radius and multiply by π.", "C = 2 × π × 5 = 10π ≈ 31.4159", intermediateResult = "31.4159", unit = "m")
            ),
            expectedOutputs = listOf(expectScalar("circ_c", "Circumference", "C", 31.41592653589793, "≈ 31.42 m", unit = "m", absTol = 1e-4)),
            finalAnswerSummary = "C ≈ 31.42 m (10π m)",
            interpretation = "Circumference grows linearly with radius (diameter × π)."
        ),
        FormulaWorkedExample(
            id = "ex_geo_sector_area_deg",
            formulaId = "geo_sector_area",
            modeId = "default",
            title = "60° pizza slice sector area (DEG)",
            problemStatement = "Find the area of a circular sector of radius 6 m spanning a 60° central angle.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Radius", "6", "m"),
                givenVar("angle_theta", "θ", "Central angle", "60", "°")
            ),
            scalarInputs = mapOf("radius_r" to "6", "angle_theta" to "60"),
            steps = listOf(
                step(1, "Convert angle to radians", "Multiply 60° by π / 180°.", "θ = 60 × π / 180 = π / 3 ≈ 1.0472", intermediateResult = "1.0472", unit = "rad"),
                step(2, "Apply A = ½r²θ", "Compute 0.5 × 36 × (π / 3).", "A = 6π ≈ 18.8496", intermediateResult = "18.8496", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Sector Area", "A", 18.84955592153876, "≈ 18.85 m²", unit = "m²", absTol = 1e-4)),
            finalAnswerSummary = "A ≈ 18.85 m² (6π m²)",
            interpretation = "60° is 1/6 of a full circle, so the sector is 1/6 of the full 36π area."
        ),
        FormulaWorkedExample(
            id = "ex_geo_sector_area_rad",
            formulaId = "geo_sector_area",
            modeId = "default",
            title = "Sector area in radians (RAD)",
            problemStatement = "Calculate the area of a sector with radius 4 m and central angle 1.5 radians.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.RAD,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Radius", "4", "m"),
                givenVar("angle_theta", "θ", "Central angle", "1.5", "rad")
            ),
            scalarInputs = mapOf("radius_r" to "4", "angle_theta" to "1.5"),
            steps = listOf(
                step(1, "Apply A = ½r²θ directly", "No conversion needed in RAD mode.", "A = 0.5 × 4² × 1.5 = 8 × 1.5 = 12", intermediateResult = "12", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Sector Area", "A", 12.0, "12 m²", unit = "m²")),
            finalAnswerSummary = "A = 12 m²",
            interpretation = "Working directly in radians keeps the sector area formula exact and clean."
        ),
        FormulaWorkedExample(
            id = "ex_geo_arc_length",
            formulaId = "geo_arc_length",
            modeId = "default",
            title = "Arc length for a 72° wedge",
            problemStatement = "A circle has radius 10 m. Find the length of an arc subtended by a 72° central angle.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Radius", "10", "m"),
                givenVar("angle_theta", "θ", "Central angle", "72", "°")
            ),
            scalarInputs = mapOf("radius_r" to "10", "angle_theta" to "72"),
            steps = listOf(
                step(1, "Convert 72° to radians", "72° is 1/5 of 360°.", "θ = 2π / 5 ≈ 1.2566", intermediateResult = "1.2566", unit = "rad"),
                step(2, "Multiply r · θ", "Evaluate 10 × (2π / 5).", "L = 4π ≈ 12.5664", intermediateResult = "12.5664", unit = "m")
            ),
            expectedOutputs = listOf(expectScalar("arc_l", "Arc Length", "L", 12.566370614359172, "≈ 12.57 m", unit = "m", absTol = 1e-4)),
            finalAnswerSummary = "L ≈ 12.57 m (4π m)",
            interpretation = "Matches 1/5 of the full circumference (20π / 5 = 4π)."
        ),
        FormulaWorkedExample(
            id = "ex_geo_polygon_angles",
            formulaId = "geo_polygon_angles",
            modeId = "default",
            title = "Interior angles of a hexagon",
            problemStatement = "Find the sum of interior angles and each angle of a regular hexagon (6 sides).",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("sides_n", "n", "Number of sides", "6")),
            scalarInputs = mapOf("sides_n" to "6"),
            assumptions = listOf("Polygon requires integer n ≥ 3."),
            steps = listOf(
                step(1, "Compute angle sum", "Use (n - 2) × 180°.", "S = (6 - 2) × 180° = 720°", intermediateResult = "720", unit = "°"),
                step(2, "Divide by n for regular polygon", "Split equally across 6 vertices.", "720° / 6 = 120°", intermediateResult = "120", unit = "°")
            ),
            expectedOutputs = listOf(
                expectScalar("sum_s", "Sum of Interior Angles", "S", 720.0, "720°", unit = "°"),
                expectScalar("regular_angle", "Each Regular Interior Angle", "S/n", 120.0, "120°", unit = "°")
            ),
            finalAnswerSummary = "Sum = 720°, Each regular angle = 120°",
            interpretation = "A hexagon decomposes into 4 triangles, each contributing 180°."
        ),

        // ==================== MENSURATION (11 executable) ====================
        FormulaWorkedExample(
            id = "ex_men_cube",
            formulaId = "men_cube_volume_sa",
            modeId = "default",
            title = "Volume and surface area of a 3 m cube",
            problemStatement = "A shipping cube has edge length 3 m. Find its volume and total surface area.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("edge_a", "a", "Edge length", "3", "m")),
            scalarInputs = mapOf("edge_a" to "3"),
            steps = listOf(
                step(1, "Volume = a³", "Cube the edge length.", "V = 3³ = 27", intermediateResult = "27", unit = "m³"),
                step(2, "Surface area = 6a²", "Six square faces of area 9 m² each.", "SA = 6 × 3² = 54", intermediateResult = "54", unit = "m²")
            ),
            expectedOutputs = listOf(
                expectScalar("volume_v", "Volume", "V", 27.0, "27 m³", unit = "m³"),
                expectScalar("surface_sa", "Surface Area", "SA", 54.0, "54 m²", unit = "m²")
            ),
            finalAnswerSummary = "V = 27 m³, SA = 54 m²",
            interpretation = "Volume grows with the cube of edge length while surface area grows with its square."
        ),
        FormulaWorkedExample(
            id = "ex_men_cuboid",
            formulaId = "men_cuboid_volume_sa",
            modeId = "default",
            title = "Volume and surface area of a box",
            problemStatement = "A rectangular box measures 4 m × 3 m × 2 m. Calculate its volume and total surface area.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("length_l", "l", "Length", "4", "m"),
                givenVar("width_w", "w", "Width", "3", "m"),
                givenVar("height_h", "h", "Height", "2", "m")
            ),
            scalarInputs = mapOf("length_l" to "4", "width_w" to "3", "height_h" to "2"),
            steps = listOf(
                step(1, "Compute volume", "Multiply all three dimensions.", "V = 4 × 3 × 2 = 24", intermediateResult = "24", unit = "m³"),
                step(2, "Sum distinct face areas", "Compute lw + wh + hl.", "12 + 6 + 8 = 26", intermediateResult = "26", unit = "m²"),
                step(3, "Double for all 6 faces", "Multiply by 2.", "SA = 2 × 26 = 52", intermediateResult = "52", unit = "m²")
            ),
            expectedOutputs = listOf(
                expectScalar("volume_v", "Volume", "V", 24.0, "24 m³", unit = "m³"),
                expectScalar("surface_sa", "Surface Area", "SA", 52.0, "52 m²", unit = "m²")
            ),
            finalAnswerSummary = "V = 24 m³, SA = 52 m²",
            interpretation = "Opposite faces are congruent, so each pair contributes twice to total surface area."
        ),
        FormulaWorkedExample(
            id = "ex_geo_cylinder_vol",
            formulaId = "geo_cylinder_volume",
            modeId = "default",
            title = "Volume of a cylindrical tank",
            problemStatement = "A cylindrical water tank has radius 3 m and height 10 m. Find its volume.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Radius", "3", "m"),
                givenVar("height_h", "h", "Height", "10", "m")
            ),
            scalarInputs = mapOf("radius_r" to "3", "height_h" to "10"),
            steps = listOf(
                step(1, "Base circle area", "Compute πr².", "π × 3² = 9π", intermediateResult = "28.2743", unit = "m²"),
                step(2, "Multiply by height", "Extrude vertically by 10 m.", "V = 90π ≈ 282.7433", intermediateResult = "282.7433", unit = "m³")
            ),
            expectedOutputs = listOf(expectScalar("volume_v", "Volume", "V", 282.7433388230814, "≈ 282.74 m³", unit = "m³", absTol = 1e-3)),
            finalAnswerSummary = "V ≈ 282.74 m³ (90π m³)",
            interpretation = "Capacity is roughly 282,743 liters of water."
        ),
        FormulaWorkedExample(
            id = "ex_men_cylinder_sa",
            formulaId = "men_cylinder_sa",
            modeId = "default",
            title = "Total surface area of a closed cylinder",
            problemStatement = "Find the total surface area of a closed cylindrical drum with radius 3 m and height 10 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Radius", "3", "m"),
                givenVar("height_h", "h", "Height", "10", "m")
            ),
            scalarInputs = mapOf("radius_r" to "3", "height_h" to "10"),
            steps = listOf(
                step(1, "Sum radius and height", "Compute r + h.", "3 + 10 = 13", intermediateResult = "13", unit = "m"),
                step(2, "Apply 2πr(r + h)", "Combine top, bottom, and curved wall.", "SA = 2π(3)(13) = 78π ≈ 245.0442", intermediateResult = "245.0442", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("surface_sa", "Total Surface Area", "SA", 245.04422698000386, "≈ 245.04 m²", unit = "m²", absTol = 1e-3)),
            finalAnswerSummary = "SA ≈ 245.04 m² (78π m²)",
            interpretation = "Includes both circular end caps plus the wrapped rectangular side wall."
        ),
        FormulaWorkedExample(
            id = "ex_men_cone_vol",
            formulaId = "men_cone_volume",
            modeId = "default",
            title = "Volume of a right circular cone",
            problemStatement = "Find the volume of a cone with base radius 3 m and height 8 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Base radius", "3", "m"),
                givenVar("height_h", "h", "Height", "8", "m")
            ),
            scalarInputs = mapOf("radius_r" to "3", "height_h" to "8"),
            steps = listOf(
                step(1, "Compute r²·h", "Evaluate 3² × 8.", "9 × 8 = 72", intermediateResult = "72", unit = "m³"),
                step(2, "Multiply by π / 3", "A cone holds 1/3 the volume of the enclosing cylinder.", "V = 24π ≈ 75.3982", intermediateResult = "75.3982", unit = "m³")
            ),
            expectedOutputs = listOf(expectScalar("volume_v", "Volume", "V", 75.39822368615503, "≈ 75.40 m³", unit = "m³", absTol = 1e-3)),
            finalAnswerSummary = "V ≈ 75.40 m³ (24π m³)",
            interpretation = "Three identical cones exactly fill a cylinder of the same base and height."
        ),
        FormulaWorkedExample(
            id = "ex_men_cone_sa_height",
            formulaId = "men_cone_sa",
            modeId = "from_height",
            title = "Cone surface area from radius & height",
            problemStatement = "A solid cone has base radius 3 m and perpendicular height 4 m. Find its slant height and total surface area.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Base radius", "3", "m"),
                givenVar("height_h", "h", "Height", "4", "m")
            ),
            scalarInputs = mapOf("radius_r" to "3", "height_h" to "4"),
            steps = listOf(
                step(1, "Find slant height l", "Use Pythagoras on r and h.", "l = √(3² + 4²) = 5", intermediateResult = "5", unit = "m"),
                step(2, "Apply SA = πr(r + l)", "Add base area πr² and lateral area πrl.", "SA = π(3)(3 + 5) = 24π ≈ 75.3982", intermediateResult = "75.3982", unit = "m²")
            ),
            expectedOutputs = listOf(
                expectScalar("surface_sa", "Total Surface Area", "SA", 75.39822368615503, "≈ 75.40 m²", unit = "m²", absTol = 1e-3),
                expectScalar("slant_l", "Derived Slant Height", "l", 5.0, "5 m", unit = "m")
            ),
            finalAnswerSummary = "SA ≈ 75.40 m² (l = 5 m)",
            interpretation = "First computing slant height l = 5 m allows direct substitution into πr(r + l)."
        ),
        FormulaWorkedExample(
            id = "ex_men_cone_sa_slant",
            formulaId = "men_cone_sa",
            modeId = "from_slant",
            title = "Cone surface area from slant height",
            problemStatement = "A cone has base radius 3 m and known slant height 5 m. Calculate its total surface area.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("radius_r", "r", "Base radius", "3", "m"),
                givenVar("slant_l", "l", "Slant height", "5", "m")
            ),
            scalarInputs = mapOf("radius_r" to "3", "slant_l" to "5"),
            assumptions = listOf("Slant height l must satisfy l ≥ r."),
            steps = listOf(
                step(1, "Apply SA = πr(r + l)", "Compute π × 3 × (3 + 5).", "SA = 24π ≈ 75.3982", intermediateResult = "75.3982", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("surface_sa", "Total Surface Area", "SA", 75.39822368615503, "≈ 75.40 m²", unit = "m²", absTol = 1e-3)),
            finalAnswerSummary = "SA ≈ 75.40 m² (24π m²)",
            interpretation = "Matches the radius-and-height mode result identically."
        ),
        FormulaWorkedExample(
            id = "ex_geo_sphere_vol",
            formulaId = "geo_sphere_volume",
            modeId = "default",
            title = "Volume of a sphere with radius 3 m",
            problemStatement = "Find the volume of a spherical balloon of radius 3 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("radius_r", "r", "Radius", "3", "m")),
            scalarInputs = mapOf("radius_r" to "3"),
            steps = listOf(
                step(1, "Cube the radius", "Compute r³.", "3³ = 27", intermediateResult = "27", unit = "m³"),
                step(2, "Multiply by 4π / 3", "Cancel 27 / 3 = 9.", "V = 36π ≈ 113.0973", intermediateResult = "113.0973", unit = "m³")
            ),
            expectedOutputs = listOf(expectScalar("volume_v", "Volume", "V", 113.09733552923254, "≈ 113.10 m³", unit = "m³", absTol = 1e-3)),
            finalAnswerSummary = "V ≈ 113.10 m³ (36π m³)",
            interpretation = "At r = 3, the numeric values of volume and surface area happen to match (different units!)."
        ),
        FormulaWorkedExample(
            id = "ex_men_sphere_sa",
            formulaId = "men_sphere_sa",
            modeId = "default",
            title = "Surface area of a sphere with radius 3 m",
            problemStatement = "Compute the surface area of a sphere of radius 3 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("radius_r", "r", "Radius", "3", "m")),
            scalarInputs = mapOf("radius_r" to "3"),
            steps = listOf(
                step(1, "Apply SA = 4πr²", "Compute 4 × π × 3².", "SA = 36π ≈ 113.0973", intermediateResult = "113.0973", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("surface_sa", "Surface Area", "SA", 113.09733552923255, "≈ 113.10 m²", unit = "m²", absTol = 1e-3)),
            finalAnswerSummary = "SA ≈ 113.10 m² (36π m²)",
            interpretation = "A sphere's surface area equals four times the area of its great circle."
        ),
        FormulaWorkedExample(
            id = "ex_men_hemisphere",
            formulaId = "men_hemisphere_volume_sa",
            modeId = "default",
            title = "Solid hemisphere of radius 3 m",
            problemStatement = "Find the volume and total surface area (including the flat circular base) of a solid hemisphere with radius 3 m.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("radius_r", "r", "Radius", "3", "m")),
            scalarInputs = mapOf("radius_r" to "3"),
            steps = listOf(
                step(1, "Volume = (2/3)πr³", "Half of the full sphere volume.", "V = (2/3)π(27) = 18π ≈ 56.5487", intermediateResult = "56.5487", unit = "m³"),
                step(2, "Total Surface Area = 3πr²", "Curved half (2πr²) plus flat circular base (πr²).", "TSA = 3π(9) = 27π ≈ 84.8230", intermediateResult = "84.8230", unit = "m²")
            ),
            expectedOutputs = listOf(
                expectScalar("volume_v", "Volume", "V", 56.54866776461627, "≈ 56.55 m³", unit = "m³", absTol = 1e-3),
                expectScalar("surface_tsa", "Total Surface Area", "TSA", 84.82300164692441, "≈ 84.82 m²", unit = "m²", absTol = 1e-3)
            ),
            finalAnswerSummary = "V ≈ 56.55 m³, TSA ≈ 84.82 m²",
            interpretation = "The flat cut face adds an extra πr², so solid TSA is 3πr², not 2πr²."
        ),
        FormulaWorkedExample(
            id = "ex_men_pyramid_vol",
            formulaId = "men_pyramid_volume",
            modeId = "default",
            title = "Volume of a square-base pyramid",
            problemStatement = "A pyramid has a base area of 25 m² and a perpendicular height of 9 m. Find its volume.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("base_area_b", "B", "Base area", "25", "m²"),
                givenVar("height_h", "h", "Height", "9", "m")
            ),
            scalarInputs = mapOf("base_area_b" to "25", "height_h" to "9"),
            steps = listOf(
                step(1, "Apply V = (B · h) / 3", "Divide 25 × 9 by 3.", "V = (25 × 9) / 3 = 25 × 3 = 75", intermediateResult = "75", unit = "m³")
            ),
            expectedOutputs = listOf(expectScalar("volume_v", "Volume", "V", 75.0, "75 m³", unit = "m³")),
            finalAnswerSummary = "V = 75 m³",
            interpretation = "Works for any pyramid regardless of base polygon shape."
        ),
        FormulaWorkedExample(
            id = "ex_men_frustum_vol",
            formulaId = "men_frustum_volume",
            modeId = "default",
            title = "Volume of a conical bucket (frustum)",
            problemStatement = "A conical frustum has height 6 m, larger base radius 4 m, and smaller top radius 2 m. Compute its volume.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("height_h", "h", "Height", "6", "m"),
                givenVar("radius_R", "R", "Larger radius", "4", "m"),
                givenVar("radius_r", "r", "Smaller radius", "2", "m")
            ),
            scalarInputs = mapOf("height_h" to "6", "radius_R" to "4", "radius_r" to "2"),
            steps = listOf(
                step(1, "Evaluate R² + Rr + r²", "Substitute R = 4, r = 2.", "16 + 8 + 4 = 28", intermediateResult = "28", unit = "m²"),
                step(2, "Multiply by πh / 3", "Since h / 3 = 2, multiply 2π × 28.", "V = 56π ≈ 175.9292", intermediateResult = "175.9292", unit = "m³")
            ),
            expectedOutputs = listOf(expectScalar("volume_v", "Volume", "V", 175.92918860102841, "≈ 175.93 m³", unit = "m³", absTol = 1e-3)),
            finalAnswerSummary = "V ≈ 175.93 m³ (56π m³)",
            interpretation = "Setting r = 0 reduces the formula to a cone; setting r = R reduces it to a cylinder."
        ),

        // ==================== TRIGONOMETRY (6 executable) ====================
        FormulaWorkedExample(
            id = "ex_trig_law_sines_side",
            formulaId = "trig_law_sines",
            modeId = "find_side",
            title = "Solve AAS triangle using Law of Sines",
            problemStatement = "In a triangle, side a = 10, angle A = 30°, and angle B = 45°. Find side b, angle C, and side c.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("side_a", "a", "Side opposite A", "10"),
                givenVar("angle_A", "A", "Angle A", "30", "°"),
                givenVar("angle_B", "B", "Angle B", "45", "°")
            ),
            scalarInputs = mapOf("side_a" to "10", "angle_A" to "30", "angle_B" to "45"),
            assumptions = listOf("A > 0°, B > 0°, and A + B < 180°."),
            steps = listOf(
                step(1, "Find angle C", "Interior angles sum to 180°.", "C = 180° - 30° - 45° = 105°", intermediateResult = "105", unit = "°"),
                step(2, "Solve for side b", "Use b = a · sin(B) / sin(A).", "b = 10 × 0.707107 / 0.5 ≈ 14.1421", intermediateResult = "14.1421"),
                step(3, "Solve for side c", "Use c = a · sin(C) / sin(A).", "c = 10 × 0.965926 / 0.5 ≈ 19.3185", intermediateResult = "19.3185")
            ),
            expectedOutputs = listOf(
                expectScalar("side_b", "Side b", "b", 14.142135623730951, "≈ 14.14", absTol = 1e-4),
                expectScalar("angle_C", "Angle C", "C", 105.0, "105°", unit = "°"),
                expectScalar("side_c", "Side c", "c", 19.31851652578137, "≈ 19.32", absTol = 1e-4)
            ),
            finalAnswerSummary = "b ≈ 14.14, C = 105°, c ≈ 19.32",
            interpretation = "The longest side (c) lies opposite the largest angle (105°)."
        ),
        FormulaWorkedExample(
            id = "ex_trig_law_sines_ssa",
            formulaId = "trig_law_sines",
            modeId = "ssa_ambiguous",
            title = "Ambiguous SSA case (two triangles)",
            problemStatement = "Given a = 10, b = 14, and angle A = 30°, find both valid solutions for angles B and C.",
            difficulty = ExampleDifficulty.ADVANCED,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("side_a", "a", "Side opposite A", "10"),
                givenVar("side_b", "b", "Side opposite B", "14"),
                givenVar("angle_A", "A", "Angle A", "30", "°")
            ),
            scalarInputs = mapOf("side_a" to "10", "side_b" to "14", "angle_A" to "30"),
            assumptions = listOf("When a < b and sin(B) < 1, both acute B₁ and obtuse B₂ = 180° - B₁ may be valid."),
            steps = listOf(
                step(1, "Compute sin(B)", "Apply sin(B) = b · sin(A) / a.", "sin(B) = 14 × 0.5 / 10 = 0.7", intermediateResult = "0.7"),
                step(2, "Acute solution B₁, C₁", "Take arcsin(0.7).", "B₁ ≈ 44.43°,  C₁ = 150° - 44.43° ≈ 105.57°"),
                step(3, "Obtuse solution B₂, C₂", "Supplement 180° - B₁ also keeps A + B₂ < 180°.", "B₂ ≈ 135.57°,  C₂ = 150° - 135.57° ≈ 14.43°")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput(
                    variableId = "angle_B",
                    label = "Angle B (Ambiguous SSA)",
                    symbol = "B",
                    displayValue = "44.43° or 135.57°",
                    expectedValue = SolverValue.RootSet("2 valid triangles", listOf(SolverValue.Scalar(44.4270040008057), SolverValue.Scalar(135.5729959991943))),
                    unit = "°",
                    absTolerance = 1e-3
                ),
                ExpectedExampleOutput(
                    variableId = "angle_C",
                    label = "Corresponding Angle C",
                    symbol = "C",
                    displayValue = "105.57° or 14.43°",
                    expectedValue = SolverValue.RootSet("2 valid values", listOf(SolverValue.Scalar(105.57299599919429), SolverValue.Scalar(14.42700400080571))),
                    unit = "°",
                    absTolerance = 1e-3
                )
            ),
            finalAnswerSummary = "B ≈ 44.43° (C ≈ 105.57°) or B ≈ 135.57° (C ≈ 14.43°)",
            interpretation = "Two distinct triangles share the same SSA measurements because sin(B) = sin(180° - B)."
        ),
        FormulaWorkedExample(
            id = "ex_trig_law_cosines_sas",
            formulaId = "trig_law_cosines",
            modeId = "sas_find_side",
            title = "SAS: find third side c",
            problemStatement = "Two sides of a triangle measure 5 and 7 with an included angle of 60°. Find the third side c.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("side_a", "a", "Side a", "5"),
                givenVar("side_b", "b", "Side b", "7"),
                givenVar("angle_C", "C", "Included angle", "60", "°")
            ),
            scalarInputs = mapOf("side_a" to "5", "side_b" to "7", "angle_C" to "60"),
            steps = listOf(
                step(1, "Apply c² = a² + b² - 2ab cos(C)", "Note cos(60°) = 0.5.", "c² = 25 + 49 - 2(5)(7)(0.5) = 74 - 35 = 39", intermediateResult = "39"),
                step(2, "Take square root", "Evaluate √39.", "c ≈ 6.2450", intermediateResult = "6.2450")
            ),
            expectedOutputs = listOf(expectScalar("side_c", "Side c", "c", 6.244997998398398, "≈ 6.245", absTol = 1e-4)),
            finalAnswerSummary = "c ≈ 6.245 (√39)",
            interpretation = "Extends Pythagoras to any triangle by adding the -2ab cos(C) correction term."
        ),
        FormulaWorkedExample(
            id = "ex_trig_law_cosines_sss",
            formulaId = "trig_law_cosines",
            modeId = "sss_find_angle",
            title = "SSS: find angle opposite side 7",
            problemStatement = "A triangle has sides a = 5, b = 6, and c = 7. Find the angle C opposite side c.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("side_a", "a", "Side a", "5"),
                givenVar("side_b", "b", "Side b", "6"),
                givenVar("side_c", "c", "Side opposite C", "7")
            ),
            scalarInputs = mapOf("side_a" to "5", "side_b" to "6", "side_c" to "7"),
            steps = listOf(
                step(1, "Solve for cos(C)", "Use (a² + b² - c²) / (2ab).", "cos(C) = (25 + 36 - 49) / 60 = 12 / 60 = 0.2", intermediateResult = "0.2"),
                step(2, "Take inverse cosine", "Evaluate arccos(0.2) in degrees.", "C ≈ 78.4630°", intermediateResult = "78.4630", unit = "°")
            ),
            expectedOutputs = listOf(expectScalar("angle_C", "Angle C", "C", 78.46304096718453, "≈ 78.46°", unit = "°", absTol = 1e-3)),
            finalAnswerSummary = "C ≈ 78.46°",
            interpretation = "Since cos(C) > 0, the largest angle is acute — making this an acute triangle."
        ),
        FormulaWorkedExample(
            id = "ex_trig_sas_area",
            formulaId = "trig_triangle_sas_area",
            modeId = "default",
            title = "SAS triangle area (30° included)",
            problemStatement = "Find the area of a triangle with sides 8 m and 10 m enclosing a 30° angle.",
            difficulty = ExampleDifficulty.BASIC,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("side_a", "a", "Side a", "8", "m"),
                givenVar("side_b", "b", "Side b", "10", "m"),
                givenVar("angle_C", "C", "Included angle", "30", "°")
            ),
            scalarInputs = mapOf("side_a" to "8", "side_b" to "10", "angle_C" to "30"),
            steps = listOf(
                step(1, "Evaluate sin(30°)", "sin(30°) = 0.5.", "sin(30°) = 0.5", intermediateResult = "0.5"),
                step(2, "Apply A = ½ab sin(C)", "Compute 0.5 × 8 × 10 × 0.5.", "A = 20", intermediateResult = "20", unit = "m²")
            ),
            expectedOutputs = listOf(expectScalar("area_a", "Triangle Area", "A", 20.0, "20 m²", unit = "m²")),
            finalAnswerSummary = "A = 20 m²",
            interpretation = "Notice b·sin(C) = 5 m is simply the effective perpendicular height."
        ),
        FormulaWorkedExample(
            id = "ex_trig_tan_sum",
            formulaId = "trig_tan_sum",
            modeId = "default",
            title = "Verify tan(30° + 15°) = tan(45°)",
            problemStatement = "Compute tan(30° + 15°) using the tangent angle-addition formula.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(
                givenVar("angle_alpha", "α", "Angle α", "30", "°"),
                givenVar("angle_beta", "β", "Angle β", "15", "°")
            ),
            scalarInputs = mapOf("angle_alpha" to "30", "angle_beta" to "15"),
            assumptions = listOf("Undefined where 1 - tan(α)·tan(β) = 0 (odd multiples of 90°)."),
            steps = listOf(
                step(1, "Apply tangent sum identity", "Use (tan α + tan β) / (1 - tan α · tan β).", "tan(30° + 15°) = tan(45°) = 1", intermediateResult = "1")
            ),
            expectedOutputs = listOf(expectScalar("tan_sum_out", "tan(α + β)", "tan(α+β)", 1.0, "1", absTol = 1e-5)),
            finalAnswerSummary = "tan(45°) = 1",
            interpretation = "Confirms that the sum formula matches the exact value tan(45°) = 1."
        ),
        FormulaWorkedExample(
            id = "ex_trig_double_sin",
            formulaId = "trig_double_sin",
            modeId = "default",
            title = "Evaluate sin(2 × 15°)",
            problemStatement = "Use the double-angle sine identity to evaluate sin(2θ) when θ = 15°.",
            difficulty = ExampleDifficulty.BASIC,
            angleUnit = AngleUnit.DEG,
            givenVariables = listOf(givenVar("angle_theta", "θ", "Angle θ", "15", "°")),
            scalarInputs = mapOf("angle_theta" to "15"),
            steps = listOf(
                step(1, "Apply sin(2θ) = 2 sin(θ) cos(θ)", "Rewrite using 2θ = 30°.", "sin(2 × 15°) = sin(30°) = 0.5", intermediateResult = "0.5")
            ),
            expectedOutputs = listOf(expectScalar("sin_2theta_out", "sin(2θ)", "sin(2θ)", 0.5, "0.5", absTol = 1e-5)),
            finalAnswerSummary = "sin(30°) = 0.5",
            interpretation = "Double-angle identities turn products of sin and cos at θ into a single trig term at 2θ."
        ),
        FormulaWorkedExample(
            id = "ex_trig_deg_to_rad",
            formulaId = "trig_deg_rad",
            modeId = "deg_to_rad",
            title = "Convert 90° to radians",
            problemStatement = "Convert a right angle (90°) into radians.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("theta_deg", "θ_deg", "Degrees", "90", "°")),
            scalarInputs = mapOf("theta_deg" to "90"),
            steps = listOf(
                step(1, "Multiply by π / 180", "Simplify 90 / 180 = 1/2.", "90 × (π / 180) = π / 2 ≈ 1.5708", intermediateResult = "1.5708", unit = "rad")
            ),
            expectedOutputs = listOf(expectScalar("theta_rad", "Radians", "θ_rad", 1.5707963267948966, "≈ 1.5708 rad (π/2)", unit = "rad", absTol = 1e-4)),
            finalAnswerSummary = "π / 2 rad ≈ 1.5708 rad",
            interpretation = "A full circle is 360° = 2π rad, so a quarter-turn is π / 2 rad."
        ),
        FormulaWorkedExample(
            id = "ex_trig_rad_to_deg",
            formulaId = "trig_deg_rad",
            modeId = "rad_to_deg",
            title = "Convert π/3 rad to degrees",
            problemStatement = "Convert 1.0471975512 radians (π/3) into degrees.",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(givenVar("theta_rad", "θ_rad", "Radians", "1.0471975512", "rad")),
            scalarInputs = mapOf("theta_rad" to "1.0471975512"),
            steps = listOf(
                step(1, "Multiply by 180 / π", "Cancel π.", "(π / 3) × (180 / π) = 60°", intermediateResult = "60", unit = "°")
            ),
            expectedOutputs = listOf(expectScalar("theta_deg", "Degrees", "θ_deg", 60.0, "60°", unit = "°", absTol = 1e-3)),
            finalAnswerSummary = "60°",
            interpretation = "One radian equals approximately 57.2958°."
        ),

        // ==================== COORDINATE GEOMETRY (6 executable) ====================
        FormulaWorkedExample(
            id = "ex_coord_distance",
            formulaId = "coord_distance",
            modeId = "default",
            title = "2D distance between (1, 2) and (4, 6)",
            problemStatement = "Find the Euclidean distance between points P₁(1, 2) and P₂(4, 6).",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("x1", "x₁", "P₁ x", "1"), givenVar("y1", "y₁", "P₁ y", "2"),
                givenVar("x2", "x₂", "P₂ x", "4"), givenVar("y2", "y₂", "P₂ y", "6")
            ),
            scalarInputs = mapOf("x1" to "1", "y1" to "2", "x2" to "4", "y2" to "6"),
            steps = listOf(
                step(1, "Compute differences", "Subtract coordinates.", "Δx = 4 - 1 = 3,  Δy = 6 - 2 = 4"),
                step(2, "Apply distance formula", "Evaluate √(3² + 4²).", "d = √(9 + 16) = √25 = 5", intermediateResult = "5")
            ),
            expectedOutputs = listOf(expectScalar("dist_d", "Distance", "d", 5.0, "5")),
            finalAnswerSummary = "d = 5",
            interpretation = "The segment forms the hypotenuse of a 3-4-5 right triangle."
        ),
        FormulaWorkedExample(
            id = "ex_coord_distance_3d",
            formulaId = "coord_distance_3d",
            modeId = "default",
            title = "3D distance between two points",
            problemStatement = "Find the distance between P₁(1, 2, 3) and P₂(4, 6, 3) in 3D space.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("x1", "x₁", "P₁ x", "1"), givenVar("y1", "y₁", "P₁ y", "2"), givenVar("z1", "z₁", "P₁ z", "3"),
                givenVar("x2", "x₂", "P₂ x", "4"), givenVar("y2", "y₂", "P₂ y", "6"), givenVar("z2", "z₂", "P₂ z", "3")
            ),
            scalarInputs = mapOf("x1" to "1", "y1" to "2", "z1" to "3", "x2" to "4", "y2" to "6", "z2" to "3"),
            steps = listOf(
                step(1, "Find Δx, Δy, Δz", "Subtract matching coordinates.", "Δx = 3,  Δy = 4,  Δz = 0"),
                step(2, "Evaluate √(Δx² + Δy² + Δz²)", "Compute √(9 + 16 + 0).", "d = √25 = 5", intermediateResult = "5")
            ),
            expectedOutputs = listOf(expectScalar("dist_d", "3D Distance", "d", 5.0, "5")),
            finalAnswerSummary = "d = 5",
            interpretation = "Both points lie in the horizontal plane z = 3."
        ),
        FormulaWorkedExample(
            id = "ex_coord_midpoint",
            formulaId = "coord_midpoint",
            modeId = "default",
            title = "Midpoint of (2, 4) and (6, 10)",
            problemStatement = "Find the midpoint M of the segment connecting (2, 4) and (6, 10).",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("x1", "x₁", "P₁ x", "2"), givenVar("y1", "y₁", "P₁ y", "4"),
                givenVar("x2", "x₂", "P₂ x", "6"), givenVar("y2", "y₂", "P₂ y", "10")
            ),
            scalarInputs = mapOf("x1" to "2", "y1" to "4", "x2" to "6", "y2" to "10"),
            steps = listOf(
                step(1, "Average x and y separately", "Compute ((2+6)/2, (4+10)/2).", "M = (4, 7)", intermediateResult = "(4, 7)")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput("midpoint_m", "Midpoint", "M", "(4, 7)", SolverValue.Point2D(4.0, 7.0))
            ),
            finalAnswerSummary = "M = (4, 7)",
            interpretation = "M sits at equal distance from both endpoints."
        ),
        FormulaWorkedExample(
            id = "ex_coord_section",
            formulaId = "coord_section",
            modeId = "default",
            title = "Divide segment in ratio 2:3",
            problemStatement = "Find the point P that internally divides the segment from (0, 0) to (10, 5) in the ratio 2:3.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("x1", "x₁", "P₁ x", "0"), givenVar("y1", "y₁", "P₁ y", "0"),
                givenVar("x2", "x₂", "P₂ x", "10"), givenVar("y2", "y₂", "P₂ y", "5"),
                givenVar("ratio_m", "m", "Ratio m", "2"), givenVar("ratio_n", "n", "Ratio n", "3")
            ),
            scalarInputs = mapOf("x1" to "0", "y1" to "0", "x2" to "10", "y2" to "5", "ratio_m" to "2", "ratio_n" to "3"),
            steps = listOf(
                step(1, "Compute total ratio parts", "Add m + n.", "m + n = 2 + 3 = 5", intermediateResult = "5"),
                step(2, "Compute weighted coordinates", "Weight P₂ by m/(m+n) and P₁ by n/(m+n).", "x = (2·10 + 3·0)/5 = 4,  y = (2·5 + 3·0)/5 = 2")
            ),
            expectedOutputs = listOf(
                ExpectedExampleOutput("point_p", "Dividing Point", "P", "(4, 2)", SolverValue.Point2D(4.0, 2.0))
            ),
            finalAnswerSummary = "P = (4, 2)",
            interpretation = "P lies 2/5 of the way from P₁ to P₂."
        ),
        FormulaWorkedExample(
            id = "ex_coord_slope",
            formulaId = "coord_slope",
            modeId = "default",
            title = "Slope between (1, 2) and (5, 10)",
            problemStatement = "Calculate the slope of the straight line passing through (1, 2) and (5, 10).",
            difficulty = ExampleDifficulty.BASIC,
            givenVariables = listOf(
                givenVar("x1", "x₁", "P₁ x", "1"), givenVar("y1", "y₁", "P₁ y", "2"),
                givenVar("x2", "x₂", "P₂ x", "5"), givenVar("y2", "y₂", "P₂ y", "10")
            ),
            scalarInputs = mapOf("x1" to "1", "y1" to "2", "x2" to "5", "y2" to "10"),
            assumptions = listOf("Non-vertical line (x₂ ≠ x₁)."),
            steps = listOf(
                step(1, "Compute rise over run", "Divide y₂ - y₁ by x₂ - x₁.", "m = (10 - 2) / (5 - 1) = 8 / 4 = 2", intermediateResult = "2")
            ),
            expectedOutputs = listOf(expectScalar("slope_m", "Slope", "m", 2.0, "2")),
            finalAnswerSummary = "m = 2",
            interpretation = "For every 1 unit moved right, the line rises by 2 units."
        ),
        FormulaWorkedExample(
            id = "ex_coord_pt_line",
            formulaId = "coord_point_line_dist",
            modeId = "default",
            title = "Distance from point (2, 3) to line",
            problemStatement = "Find the shortest perpendicular distance from (2, 3) to the line 3x + 4y - 3 = 0.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            givenVariables = listOf(
                givenVar("x0", "x₀", "Point x", "2"), givenVar("y0", "y₀", "Point y", "3"),
                givenVar("line_a", "A", "Coeff A", "3"), givenVar("line_b", "B", "Coeff B", "4"), givenVar("line_c", "C", "Const C", "-3")
            ),
            scalarInputs = mapOf("x0" to "2", "y0" to "3", "line_a" to "3", "line_b" to "4", "line_c" to "-3"),
            assumptions = listOf("A and B cannot both be 0."),
            steps = listOf(
                step(1, "Evaluate numerator |Ax₀ + By₀ + C|", "Substitute (2, 3).", "|3(2) + 4(3) - 3| = |6 + 12 - 3| = 15", intermediateResult = "15"),
                step(2, "Compute norm √(A² + B²)", "Evaluate √(3² + 4²).", "√(9 + 16) = 5", intermediateResult = "5"),
                step(3, "Divide", "Compute 15 / 5.", "d = 15 / 5 = 3", intermediateResult = "3")
            ),
            expectedOutputs = listOf(expectScalar("dist_d", "Perpendicular Distance", "d", 3.0, "3")),
            finalAnswerSummary = "d = 3",
            interpretation = "The closest point on the line sits exactly 3 units away from (2, 3)."
        ),

        // ==================== CONCEPTUAL T4 EXAMPLES (Trig & Coordinate) ====================
        FormulaWorkedExample(
            id = "ex_concept_trig_pyth",
            formulaId = "trig_pythagorean_id",
            modeId = null,
            title = "Verify identity at θ = 30°",
            problemStatement = "Check sin²(30°) + cos²(30°) = 1 using exact special-angle values.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(givenVar("theta", "θ", "Angle", "30", "°")),
            steps = listOf(
                step(1, "Substitute exact values", "sin(30°) = 1/2, cos(30°) = √3/2.", "(1/2)² + (√3/2)² = 1/4 + 3/4"),
                step(2, "Add fractions", "Simplify 4 / 4.", "4/4 = 1")
            ),
            expectedOutputs = listOf(expectConcept("result", "Sum", "sin²+cos²", "1")),
            finalAnswerSummary = "1 (holds for all real θ)",
            interpretation = "Follows directly from the unit circle equation x² + y² = 1."
        ),
        FormulaWorkedExample(
            id = "ex_concept_trig_sin_sum",
            formulaId = "trig_sine_sum",
            modeId = null,
            title = "Exact value of sin(75°)",
            problemStatement = "Find sin(75°) by splitting 75° = 45° + 30°.",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("alpha", "α", "Angle α", "45", "°"),
                givenVar("beta", "β", "Angle β", "30", "°")
            ),
            steps = listOf(
                step(1, "Expand sin(45° + 30°)", "Apply sin α cos β + cos α sin β.", "(√2/2)(√3/2) + (√2/2)(1/2)"),
                step(2, "Combine numerator", "Simplify over common denominator 4.", "(√6 + √2) / 4 ≈ 0.9659")
            ),
            expectedOutputs = listOf(expectConcept("result", "Exact value", "sin(75°)", "(√6 + √2) / 4 ≈ 0.9659")),
            finalAnswerSummary = "(√6 + √2) / 4 ≈ 0.9659",
            interpretation = "Turns unfamiliar angles into combinations of exact special angles."
        ),
        FormulaWorkedExample(
            id = "ex_concept_coord_si",
            formulaId = "coord_slope_intercept",
            modeId = null,
            title = "Evaluate y = 2x - 3 at x = 4",
            problemStatement = "Given a line with slope m = 2 and y-intercept b = -3, find y when x = 4.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("m", "m", "Slope", "2"),
                givenVar("b", "b", "y-intercept", "-3"),
                givenVar("x", "x", "x-value", "4")
            ),
            steps = listOf(
                step(1, "Substitute into y = mx + b", "Evaluate 2(4) - 3.", "y = 8 - 3 = 5")
            ),
            expectedOutputs = listOf(expectConcept("y", "Line value", "y", "5 (point (4, 5))")),
            finalAnswerSummary = "y = 5",
            interpretation = "The line crosses the y-axis at (0, -3) and passes through (4, 5)."
        ),
        FormulaWorkedExample(
            id = "ex_concept_coord_ps",
            formulaId = "coord_point_slope",
            modeId = null,
            title = "Line through (2, 5) with slope 3",
            problemStatement = "Write the equation of a line passing through (2, 5) with slope 3.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("pt", "(x₁,y₁)", "Point", "(2, 5)"),
                givenVar("m", "m", "Slope", "3")
            ),
            steps = listOf(
                step(1, "Substitute into y - y₁ = m(x - x₁)", "Plug in x₁ = 2, y₁ = 5, m = 3.", "y - 5 = 3(x - 2)"),
                step(2, "Optional slope-intercept form", "Distribute and add 5.", "y = 3x - 1")
            ),
            expectedOutputs = listOf(expectConcept("eq", "Equation", "y", "y = 3x - 1")),
            finalAnswerSummary = "y - 5 = 3(x - 2)  ⇔  y = 3x - 1",
            interpretation = "Point-slope form is ideal whenever one point and slope are known."
        ),
        FormulaWorkedExample(
            id = "ex_concept_coord_circle",
            formulaId = "coord_circle_eq",
            modeId = null,
            title = "Circle centered at (2, -1) with r = 5",
            problemStatement = "Write the standard equation of a circle centered at (2, -1) with radius 5.",
            difficulty = ExampleDifficulty.BASIC,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("center", "(h, k)", "Center", "(2, -1)"),
                givenVar("r", "r", "Radius", "5")
            ),
            steps = listOf(
                step(1, "Substitute h, k, r", "Watch the sign of k = -1: y - (-1) = y + 1.", "(x - 2)² + (y + 1)² = 5²"),
                step(2, "Square the radius", "Compute 5² = 25.", "(x - 2)² + (y + 1)² = 25")
            ),
            expectedOutputs = listOf(expectConcept("eq", "Circle equation", "Equation", "(x - 2)² + (y + 1)² = 25")),
            finalAnswerSummary = "(x - 2)² + (y + 1)² = 25",
            interpretation = "Every point (x, y) satisfying this equation sits at distance 5 from (2, -1)."
        ),
        FormulaWorkedExample(
            id = "ex_concept_coord_parabola",
            formulaId = "coord_parabola_vertex",
            modeId = null,
            title = "Parabola with vertex (1, -4) and a = 2",
            problemStatement = "Write the vertex-form parabola opening upward with stretch factor a = 2 and vertex (1, -4).",
            difficulty = ExampleDifficulty.INTERMEDIATE,
            isConceptualOnly = true,
            givenVariables = listOf(
                givenVar("a", "a", "Scale factor", "2"),
                givenVar("vertex", "(h, k)", "Vertex", "(1, -4)")
            ),
            steps = listOf(
                step(1, "Substitute into y = a(x - h)² + k", "Insert a = 2, h = 1, k = -4.", "y = 2(x - 1)² - 4"),
                step(2, "Read off symmetry & minimum", "Since a > 0, the minimum value is k = -4 at x = 1.", "Vertex minimum: (1, -4)")
            ),
            expectedOutputs = listOf(expectConcept("eq", "Vertex form", "y", "y = 2(x - 1)² - 4")),
            finalAnswerSummary = "y = 2(x - 1)² - 4",
            interpretation = "Vertex form immediately exposes the parabola's turning point and axis of symmetry."
        )
    )
}
