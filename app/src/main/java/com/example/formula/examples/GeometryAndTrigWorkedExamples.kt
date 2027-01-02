package com.example.formula.examples

import com.example.formula.SolverValue

/**
 * Offline worked examples covering all 36 executable Geometry (13), Mensuration (11),
 * Trigonometry (6), and Coordinate Geometry (6) formulas, plus 6 conceptual T4 examples.
 */
internal object GeometryAndTrigWorkedExamples {

    val examples: List<FormulaWorkedExample> = workedExamples {
        example(
            id = "ex_geo_pythagorean_hyp",
            formulaId = "geo_pythagorean",
            modeId = "solve_hypotenuse",
            title = "Find hypotenuse of a 3-4-5 right triangle",
            problem = "A rectangular garden bed is 3 m wide and 4 m long. Find the length of its diagonal.",
            finalAnswer = "c = 5 m",
            interpretation = "The diagonal measures exactly 5 m — the classic 3-4-5 Pythagorean triple."
        ) {
            scalar("leg_a", "a", "Width", "3", unit = "m")
            scalar("leg_b", "b", "Length", "4", unit = "m")
            assume("Right angle (90°) between legs a and b.")
            s("Square both legs", "Compute a² and b².", "3² = 9,   4² = 16")
            s("Add the squares", "Evaluate a² + b².", "9 + 16 = 25", res = "25", unit = "m²")
            s("Take the square root", "Keep the positive geometric length.", "c = √25 = 5", res = "5", unit = "m")
            outScalar("hyp_c", "Hypotenuse", "c", 5.0, "5 m", unit = "m")
        }
        example(
            id = "ex_geo_pythagorean_leg_a",
            formulaId = "geo_pythagorean",
            modeId = "solve_leg_a",
            title = "Find missing leg a from c and b",
            problem = "A 13 m ladder leans against a vertical wall with its base 12 m from the wall. How high up the wall does it reach?",
            finalAnswer = "a = 5 m",
            interpretation = "The top of the ladder rests 5 m above the ground."
        ) {
            scalar("hyp_c", "c", "Ladder length", "13", unit = "m")
            scalar("leg_b", "b", "Base distance", "12", unit = "m")
            assume("Hypotenuse c > b.")
            s("Rearrange for leg a", "Subtract b² from c².", "a = √(c² - b²) = √((c - b)(c + b))")
            s("Factor difference of squares", "Compute (13 - 12)(13 + 12).", "1 × 25 = 25", res = "25", unit = "m²")
            s("Take square root", "Compute √25.", "a = 5", res = "5", unit = "m")
            outScalar("leg_a", "Leg a", "a", 5.0, "5 m", unit = "m")
        }
        example(
            id = "ex_geo_pythagorean_leg_b",
            formulaId = "geo_pythagorean",
            modeId = "solve_leg_b",
            title = "Find missing leg b from c and a",
            problem = "A right triangle has hypotenuse 10 cm and one leg measuring 6 cm. Find the other leg.",
            finalAnswer = "b = 8 cm",
            interpretation = "6-8-10 is simply twice the 3-4-5 right triangle."
        ) {
            scalar("hyp_c", "c", "Hypotenuse", "10", unit = "cm")
            scalar("leg_a", "a", "Known leg", "6", unit = "cm")
            inUnits("hyp_c" to "cm", "leg_a" to "cm")
            outUnits("leg_b" to "cm")
            s("Rearrange for b", "Use b = √(c² - a²).", "b = √(10² - 6²) = √(100 - 36)")
            s("Simplify", "Take the positive square root of 64.", "b = √64 = 8", res = "8", unit = "cm")
            outScalar("leg_b", "Leg b", "b", 8.0, "8 cm", unit = "cm")
        }
        example(
            id = "ex_geo_triangle_area",
            formulaId = "geo_triangle_area",
            title = "Area of a triangle with base and height",
            problem = "Calculate the area of a triangular banner with base 10 m and perpendicular height 6 m.",
            finalAnswer = "A = 30 m²",
            interpretation = "A triangle occupies half the area of a rectangle with the same base and height."
        ) {
            scalar("base_b", "b", "Base", "10", unit = "m")
            scalar("height_h", "h", "Height", "6", unit = "m")
            s("Apply A = ½ · b · h", "Multiply base by height and divide by 2.", "A = 0.5 × 10 × 6 = 30", res = "30", unit = "m²")
            outScalar("area_a", "Area", "A", 30.0, "30 m²", unit = "m²")
        }
        example(
            id = "ex_geo_heron",
            formulaId = "geo_heron",
            title = "Area of a 7-8-9 triangle (SSS)",
            problem = "Find the area of a triangle whose three sides measure 7 m, 8 m, and 9 m.",
            difficulty = INTERMEDIATE,
            finalAnswer = "A ≈ 26.83 m² (s = 12 m)",
            interpretation = "Heron's formula computes triangle area without needing the height or any angle."
        ) {
            scalar("side_a", "a", "Side a", "7", unit = "m")
            scalar("side_b", "b", "Side b", "8", unit = "m")
            scalar("side_c", "c", "Side c", "9", unit = "m")
            assume("Triangle inequality holds: 7 + 8 > 9.")
            s("Find semi-perimeter s", "Add all sides and halve.", "s = (7 + 8 + 9) / 2 = 12", res = "12", unit = "m")
            s("Compute product inside radical", "Multiply s(s-a)(s-b)(s-c).", "12 × 5 × 4 × 3 = 720", res = "720", unit = "m⁴")
            s("Take square root", "Evaluate √720 = 12√5.", "A ≈ 26.8328", res = "26.8328", unit = "m²")
            outScalar("area_a", "Triangle Area", "A", 26.832815729997478, "≈ 26.83 m²", unit = "m²", absTol = 1e-4)
            outScalar("semi_s", "Semi-perimeter", "s", 12.0, "12 m", unit = "m")
        }
        example(
            id = "ex_geo_equilateral_area",
            formulaId = "geo_equilateral_area",
            title = "Equilateral triangle of side 6 m",
            problem = "Find the area of an equilateral triangle whose sides are each 6 m long.",
            finalAnswer = "A ≈ 15.59 m² (9√3 m²)",
            interpretation = "All three angles are 60° and all three sides are equal."
        ) {
            scalar("side_a", "a", "Side length", "6", unit = "m")
            s("Square the side", "Compute a².", "6² = 36", res = "36", unit = "m²")
            s("Multiply by √3 / 4", "Evaluate 9√3.", "(√3 / 4) × 36 = 9√3 ≈ 15.5885", res = "15.5885", unit = "m²")
            outScalar("area_A", "Area", "A", 15.588457268119894, "≈ 15.59 m²", unit = "m²", absTol = 1e-4)
        }
        example(
            id = "ex_geo_rectangle_area",
            formulaId = "geo_rectangle_area",
            title = "Area and perimeter of an 8 m × 5 m floor",
            problem = "A rectangular room is 8 m long and 5 m wide. Calculate its floor area and perimeter.",
            finalAnswer = "A = 40 m², P = 26 m",
            interpretation = "You need 40 m² of flooring and 26 m of baseboard trim."
        ) {
            scalar("length_l", "l", "Length", "8", unit = "m")
            scalar("width_w", "w", "Width", "5", unit = "m")
            s("Compute area", "Multiply length by width.", "A = 8 × 5 = 40", res = "40", unit = "m²")
            s("Compute perimeter", "Double the sum of length and width.", "P = 2(8 + 5) = 26", res = "26", unit = "m")
            outScalar("area_a", "Area", "A", 40.0, "40 m²", unit = "m²")
            outScalar("perim_p", "Perimeter", "P", 26.0, "26 m", unit = "m")
        }
        example(
            id = "ex_geo_parallelogram_area",
            formulaId = "geo_parallelogram_area",
            title = "Area of a parallelogram",
            problem = "Find the area of a parallelogram with base 12 m and perpendicular height 7 m.",
            finalAnswer = "A = 84 m²",
            interpretation = "Rearranging the slanted triangle transforms the parallelogram into a 12 × 7 rectangle."
        ) {
            scalar("base_b", "b", "Base", "12", unit = "m")
            scalar("height_h", "h", "Perpendicular height", "7", unit = "m")
            assume("Use perpendicular height h, not slant side length.")
            s("Apply A = b · h", "Multiply base and perpendicular height.", "A = 12 × 7 = 84", res = "84", unit = "m²")
            outScalar("area_a", "Area", "A", 84.0, "84 m²", unit = "m²")
        }
        example(
            id = "ex_geo_trapezoid_area",
            formulaId = "geo_trapezoid_area",
            title = "Area of a trapezoid",
            problem = "A trapezoidal garden has parallel bases of 6 m and 10 m, separated by a height of 4 m. Find its area.",
            finalAnswer = "A = 32 m²",
            interpretation = "Multiplying the average base length by the height yields the exact area."
        ) {
            scalar("base_a", "a", "Parallel base a", "6", unit = "m")
            scalar("base_b", "b", "Parallel base b", "10", unit = "m")
            scalar("height_h", "h", "Height", "4", unit = "m")
            s("Average the parallel bases", "Compute (a + b) / 2.", "(6 + 10) / 2 = 8", res = "8", unit = "m")
            s("Multiply by height", "Scale the average width by h = 4 m.", "A = 8 × 4 = 32", res = "32", unit = "m²")
            outScalar("area_a", "Area", "A", 32.0, "32 m²", unit = "m²")
        }
        example(
            id = "ex_geo_rhombus_area",
            formulaId = "geo_rhombus_area",
            title = "Area of a rhombus from its diagonals",
            problem = "A diamond-shaped kite has diagonals measuring 8 m and 6 m. Find its area.",
            finalAnswer = "A = 24 m²",
            interpretation = "The rhombus fills half of the bounding d₁ × d₂ rectangle."
        ) {
            scalar("diag_d1", "d₁", "First diagonal", "8", unit = "m")
            scalar("diag_d2", "d₂", "Second diagonal", "6", unit = "m")
            s("Apply A = ½ · d₁ · d₂", "Multiply the diagonals and halve.", "A = 0.5 × 8 × 6 = 24", res = "24", unit = "m²")
            outScalar("area_a", "Area", "A", 24.0, "24 m²", unit = "m²")
        }
        example(
            id = "ex_geo_circle_area",
            formulaId = "geo_circle_area",
            title = "Area of a circle with radius 5 m",
            problem = "Calculate the area of a circular patio with radius 5 m.",
            finalAnswer = "A ≈ 78.54 m² (25π m²)",
            interpretation = "Doubling the radius quadruples the area because area grows as r²."
        ) {
            scalar("radius_r", "r", "Radius", "5", unit = "m")
            s("Square the radius", "Compute r².", "5² = 25", res = "25", unit = "m²")
            s("Multiply by π", "Use π ≈ 3.1415927.", "A = 25π ≈ 78.5398", res = "78.5398", unit = "m²")
            outScalar("area_a", "Area", "A", 78.53981633974483, "≈ 78.54 m²", unit = "m²", absTol = 1e-4)
        }
        example(
            id = "ex_geo_circle_circ",
            formulaId = "geo_circle_circumference",
            title = "Circumference of a circle with radius 5 m",
            problem = "Find the distance around the edge of a circular patio with radius 5 m.",
            finalAnswer = "C ≈ 31.42 m (10π m)",
            interpretation = "Circumference grows linearly with radius (diameter × π)."
        ) {
            scalar("radius_r", "r", "Radius", "5", unit = "m")
            s("Apply C = 2πr", "Double the radius and multiply by π.", "C = 2 × π × 5 = 10π ≈ 31.4159", res = "31.4159", unit = "m")
            outScalar("circ_c", "Circumference", "C", 31.41592653589793, "≈ 31.42 m", unit = "m", absTol = 1e-4)
        }
        example(
            id = "ex_geo_sector_area_deg",
            formulaId = "geo_sector_area",
            title = "60° pizza slice sector area (DEG)",
            problem = "Find the area of a circular sector of radius 6 m spanning a 60° central angle.",
            difficulty = INTERMEDIATE,
            finalAnswer = "A ≈ 18.85 m² (6π m²)",
            interpretation = "60° is 1/6 of a full circle, so the sector is 1/6 of the full 36π area."
        ) {
            scalar("radius_r", "r", "Radius", "6", unit = "m")
            scalar("angle_theta", "θ", "Central angle", "60", unit = "°")
            s("Convert angle to radians", "Multiply 60° by π / 180°.", "θ = 60 × π / 180 = π / 3 ≈ 1.0472", res = "1.0472", unit = "rad")
            s("Apply A = ½r²θ", "Compute 0.5 × 36 × (π / 3).", "A = 6π ≈ 18.8496", res = "18.8496", unit = "m²")
            outScalar("area_a", "Sector Area", "A", 18.84955592153876, "≈ 18.85 m²", unit = "m²", absTol = 1e-4)
        }
        example(
            id = "ex_geo_sector_area_rad",
            formulaId = "geo_sector_area",
            title = "Sector area in radians (RAD)",
            problem = "Calculate the area of a sector with radius 4 m and central angle 1.5 radians.",
            difficulty = INTERMEDIATE,
            angleUnit = RAD,
            finalAnswer = "A = 12 m²",
            interpretation = "Working directly in radians keeps the sector area formula exact and clean."
        ) {
            scalar("radius_r", "r", "Radius", "4", unit = "m")
            scalar("angle_theta", "θ", "Central angle", "1.5", unit = "rad")
            s("Apply A = ½r²θ directly", "No conversion needed in RAD mode.", "A = 0.5 × 4² × 1.5 = 8 × 1.5 = 12", res = "12", unit = "m²")
            outScalar("area_a", "Sector Area", "A", 12.0, "12 m²", unit = "m²")
        }
        example(
            id = "ex_geo_arc_length",
            formulaId = "geo_arc_length",
            title = "Arc length for a 72° wedge",
            problem = "A circle has radius 10 m. Find the length of an arc subtended by a 72° central angle.",
            difficulty = INTERMEDIATE,
            finalAnswer = "L ≈ 12.57 m (4π m)",
            interpretation = "Matches 1/5 of the full circumference (20π / 5 = 4π)."
        ) {
            scalar("radius_r", "r", "Radius", "10", unit = "m")
            scalar("angle_theta", "θ", "Central angle", "72", unit = "°")
            s("Convert 72° to radians", "72° is 1/5 of 360°.", "θ = 2π / 5 ≈ 1.2566", res = "1.2566", unit = "rad")
            s("Multiply r · θ", "Evaluate 10 × (2π / 5).", "L = 4π ≈ 12.5664", res = "12.5664", unit = "m")
            outScalar("arc_l", "Arc Length", "L", 12.566370614359172, "≈ 12.57 m", unit = "m", absTol = 1e-4)
        }
        example(
            id = "ex_geo_polygon_angles",
            formulaId = "geo_polygon_angles",
            title = "Interior angles of a hexagon",
            problem = "Find the sum of interior angles and each angle of a regular hexagon (6 sides).",
            finalAnswer = "Sum = 720°, Each regular angle = 120°",
            interpretation = "A hexagon decomposes into 4 triangles, each contributing 180°."
        ) {
            scalar("sides_n", "n", "Number of sides", "6")
            assume("Polygon requires integer n ≥ 3.")
            s("Compute angle sum", "Use (n - 2) × 180°.", "S = (6 - 2) × 180° = 720°", res = "720", unit = "°")
            s("Divide by n for regular polygon", "Split equally across 6 vertices.", "720° / 6 = 120°", res = "120", unit = "°")
            outScalar("sum_s", "Sum of Interior Angles", "S", 720.0, "720°", unit = "°")
            outScalar("regular_angle", "Each Regular Interior Angle", "S/n", 120.0, "120°", unit = "°")
        }
        example(
            id = "ex_men_cube",
            formulaId = "men_cube_volume_sa",
            title = "Volume and surface area of a 3 m cube",
            problem = "A shipping cube has edge length 3 m. Find its volume and total surface area.",
            finalAnswer = "V = 27 m³, SA = 54 m²",
            interpretation = "Volume grows with the cube of edge length while surface area grows with its square."
        ) {
            scalar("edge_a", "a", "Edge length", "3", unit = "m")
            s("Volume = a³", "Cube the edge length.", "V = 3³ = 27", res = "27", unit = "m³")
            s("Surface area = 6a²", "Six square faces of area 9 m² each.", "SA = 6 × 3² = 54", res = "54", unit = "m²")
            outScalar("volume_v", "Volume", "V", 27.0, "27 m³", unit = "m³")
            outScalar("surface_sa", "Surface Area", "SA", 54.0, "54 m²", unit = "m²")
        }
        example(
            id = "ex_men_cuboid",
            formulaId = "men_cuboid_volume_sa",
            title = "Volume and surface area of a box",
            problem = "A rectangular box measures 4 m × 3 m × 2 m. Calculate its volume and total surface area.",
            finalAnswer = "V = 24 m³, SA = 52 m²",
            interpretation = "Opposite faces are congruent, so each pair contributes twice to total surface area."
        ) {
            scalar("length_l", "l", "Length", "4", unit = "m")
            scalar("width_w", "w", "Width", "3", unit = "m")
            scalar("height_h", "h", "Height", "2", unit = "m")
            s("Compute volume", "Multiply all three dimensions.", "V = 4 × 3 × 2 = 24", res = "24", unit = "m³")
            s("Sum distinct face areas", "Compute lw + wh + hl.", "12 + 6 + 8 = 26", res = "26", unit = "m²")
            s("Double for all 6 faces", "Multiply by 2.", "SA = 2 × 26 = 52", res = "52", unit = "m²")
            outScalar("volume_v", "Volume", "V", 24.0, "24 m³", unit = "m³")
            outScalar("surface_sa", "Surface Area", "SA", 52.0, "52 m²", unit = "m²")
        }
        example(
            id = "ex_geo_cylinder_vol",
            formulaId = "geo_cylinder_volume",
            title = "Volume of a cylindrical tank",
            problem = "A cylindrical water tank has radius 3 m and height 10 m. Find its volume.",
            finalAnswer = "V ≈ 282.74 m³ (90π m³)",
            interpretation = "Capacity is roughly 282,743 liters of water."
        ) {
            scalar("radius_r", "r", "Radius", "3", unit = "m")
            scalar("height_h", "h", "Height", "10", unit = "m")
            s("Base circle area", "Compute πr².", "π × 3² = 9π", res = "28.2743", unit = "m²")
            s("Multiply by height", "Extrude vertically by 10 m.", "V = 90π ≈ 282.7433", res = "282.7433", unit = "m³")
            outScalar("volume_v", "Volume", "V", 282.7433388230814, "≈ 282.74 m³", unit = "m³", absTol = 1e-3)
        }
        example(
            id = "ex_men_cylinder_sa",
            formulaId = "men_cylinder_sa",
            title = "Total surface area of a closed cylinder",
            problem = "Find the total surface area of a closed cylindrical drum with radius 3 m and height 10 m.",
            finalAnswer = "SA ≈ 245.04 m² (78π m²)",
            interpretation = "Includes both circular end caps plus the wrapped rectangular side wall."
        ) {
            scalar("radius_r", "r", "Radius", "3", unit = "m")
            scalar("height_h", "h", "Height", "10", unit = "m")
            s("Sum radius and height", "Compute r + h.", "3 + 10 = 13", res = "13", unit = "m")
            s("Apply 2πr(r + h)", "Combine top, bottom, and curved wall.", "SA = 2π(3)(13) = 78π ≈ 245.0442", res = "245.0442", unit = "m²")
            outScalar("surface_sa", "Total Surface Area", "SA", 245.04422698000386, "≈ 245.04 m²", unit = "m²", absTol = 1e-3)
        }
        example(
            id = "ex_men_cone_vol",
            formulaId = "men_cone_volume",
            title = "Volume of a right circular cone",
            problem = "Find the volume of a cone with base radius 3 m and height 8 m.",
            finalAnswer = "V ≈ 75.40 m³ (24π m³)",
            interpretation = "Three identical cones exactly fill a cylinder of the same base and height."
        ) {
            scalar("radius_r", "r", "Base radius", "3", unit = "m")
            scalar("height_h", "h", "Height", "8", unit = "m")
            s("Compute r²·h", "Evaluate 3² × 8.", "9 × 8 = 72", res = "72", unit = "m³")
            s("Multiply by π / 3", "A cone holds 1/3 the volume of the enclosing cylinder.", "V = 24π ≈ 75.3982", res = "75.3982", unit = "m³")
            outScalar("volume_v", "Volume", "V", 75.39822368615503, "≈ 75.40 m³", unit = "m³", absTol = 1e-3)
        }
        example(
            id = "ex_men_cone_sa_height",
            formulaId = "men_cone_sa",
            modeId = "from_height",
            title = "Cone surface area from radius & height",
            problem = "A solid cone has base radius 3 m and perpendicular height 4 m. Find its slant height and total surface area.",
            difficulty = INTERMEDIATE,
            finalAnswer = "SA ≈ 75.40 m² (l = 5 m)",
            interpretation = "First computing slant height l = 5 m allows direct substitution into πr(r + l)."
        ) {
            scalar("radius_r", "r", "Base radius", "3", unit = "m")
            scalar("height_h", "h", "Height", "4", unit = "m")
            s("Find slant height l", "Use Pythagoras on r and h.", "l = √(3² + 4²) = 5", res = "5", unit = "m")
            s("Apply SA = πr(r + l)", "Add base area πr² and lateral area πrl.", "SA = π(3)(3 + 5) = 24π ≈ 75.3982", res = "75.3982", unit = "m²")
            outScalar("surface_sa", "Total Surface Area", "SA", 75.39822368615503, "≈ 75.40 m²", unit = "m²", absTol = 1e-3)
            outScalar("slant_l", "Derived Slant Height", "l", 5.0, "5 m", unit = "m")
        }
        example(
            id = "ex_men_cone_sa_slant",
            formulaId = "men_cone_sa",
            modeId = "from_slant",
            title = "Cone surface area from slant height",
            problem = "A cone has base radius 3 m and known slant height 5 m. Calculate its total surface area.",
            finalAnswer = "SA ≈ 75.40 m² (24π m²)",
            interpretation = "Matches the radius-and-height mode result identically."
        ) {
            scalar("radius_r", "r", "Base radius", "3", unit = "m")
            scalar("slant_l", "l", "Slant height", "5", unit = "m")
            assume("Slant height l must satisfy l ≥ r.")
            s("Apply SA = πr(r + l)", "Compute π × 3 × (3 + 5).", "SA = 24π ≈ 75.3982", res = "75.3982", unit = "m²")
            outScalar("surface_sa", "Total Surface Area", "SA", 75.39822368615503, "≈ 75.40 m²", unit = "m²", absTol = 1e-3)
        }
        example(
            id = "ex_geo_sphere_vol",
            formulaId = "geo_sphere_volume",
            title = "Volume of a sphere with radius 3 m",
            problem = "Find the volume of a spherical balloon of radius 3 m.",
            finalAnswer = "V ≈ 113.10 m³ (36π m³)",
            interpretation = "At r = 3, the numeric values of volume and surface area happen to match (different units!)."
        ) {
            scalar("radius_r", "r", "Radius", "3", unit = "m")
            s("Cube the radius", "Compute r³.", "3³ = 27", res = "27", unit = "m³")
            s("Multiply by 4π / 3", "Cancel 27 / 3 = 9.", "V = 36π ≈ 113.0973", res = "113.0973", unit = "m³")
            outScalar("volume_v", "Volume", "V", 113.09733552923254, "≈ 113.10 m³", unit = "m³", absTol = 1e-3)
        }
        example(
            id = "ex_men_sphere_sa",
            formulaId = "men_sphere_sa",
            title = "Surface area of a sphere with radius 3 m",
            problem = "Compute the surface area of a sphere of radius 3 m.",
            finalAnswer = "SA ≈ 113.10 m² (36π m²)",
            interpretation = "A sphere's surface area equals four times the area of its great circle."
        ) {
            scalar("radius_r", "r", "Radius", "3", unit = "m")
            s("Apply SA = 4πr²", "Compute 4 × π × 3².", "SA = 36π ≈ 113.0973", res = "113.0973", unit = "m²")
            outScalar("surface_sa", "Surface Area", "SA", 113.09733552923255, "≈ 113.10 m²", unit = "m²", absTol = 1e-3)
        }
        example(
            id = "ex_men_hemisphere",
            formulaId = "men_hemisphere_volume_sa",
            title = "Solid hemisphere of radius 3 m",
            problem = "Find the volume and total surface area (including the flat circular base) of a solid hemisphere with radius 3 m.",
            finalAnswer = "V ≈ 56.55 m³, TSA ≈ 84.82 m²",
            interpretation = "The flat cut face adds an extra πr², so solid TSA is 3πr², not 2πr²."
        ) {
            scalar("radius_r", "r", "Radius", "3", unit = "m")
            s("Volume = (2/3)πr³", "Half of the full sphere volume.", "V = (2/3)π(27) = 18π ≈ 56.5487", res = "56.5487", unit = "m³")
            s("Total Surface Area = 3πr²", "Curved half (2πr²) plus flat circular base (πr²).", "TSA = 3π(9) = 27π ≈ 84.8230", res = "84.8230", unit = "m²")
            outScalar("volume_v", "Volume", "V", 56.54866776461627, "≈ 56.55 m³", unit = "m³", absTol = 1e-3)
            outScalar("surface_tsa", "Total Surface Area", "TSA", 84.82300164692441, "≈ 84.82 m²", unit = "m²", absTol = 1e-3)
        }
        example(
            id = "ex_men_pyramid_vol",
            formulaId = "men_pyramid_volume",
            title = "Volume of a square-base pyramid",
            problem = "A pyramid has a base area of 25 m² and a perpendicular height of 9 m. Find its volume.",
            finalAnswer = "V = 75 m³",
            interpretation = "Works for any pyramid regardless of base polygon shape."
        ) {
            scalar("base_area_b", "B", "Base area", "25", unit = "m²")
            scalar("height_h", "h", "Height", "9", unit = "m")
            s("Apply V = (B · h) / 3", "Divide 25 × 9 by 3.", "V = (25 × 9) / 3 = 25 × 3 = 75", res = "75", unit = "m³")
            outScalar("volume_v", "Volume", "V", 75.0, "75 m³", unit = "m³")
        }
        example(
            id = "ex_men_frustum_vol",
            formulaId = "men_frustum_volume",
            title = "Volume of a conical bucket (frustum)",
            problem = "A conical frustum has height 6 m, larger base radius 4 m, and smaller top radius 2 m. Compute its volume.",
            difficulty = INTERMEDIATE,
            finalAnswer = "V ≈ 175.93 m³ (56π m³)",
            interpretation = "Setting r = 0 reduces the formula to a cone; setting r = R reduces it to a cylinder."
        ) {
            scalar("height_h", "h", "Height", "6", unit = "m")
            scalar("radius_R", "R", "Larger radius", "4", unit = "m")
            scalar("radius_r", "r", "Smaller radius", "2", unit = "m")
            s("Evaluate R² + Rr + r²", "Substitute R = 4, r = 2.", "16 + 8 + 4 = 28", res = "28", unit = "m²")
            s("Multiply by πh / 3", "Since h / 3 = 2, multiply 2π × 28.", "V = 56π ≈ 175.9292", res = "175.9292", unit = "m³")
            outScalar("volume_v", "Volume", "V", 175.92918860102841, "≈ 175.93 m³", unit = "m³", absTol = 1e-3)
        }
        example(
            id = "ex_trig_law_sines_side",
            formulaId = "trig_law_sines",
            modeId = "find_side",
            title = "Solve AAS triangle using Law of Sines",
            problem = "In a triangle, side a = 10, angle A = 30°, and angle B = 45°. Find side b, angle C, and side c.",
            difficulty = INTERMEDIATE,
            finalAnswer = "b ≈ 14.14, C = 105°, c ≈ 19.32",
            interpretation = "The longest side (c) lies opposite the largest angle (105°)."
        ) {
            scalar("side_a", "a", "Side opposite A", "10")
            scalar("angle_A", "A", "Angle A", "30", unit = "°")
            scalar("angle_B", "B", "Angle B", "45", unit = "°")
            assume("A > 0°, B > 0°, and A + B < 180°.")
            s("Find angle C", "Interior angles sum to 180°.", "C = 180° - 30° - 45° = 105°", res = "105", unit = "°")
            s("Solve for side b", "Use b = a · sin(B) / sin(A).", "b = 10 × 0.707107 / 0.5 ≈ 14.1421", res = "14.1421")
            s("Solve for side c", "Use c = a · sin(C) / sin(A).", "c = 10 × 0.965926 / 0.5 ≈ 19.3185", res = "19.3185")
            outScalar("side_b", "Side b", "b", 14.142135623730951, "≈ 14.14", absTol = 1e-4)
            outScalar("angle_C", "Angle C", "C", 105.0, "105°", unit = "°")
            outScalar("side_c", "Side c", "c", 19.31851652578137, "≈ 19.32", absTol = 1e-4)
        }
        example(
            id = "ex_trig_law_sines_ssa",
            formulaId = "trig_law_sines",
            modeId = "ssa_ambiguous",
            title = "Ambiguous SSA case (two triangles)",
            problem = "Given a = 10, b = 14, and angle A = 30°, find both valid solutions for angles B and C.",
            difficulty = ADVANCED,
            finalAnswer = "B ≈ 44.43° (C ≈ 105.57°) or B ≈ 135.57° (C ≈ 14.43°)",
            interpretation = "Two distinct triangles share the same SSA measurements because sin(B) = sin(180° - B)."
        ) {
            scalar("side_a", "a", "Side opposite A", "10")
            scalar("side_b", "b", "Side opposite B", "14")
            scalar("angle_A", "A", "Angle A", "30", unit = "°")
            assume("When a < b and sin(B) < 1, both acute B₁ and obtuse B₂ = 180° - B₁ may be valid.")
            s("Compute sin(B)", "Apply sin(B) = b · sin(A) / a.", "sin(B) = 14 × 0.5 / 10 = 0.7", res = "0.7")
            s("Acute solution B₁, C₁", "Take arcsin(0.7).", "B₁ ≈ 44.43°,  C₁ = 150° - 44.43° ≈ 105.57°")
            s("Obtuse solution B₂, C₂", "Supplement 180° - B₁ also keeps A + B₂ < 180°.", "B₂ ≈ 135.57°,  C₂ = 150° - 135.57° ≈ 14.43°")
            outExact("angle_B", "Angle B (Ambiguous SSA)", "B", SolverValue.RootSet("2 valid triangles", listOf(SolverValue.Scalar(44.4270040008057), SolverValue.Scalar(135.5729959991943))), "44.43° or 135.57°", unit = "°", absTol = 1e-3)
            outExact("angle_C", "Corresponding Angle C", "C", SolverValue.RootSet("2 valid values", listOf(SolverValue.Scalar(105.57299599919429), SolverValue.Scalar(14.42700400080571))), "105.57° or 14.43°", unit = "°", absTol = 1e-3)
        }
        example(
            id = "ex_trig_law_cosines_sas",
            formulaId = "trig_law_cosines",
            modeId = "sas_find_side",
            title = "SAS: find third side c",
            problem = "Two sides of a triangle measure 5 and 7 with an included angle of 60°. Find the third side c.",
            difficulty = INTERMEDIATE,
            finalAnswer = "c ≈ 6.245 (√39)",
            interpretation = "Extends Pythagoras to any triangle by adding the -2ab cos(C) correction term."
        ) {
            scalar("side_a", "a", "Side a", "5")
            scalar("side_b", "b", "Side b", "7")
            scalar("angle_C", "C", "Included angle", "60", unit = "°")
            s("Apply c² = a² + b² - 2ab cos(C)", "Note cos(60°) = 0.5.", "c² = 25 + 49 - 2(5)(7)(0.5) = 74 - 35 = 39", res = "39")
            s("Take square root", "Evaluate √39.", "c ≈ 6.2450", res = "6.2450")
            outScalar("side_c", "Side c", "c", 6.244997998398398, "≈ 6.245", absTol = 1e-4)
        }
        example(
            id = "ex_trig_law_cosines_sss",
            formulaId = "trig_law_cosines",
            modeId = "sss_find_angle",
            title = "SSS: find angle opposite side 7",
            problem = "A triangle has sides a = 5, b = 6, and c = 7. Find the angle C opposite side c.",
            difficulty = INTERMEDIATE,
            finalAnswer = "C ≈ 78.46°",
            interpretation = "Since cos(C) > 0, the largest angle is acute — making this an acute triangle."
        ) {
            scalar("side_a", "a", "Side a", "5")
            scalar("side_b", "b", "Side b", "6")
            scalar("side_c", "c", "Side opposite C", "7")
            s("Solve for cos(C)", "Use (a² + b² - c²) / (2ab).", "cos(C) = (25 + 36 - 49) / 60 = 12 / 60 = 0.2", res = "0.2")
            s("Take inverse cosine", "Evaluate arccos(0.2) in degrees.", "C ≈ 78.4630°", res = "78.4630", unit = "°")
            outScalar("angle_C", "Angle C", "C", 78.46304096718453, "≈ 78.46°", unit = "°", absTol = 1e-3)
        }
        example(
            id = "ex_trig_sas_area",
            formulaId = "trig_triangle_sas_area",
            title = "SAS triangle area (30° included)",
            problem = "Find the area of a triangle with sides 8 m and 10 m enclosing a 30° angle.",
            finalAnswer = "A = 20 m²",
            interpretation = "Notice b·sin(C) = 5 m is simply the effective perpendicular height."
        ) {
            scalar("side_a", "a", "Side a", "8", unit = "m")
            scalar("side_b", "b", "Side b", "10", unit = "m")
            scalar("angle_C", "C", "Included angle", "30", unit = "°")
            s("Evaluate sin(30°)", "sin(30°) = 0.5.", "sin(30°) = 0.5", res = "0.5")
            s("Apply A = ½ab sin(C)", "Compute 0.5 × 8 × 10 × 0.5.", "A = 20", res = "20", unit = "m²")
            outScalar("area_a", "Triangle Area", "A", 20.0, "20 m²", unit = "m²")
        }
        example(
            id = "ex_trig_tan_sum",
            formulaId = "trig_tan_sum",
            title = "Verify tan(30° + 15°) = tan(45°)",
            problem = "Compute tan(30° + 15°) using the tangent angle-addition formula.",
            difficulty = INTERMEDIATE,
            finalAnswer = "tan(45°) = 1",
            interpretation = "Confirms that the sum formula matches the exact value tan(45°) = 1."
        ) {
            scalar("angle_alpha", "α", "Angle α", "30", unit = "°")
            scalar("angle_beta", "β", "Angle β", "15", unit = "°")
            assume("Undefined where 1 - tan(α)·tan(β) = 0 (odd multiples of 90°).")
            s("Apply tangent sum identity", "Use (tan α + tan β) / (1 - tan α · tan β).", "tan(30° + 15°) = tan(45°) = 1", res = "1")
            outScalar("tan_sum_out", "tan(α + β)", "tan(α+β)", 1.0, "1", absTol = 1e-5)
        }
        example(
            id = "ex_trig_double_sin",
            formulaId = "trig_double_sin",
            title = "Evaluate sin(2 × 15°)",
            problem = "Use the double-angle sine identity to evaluate sin(2θ) when θ = 15°.",
            finalAnswer = "sin(30°) = 0.5",
            interpretation = "Double-angle identities turn products of sin and cos at θ into a single trig term at 2θ."
        ) {
            scalar("angle_theta", "θ", "Angle θ", "15", unit = "°")
            s("Apply sin(2θ) = 2 sin(θ) cos(θ)", "Rewrite using 2θ = 30°.", "sin(2 × 15°) = sin(30°) = 0.5", res = "0.5")
            outScalar("sin_2theta_out", "sin(2θ)", "sin(2θ)", 0.5, "0.5", absTol = 1e-5)
        }
        example(
            id = "ex_trig_deg_to_rad",
            formulaId = "trig_deg_rad",
            modeId = "deg_to_rad",
            title = "Convert 90° to radians",
            problem = "Convert a right angle (90°) into radians.",
            finalAnswer = "π / 2 rad ≈ 1.5708 rad",
            interpretation = "A full circle is 360° = 2π rad, so a quarter-turn is π / 2 rad."
        ) {
            scalar("theta_deg", "θ_deg", "Degrees", "90", unit = "°")
            s("Multiply by π / 180", "Simplify 90 / 180 = 1/2.", "90 × (π / 180) = π / 2 ≈ 1.5708", res = "1.5708", unit = "rad")
            outScalar("theta_rad", "Radians", "θ_rad", 1.5707963267948966, "≈ 1.5708 rad (π/2)", unit = "rad", absTol = 1e-4)
        }
        example(
            id = "ex_trig_rad_to_deg",
            formulaId = "trig_deg_rad",
            modeId = "rad_to_deg",
            title = "Convert π/3 rad to degrees",
            problem = "Convert 1.0471975512 radians (π/3) into degrees.",
            finalAnswer = "60°",
            interpretation = "One radian equals approximately 57.2958°."
        ) {
            scalar("theta_rad", "θ_rad", "Radians", "1.0471975512", unit = "rad")
            s("Multiply by 180 / π", "Cancel π.", "(π / 3) × (180 / π) = 60°", res = "60", unit = "°")
            outScalar("theta_deg", "Degrees", "θ_deg", 60.0, "60°", unit = "°", absTol = 1e-3)
        }
        example(
            id = "ex_coord_distance",
            formulaId = "coord_distance",
            title = "2D distance between (1, 2) and (4, 6)",
            problem = "Find the Euclidean distance between points P₁(1, 2) and P₂(4, 6).",
            finalAnswer = "d = 5",
            interpretation = "The segment forms the hypotenuse of a 3-4-5 right triangle."
        ) {
            scalar("x1", "x₁", "P₁ x", "1")
            scalar("y1", "y₁", "P₁ y", "2")
            scalar("x2", "x₂", "P₂ x", "4")
            scalar("y2", "y₂", "P₂ y", "6")
            s("Compute differences", "Subtract coordinates.", "Δx = 4 - 1 = 3,  Δy = 6 - 2 = 4")
            s("Apply distance formula", "Evaluate √(3² + 4²).", "d = √(9 + 16) = √25 = 5", res = "5")
            outScalar("dist_d", "Distance", "d", 5.0, "5")
        }
        example(
            id = "ex_coord_distance_3d",
            formulaId = "coord_distance_3d",
            title = "3D distance between two points",
            problem = "Find the distance between P₁(1, 2, 3) and P₂(4, 6, 3) in 3D space.",
            difficulty = INTERMEDIATE,
            finalAnswer = "d = 5",
            interpretation = "Both points lie in the horizontal plane z = 3."
        ) {
            scalar("x1", "x₁", "P₁ x", "1")
            scalar("y1", "y₁", "P₁ y", "2")
            scalar("z1", "z₁", "P₁ z", "3")
            scalar("x2", "x₂", "P₂ x", "4")
            scalar("y2", "y₂", "P₂ y", "6")
            scalar("z2", "z₂", "P₂ z", "3")
            s("Find Δx, Δy, Δz", "Subtract matching coordinates.", "Δx = 3,  Δy = 4,  Δz = 0")
            s("Evaluate √(Δx² + Δy² + Δz²)", "Compute √(9 + 16 + 0).", "d = √25 = 5", res = "5")
            outScalar("dist_d", "3D Distance", "d", 5.0, "5")
        }
        example(
            id = "ex_coord_midpoint",
            formulaId = "coord_midpoint",
            title = "Midpoint of (2, 4) and (6, 10)",
            problem = "Find the midpoint M of the segment connecting (2, 4) and (6, 10).",
            finalAnswer = "M = (4, 7)",
            interpretation = "M sits at equal distance from both endpoints."
        ) {
            scalar("x1", "x₁", "P₁ x", "2")
            scalar("y1", "y₁", "P₁ y", "4")
            scalar("x2", "x₂", "P₂ x", "6")
            scalar("y2", "y₂", "P₂ y", "10")
            s("Average x and y separately", "Compute ((2+6)/2, (4+10)/2).", "M = (4, 7)", res = "(4, 7)")
            outExact("midpoint_m", "Midpoint", "M", SolverValue.Point2D(4.0, 7.0), "(4, 7)")
        }
        example(
            id = "ex_coord_section",
            formulaId = "coord_section",
            title = "Divide segment in ratio 2:3",
            problem = "Find the point P that internally divides the segment from (0, 0) to (10, 5) in the ratio 2:3.",
            difficulty = INTERMEDIATE,
            finalAnswer = "P = (4, 2)",
            interpretation = "P lies 2/5 of the way from P₁ to P₂."
        ) {
            scalar("x1", "x₁", "P₁ x", "0")
            scalar("y1", "y₁", "P₁ y", "0")
            scalar("x2", "x₂", "P₂ x", "10")
            scalar("y2", "y₂", "P₂ y", "5")
            scalar("ratio_m", "m", "Ratio m", "2")
            scalar("ratio_n", "n", "Ratio n", "3")
            s("Compute total ratio parts", "Add m + n.", "m + n = 2 + 3 = 5", res = "5")
            s("Compute weighted coordinates", "Weight P₂ by m/(m+n) and P₁ by n/(m+n).", "x = (2·10 + 3·0)/5 = 4,  y = (2·5 + 3·0)/5 = 2")
            outExact("point_p", "Dividing Point", "P", SolverValue.Point2D(4.0, 2.0), "(4, 2)")
        }
        example(
            id = "ex_coord_slope",
            formulaId = "coord_slope",
            title = "Slope between (1, 2) and (5, 10)",
            problem = "Calculate the slope of the straight line passing through (1, 2) and (5, 10).",
            finalAnswer = "m = 2",
            interpretation = "For every 1 unit moved right, the line rises by 2 units."
        ) {
            scalar("x1", "x₁", "P₁ x", "1")
            scalar("y1", "y₁", "P₁ y", "2")
            scalar("x2", "x₂", "P₂ x", "5")
            scalar("y2", "y₂", "P₂ y", "10")
            assume("Non-vertical line (x₂ ≠ x₁).")
            s("Compute rise over run", "Divide y₂ - y₁ by x₂ - x₁.", "m = (10 - 2) / (5 - 1) = 8 / 4 = 2", res = "2")
            outScalar("slope_m", "Slope", "m", 2.0, "2")
        }
        example(
            id = "ex_coord_pt_line",
            formulaId = "coord_point_line_dist",
            title = "Distance from point (2, 3) to line",
            problem = "Find the shortest perpendicular distance from (2, 3) to the line 3x + 4y - 3 = 0.",
            difficulty = INTERMEDIATE,
            finalAnswer = "d = 3",
            interpretation = "The closest point on the line sits exactly 3 units away from (2, 3)."
        ) {
            scalar("x0", "x₀", "Point x", "2")
            scalar("y0", "y₀", "Point y", "3")
            scalar("line_a", "A", "Coeff A", "3")
            scalar("line_b", "B", "Coeff B", "4")
            scalar("line_c", "C", "Const C", "-3")
            assume("A and B cannot both be 0.")
            s("Evaluate numerator |Ax₀ + By₀ + C|", "Substitute (2, 3).", "|3(2) + 4(3) - 3| = |6 + 12 - 3| = 15", res = "15")
            s("Compute norm √(A² + B²)", "Evaluate √(3² + 4²).", "√(9 + 16) = 5", res = "5")
            s("Divide", "Compute 15 / 5.", "d = 15 / 5 = 3", res = "3")
            outScalar("dist_d", "Perpendicular Distance", "d", 3.0, "3")
        }
        example(
            id = "ex_concept_trig_pyth",
            formulaId = "trig_pythagorean_id",
            modeId = null,
            title = "Verify identity at θ = 30°",
            problem = "Check sin²(30°) + cos²(30°) = 1 using exact special-angle values.",
            conceptual = true,
            finalAnswer = "1 (holds for all real θ)",
            interpretation = "Follows directly from the unit circle equation x² + y² = 1."
        ) {
            given("theta", "θ", "Angle", "30", unit = "°")
            s("Substitute exact values", "sin(30°) = 1/2, cos(30°) = √3/2.", "(1/2)² + (√3/2)² = 1/4 + 3/4")
            s("Add fractions", "Simplify 4 / 4.", "4/4 = 1")
            outConcept("result", "Sum", "sin²+cos²", "1")
        }
        example(
            id = "ex_concept_trig_sin_sum",
            formulaId = "trig_sine_sum",
            modeId = null,
            title = "Exact value of sin(75°)",
            problem = "Find sin(75°) by splitting 75° = 45° + 30°.",
            difficulty = INTERMEDIATE,
            conceptual = true,
            finalAnswer = "(√6 + √2) / 4 ≈ 0.9659",
            interpretation = "Turns unfamiliar angles into combinations of exact special angles."
        ) {
            given("alpha", "α", "Angle α", "45", unit = "°")
            given("beta", "β", "Angle β", "30", unit = "°")
            s("Expand sin(45° + 30°)", "Apply sin α cos β + cos α sin β.", "(√2/2)(√3/2) + (√2/2)(1/2)")
            s("Combine numerator", "Simplify over common denominator 4.", "(√6 + √2) / 4 ≈ 0.9659")
            outConcept("result", "Exact value", "sin(75°)", "(√6 + √2) / 4 ≈ 0.9659")
        }
        example(
            id = "ex_concept_coord_si",
            formulaId = "coord_slope_intercept",
            modeId = null,
            title = "Evaluate y = 2x - 3 at x = 4",
            problem = "Given a line with slope m = 2 and y-intercept b = -3, find y when x = 4.",
            conceptual = true,
            finalAnswer = "y = 5",
            interpretation = "The line crosses the y-axis at (0, -3) and passes through (4, 5)."
        ) {
            given("m", "m", "Slope", "2")
            given("b", "b", "y-intercept", "-3")
            given("x", "x", "x-value", "4")
            s("Substitute into y = mx + b", "Evaluate 2(4) - 3.", "y = 8 - 3 = 5")
            outConcept("y", "Line value", "y", "5 (point (4, 5))")
        }
        example(
            id = "ex_concept_coord_ps",
            formulaId = "coord_point_slope",
            modeId = null,
            title = "Line through (2, 5) with slope 3",
            problem = "Write the equation of a line passing through (2, 5) with slope 3.",
            conceptual = true,
            finalAnswer = "y - 5 = 3(x - 2)  ⇔  y = 3x - 1",
            interpretation = "Point-slope form is ideal whenever one point and slope are known."
        ) {
            given("pt", "(x₁,y₁)", "Point", "(2, 5)")
            given("m", "m", "Slope", "3")
            s("Substitute into y - y₁ = m(x - x₁)", "Plug in x₁ = 2, y₁ = 5, m = 3.", "y - 5 = 3(x - 2)")
            s("Optional slope-intercept form", "Distribute and add 5.", "y = 3x - 1")
            outConcept("eq", "Equation", "y", "y = 3x - 1")
        }
        example(
            id = "ex_concept_coord_circle",
            formulaId = "coord_circle_eq",
            modeId = null,
            title = "Circle centered at (2, -1) with r = 5",
            problem = "Write the standard equation of a circle centered at (2, -1) with radius 5.",
            conceptual = true,
            finalAnswer = "(x - 2)² + (y + 1)² = 25",
            interpretation = "Every point (x, y) satisfying this equation sits at distance 5 from (2, -1)."
        ) {
            given("center", "(h, k)", "Center", "(2, -1)")
            given("r", "r", "Radius", "5")
            s("Substitute h, k, r", "Watch the sign of k = -1: y - (-1) = y + 1.", "(x - 2)² + (y + 1)² = 5²")
            s("Square the radius", "Compute 5² = 25.", "(x - 2)² + (y + 1)² = 25")
            outConcept("eq", "Circle equation", "Equation", "(x - 2)² + (y + 1)² = 25")
        }
        example(
            id = "ex_concept_coord_parabola",
            formulaId = "coord_parabola_vertex",
            modeId = null,
            title = "Parabola with vertex (1, -4) and a = 2",
            problem = "Write the vertex-form parabola opening upward with stretch factor a = 2 and vertex (1, -4).",
            difficulty = INTERMEDIATE,
            conceptual = true,
            finalAnswer = "y = 2(x - 1)² - 4",
            interpretation = "Vertex form immediately exposes the parabola's turning point and axis of symmetry."
        ) {
            given("a", "a", "Scale factor", "2")
            given("vertex", "(h, k)", "Vertex", "(1, -4)")
            s("Substitute into y = a(x - h)² + k", "Insert a = 2, h = 1, k = -4.", "y = 2(x - 1)² - 4")
            s("Read off symmetry & minimum", "Since a > 0, the minimum value is k = -4 at x = 1.", "Vertex minimum: (1, -4)")
            outConcept("eq", "Vertex form", "y", "y = 2(x - 1)² - 4")
        }
    }
}
