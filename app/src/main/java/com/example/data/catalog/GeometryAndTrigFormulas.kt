package com.example.data.catalog

import com.example.data.CalculationReadiness
import com.example.data.FormulaCategory
import com.example.data.FormulaConstant
import com.example.data.FormulaEntry
import com.example.data.UnitDimension
import com.example.data.VariableDataType
import com.example.data.VariableDefinition
import com.example.data.VariableRole

/**
 * Verified formulas for Geometry, Mensuration, Trigonometry, and Coordinate Geometry.
 * All original stable IDs (`geo_*`, `trig_*`, `coord_*`) are preserved verbatim.
 */
internal object GeometryAndTrigFormulas {

    private val piConstant = FormulaConstant(
        id = "const_pi",
        symbol = "π",
        value = kotlin.math.PI,
        description = "Ratio of a circle's circumference to its diameter (≈ 3.141592653589793)",
        isUserEditable = false
    )

    val entries: List<FormulaEntry> = listOf(
        // ==================== GEOMETRY (13: 8 T1, 5 T2) ====================
        FormulaEntry(
            id = "geo_pythagorean",
            name = "Pythagorean Theorem",
            expression = "a² + b² = c²",
            plainTextExpression = "a^2 + b^2 = c^2",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("Pythagoras theorem", "right triangle hypotenuse"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "Length of leg a", id = "leg_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("b", "Length of leg b", id = "leg_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("c", "Length of the hypotenuse opposite the 90° angle", id = "hyp_c", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Relates the side lengths of any right-angled triangle in Euclidean geometry. Switch modes to solve for hypotenuse c or either leg (requiring c > other leg).",
            units = "Length (m, cm, in, etc.)",
            conditions = listOf("Right triangle with 90° angle between sides a and b", "When solving for a leg, c must be strictly greater than the known leg"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "geo_triangle_area",
            name = "Area of a Triangle (Base–Height)",
            expression = "A = (1 / 2) · b · h",
            plainTextExpression = "A = 0.5 * b * h",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("triangle area", "half base times height"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("A", "Area of the triangle", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("b", "Length of the chosen base", id = "base_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Perpendicular height to base b", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Calculates triangle area when the base and its corresponding perpendicular altitude are known. Use Heron's formula when only the three side lengths are given.",
            units = "Area (m², cm², ft²)",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "geo_heron",
            name = "Heron's Triangle Area",
            expression = "A = √(s(s - a)(s - b)(s - c)),  s = (a + b + c) / 2",
            plainTextExpression = "A = sqrt(s*(s-a)*(s-b)*(s-c)), s = (a+b+c)/2",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("Hero's formula", "triangle area from three sides"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "Length of side a", id = "side_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("b", "Length of side b", id = "side_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("c", "Length of side c", id = "side_c", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("s", "Semi-perimeter (a + b + c) / 2", id = "semi_s", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INTERMEDIATE, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("A", "Area of the triangle", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA)
            ),
            explanation = "Computes the area of any triangle knowing only its three side lengths without requiring a height. Uses Kahan's sorted formula for stability on thin triangles.",
            units = "Area (m², cm²)",
            conditions = listOf("Triangle inequality holds: a + b > c, b + c > a, a + c > b"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "geo_equilateral_area",
            name = "Area of an Equilateral Triangle",
            expression = "A = (√3 / 4) · a²",
            plainTextExpression = "A = (sqrt(3) / 4) * a^2",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("equilateral triangle area"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("A", "Area of the equilateral triangle", id = "area_A", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("a", "Length of each equal side", id = "side_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Specialized formula for a triangle with all three sides equal and all interior angles equal to 60°. Its height is h = (√3 / 2) · a.",
            units = "Area (m², cm², ft²)",
            displayOrder = 4
        ),
        FormulaEntry(
            id = "geo_rectangle_area",
            name = "Area & Perimeter of a Rectangle",
            expression = "A = l · w,  P = 2 · (l + w)",
            plainTextExpression = "A = l * w, P = 2 * (l + w)",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("rectangle area", "rectangle perimeter"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("A", "Interior area of the rectangle", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("P", "Total perimeter around the boundary", id = "perim_p", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("l", "Length of the rectangle", id = "length_l", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("w", "Width of the rectangle", id = "width_w", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Computes enclosed area and boundary distance for a rectangle. For a square with side s, set l = w = s.",
            units = "Area (m², cm²), Length (m, cm)",
            displayOrder = 5
        ),
        FormulaEntry(
            id = "geo_parallelogram_area",
            name = "Area of a Parallelogram",
            expression = "A = b · h",
            plainTextExpression = "A = b * h",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("parallelogram area"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("A", "Area of the parallelogram", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("b", "Length of the base", id = "base_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Perpendicular height between parallel bases", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Multiplies the base length by the perpendicular altitude (not the slanted side length).",
            units = "Area (m², cm², ft²)",
            displayOrder = 6
        ),
        FormulaEntry(
            id = "geo_trapezoid_area",
            name = "Area of a Trapezoid",
            expression = "A = ((a + b) / 2) · h",
            plainTextExpression = "A = ((a + b) / 2) * h",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("trapezium area", "area of trapezoid"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("A", "Area of the trapezoid", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("a", "Length of first parallel base", id = "base_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("b", "Length of second parallel base", id = "base_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Perpendicular distance between the parallel bases", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Multiplies the average length of the two parallel sides by the perpendicular height between them.",
            units = "Area (m², cm², ft²)",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "geo_rhombus_area",
            name = "Area of a Rhombus",
            expression = "A = (d₁ · d₂) / 2",
            plainTextExpression = "A = (d1 * d2) / 2",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("diamond area", "rhombus diagonals"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("A", "Area of the rhombus", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("d₁", "Length of first diagonal", id = "diag_d1", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("d₂", "Length of second diagonal", id = "diag_d2", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Computes the area of any rhombus (or kite) from half the product of its perpendicular diagonals.",
            units = "Area (m², cm², ft²)",
            displayOrder = 8
        ),
        FormulaEntry(
            id = "geo_circle_area",
            name = "Area of a Circle",
            expression = "A = π · r²",
            plainTextExpression = "A = pi * r^2",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("circle area", "pi r squared"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("A", "Area enclosed by the circle", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("r", "Radius of the circle", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Calculates the interior area of a circle from its radius r.",
            units = "Area (m², cm², ft²)",
            displayOrder = 9
        ),
        FormulaEntry(
            id = "geo_circle_circumference",
            name = "Circumference of a Circle",
            expression = "C = 2 · π · r",
            plainTextExpression = "C = 2 * pi * r",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("perimeter of circle", "circle circumference"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("C", "Perimeter (circumference) of the circle", id = "circ_c", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("r", "Radius of the circle (diameter d = 2r)", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Gives the distance around the boundary of a circle.",
            units = "Length (m, cm, in)",
            displayOrder = 10
        ),
        FormulaEntry(
            id = "geo_sector_area",
            name = "Area of a Circular Sector",
            expression = "A = (θ / 360°) · π · r²  =  (1 / 2) · r² · θ_rad",
            plainTextExpression = "A = (θ / 360°) * pi * r^2 = 0.5 * r^2 * θ_rad",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("sector area", "pie slice area"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("A", "Area of the circular sector", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("r", "Radius of the circle", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("θ", "Central angle (use DEG/RAD toggle)", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE, restriction = "θ > 0")
            ),
            explanation = "Calculates the area of a slice of a circle bounded by two radii and an arc. Toggle DEG or RAD to supply the central angle in degrees or radians.",
            units = "Area (m², cm², ft²)",
            conditions = listOf("r > 0", "θ > 0 (≤ 360° / 2π rad for a single circle)"),
            displayOrder = 11
        ),
        FormulaEntry(
            id = "geo_arc_length",
            name = "Arc Length of a Circle",
            expression = "L = r · θ_rad  =  (θ / 360°) · 2 · π · r",
            plainTextExpression = "L = r * θ_rad = (θ / 360°) * 2 * pi * r",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("circular arc length"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("L", "Curved length of the circular arc", id = "arc_l", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("r", "Radius of the circle", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("θ", "Central angle (use DEG/RAD toggle)", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE, restriction = "θ > 0")
            ),
            explanation = "Measures the distance along the circumference subtended by central angle θ. Toggle DEG or RAD to choose angle units.",
            units = "Length (m, cm, in)",
            conditions = listOf("r > 0", "θ > 0"),
            displayOrder = 12
        ),
        FormulaEntry(
            id = "geo_polygon_angles",
            name = "Sum of Interior Angles (Polygon)",
            expression = "S = (n - 2) × 180°",
            plainTextExpression = "S = (n - 2) * 180 deg",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("polygon angle sum", "interior angle total"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("S", "Sum of all interior angles", id = "sum_s", type = VariableDataType.ANGLE, role = VariableRole.OUTPUT, unit = "°", dimension = UnitDimension.ANGLE),
                VariableDefinition("Regular ∠", "Each interior angle if polygon is regular (S / n)", id = "regular_angle", type = VariableDataType.ANGLE, role = VariableRole.OUTPUT, unit = "°", dimension = UnitDimension.ANGLE),
                VariableDefinition("n", "Number of sides (n ≥ 3)", id = "sides_n", type = VariableDataType.POSITIVE_INTEGER, role = VariableRole.INPUT, restriction = "n ≥ 3")
            ),
            explanation = "Gives the total interior angle measure of any simple n-sided polygon. For a regular polygon, each interior angle equals S / n.",
            units = "Degrees (°)",
            conditions = listOf("n ≥ 3, integer"),
            displayOrder = 13
        ),

        // ==================== MENSURATION (11: 7 T1, 4 T2) ====================
        FormulaEntry(
            id = "men_cube_volume_sa",
            name = "Cube Volume & Surface Area",
            expression = "V = a³,  SA = 6 · a²",
            plainTextExpression = "V = a^3, SA = 6 * a^2",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("cube volume", "cube surface area"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("V", "Volume enclosed by the cube", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("SA", "Total surface area across all 6 faces", id = "surface_sa", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("a", "Length of one edge", id = "edge_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Calculates the 3D capacity and total outer area of a cube with edge length a. Its space diagonal is d = a · √3.",
            units = "Volume (m³, cm³), Area (m², cm²)",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "men_cuboid_volume_sa",
            name = "Rectangular Prism (Cuboid)",
            expression = "V = l · w · h,  SA = 2 · (l·w + w·h + h·l)",
            plainTextExpression = "V = l*w*h, SA = 2*(l*w + w*h + h*l)",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("box volume", "cuboid surface area", "rectangular solid"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("V", "Volume of the cuboid", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("SA", "Total surface area of the 6 faces", id = "surface_sa", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("l", "Length of the cuboid", id = "length_l", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("w", "Width of the cuboid", id = "width_w", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Height of the cuboid", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Gives the volume and total surface area of a right rectangular box. Its space diagonal is √(l² + w² + h²).",
            units = "Volume (m³, cm³), Area (m², cm²)",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "geo_cylinder_volume",
            name = "Volume of a Cylinder",
            expression = "V = π · r² · h",
            plainTextExpression = "V = pi * r^2 * h",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("cylinder volume", "circular cylinder capacity"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("V", "Volume of the right circular cylinder", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("r", "Radius of the circular base", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Height of the cylinder", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Multiplies the circular base area πr² by the perpendicular height h.",
            units = "Volume (m³, cm³, L)",
            displayOrder = 3
        ),
        FormulaEntry(
            id = "men_cylinder_sa",
            name = "Total Surface Area of a Cylinder",
            expression = "SA = 2 · π · r · (r + h)",
            plainTextExpression = "SA = 2 * pi * r * (r + h)",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("cylinder surface area", "TSA cylinder"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("SA", "Total surface area including both circular bases", id = "surface_sa", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("r", "Radius of the circular base", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Height of the cylinder", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Combines the curved lateral surface area (2πrh) with the areas of the top and bottom circular caps (2πr²).",
            units = "Area (m², cm², ft²)",
            displayOrder = 4
        ),
        FormulaEntry(
            id = "men_cone_volume",
            name = "Volume of a Right Circular Cone",
            expression = "V = (1 / 3) · π · r² · h",
            plainTextExpression = "V = (1/3) * pi * r^2 * h",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("cone volume"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("V", "Volume of the cone", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("r", "Radius of the circular base", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("h", "Perpendicular height from base to apex", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Equals one-third the volume of a cylinder sharing the same base radius and perpendicular height.",
            units = "Volume (m³, cm³, L)",
            displayOrder = 5
        ),
        FormulaEntry(
            id = "men_cone_sa",
            name = "Total Surface Area of a Cone",
            expression = "SA = π · r · (r + l),  l = √(r² + h²)",
            plainTextExpression = "SA = pi * r * (r + l), l = sqrt(r^2 + h^2)",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("cone surface area", "slant height cone"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("SA", "Total surface area of the closed cone", id = "surface_sa", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("r", "Radius of the circular base", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("l", "Slant height along the side (l ≥ r when provided directly)", id = "slant_l", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH, isOptional = true),
                VariableDefinition("h", "Perpendicular height (used to derive l)", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH, isOptional = true)
            ),
            explanation = "Adds the circular base area (πr²) to the curved lateral surface area (πrl), where slant height l follows from the Pythagorean theorem.",
            units = "Area (m², cm², ft²)",
            displayOrder = 6
        ),
        FormulaEntry(
            id = "geo_sphere_volume",
            name = "Volume of a Sphere",
            expression = "V = (4 / 3) · π · r³",
            plainTextExpression = "V = (4/3) * pi * r^3",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("sphere volume", "ball volume"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("V", "Volume of the sphere", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("r", "Radius of the sphere", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Determines the three-dimensional space enclosed by a sphere of radius r.",
            units = "Volume (m³, cm³, L)",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "men_sphere_sa",
            name = "Surface Area of a Sphere",
            expression = "SA = 4 · π · r²",
            plainTextExpression = "SA = 4 * pi * r^2",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("sphere surface area"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("SA", "Outer surface area of the sphere", id = "surface_sa", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("r", "Radius of the sphere", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Equals four times the area of a great circle (πr²) with the same radius.",
            units = "Area (m², cm², ft²)",
            displayOrder = 8
        ),
        FormulaEntry(
            id = "men_hemisphere_volume_sa",
            name = "Hemisphere Volume & Total Surface Area",
            expression = "V = (2 / 3) · π · r³,  TSA = 3 · π · r²",
            plainTextExpression = "V = (2/3) * pi * r^3, TSA = 3 * pi * r^2",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("half sphere volume", "hemisphere TSA"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("V", "Volume of the solid hemisphere", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("TSA", "Total surface area including the flat circular base", id = "surface_tsa", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("r", "Radius of the hemisphere", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Half a sphere has half the volume, while its total surface area adds the flat circular cross-section (πr²) to the curved dome (2πr²).",
            units = "Volume (m³, cm³), Area (m², cm²)",
            displayOrder = 9
        ),
        FormulaEntry(
            id = "men_pyramid_volume",
            name = "Volume of a Pyramid",
            expression = "V = (1 / 3) · B · h",
            plainTextExpression = "V = (1/3) * B * h",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("pyramid volume", "square pyramid volume"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            variables = listOf(
                VariableDefinition("V", "Volume of the pyramid", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("B", "Area of the polygonal base", id = "base_area_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("h", "Perpendicular height from base to apex", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Applies to any pyramid regardless of base polygon shape—equals one-third the product of base area and perpendicular height.",
            units = "Volume (m³, cm³, ft³)",
            displayOrder = 10
        ),
        FormulaEntry(
            id = "men_frustum_volume",
            name = "Volume of a Conical Frustum",
            expression = "V = (1 / 3) · π · h · (R² + R·r + r²)",
            plainTextExpression = "V = (1/3) * pi * h * (R^2 + R*r + r^2)",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("truncated cone volume", "bucket volume"),
            readiness = CalculationReadiness.DIRECT_NUMERIC,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("V", "Volume of the frustum", id = "volume_v", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m³", dimension = UnitDimension.VOLUME),
                VariableDefinition("h", "Perpendicular height between circular faces", id = "height_h", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("R", "Radius of the larger base", id = "radius_R", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("r", "Radius of the smaller base (0 ≤ r ≤ R)", id = "radius_r", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH)
            ),
            explanation = "Calculates the volume of a cone with its top sliced parallel to the base. Reduces to a cone when r = 0 and a cylinder when R = r.",
            units = "Volume (m³, cm³, L)",
            specialCases = listOf("r = 0 gives cone volume", "R = r gives cylinder volume"),
            displayOrder = 11
        ),

        // ==================== TRIGONOMETRY (12: 6 T2, 6 T4) ====================
        FormulaEntry(
            id = "trig_pythagorean_id",
            name = "Pythagorean Identity",
            expression = "sin²(θ) + cos²(θ) = 1",
            plainTextExpression = "sin(theta)^2 + cos(theta)^2 = 1",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("fundamental trig identity", "sine squared plus cosine squared"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Fundamental trigonometric identity derived from the unit circle x² + y² = 1.",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "trig_tangent_secant_id",
            name = "Tangent & Secant Identity",
            expression = "1 + tan²(θ) = sec²(θ)",
            plainTextExpression = "1 + tan(theta)^2 = sec(theta)^2",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("secant identity", "tan sec Pythagorean"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("θ", "Angle where cos(θ) ≠ 0", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE, restriction = "cos(θ) ≠ 0")
            ),
            explanation = "Obtained by dividing sin²(θ) + cos²(θ) = 1 through by cos²(θ). Valid wherever tangent and secant are defined.",
            conditions = listOf("cos(θ) ≠ 0"),
            displayOrder = 2
        ),
        FormulaEntry(
            id = "trig_cot_cosec_id",
            name = "Cotangent & Cosecant Identity",
            expression = "1 + cot²(θ) = csc²(θ)",
            plainTextExpression = "1 + cot(theta)^2 = csc(theta)^2",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("cosecant identity", "cot csc Pythagorean"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("θ", "Angle where sin(θ) ≠ 0", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE, restriction = "sin(θ) ≠ 0")
            ),
            explanation = "Obtained by dividing sin²(θ) + cos²(θ) = 1 through by sin²(θ). Valid wherever cotangent and cosecant are defined.",
            conditions = listOf("sin(θ) ≠ 0"),
            displayOrder = 3
        ),
        FormulaEntry(
            id = "trig_law_sines",
            name = "Law of Sines",
            expression = "a / sin(A) = b / sin(B) = c / sin(C)",
            plainTextExpression = "a/sin(A) = b/sin(B) = c/sin(C)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("sine rule", "sine law"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "Side opposite angle A", id = "side_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("b", "Side opposite angle B", id = "side_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("c", "Side opposite angle C", id = "side_c", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("A", "Angle opposite side a", id = "angle_A", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("B", "Angle opposite side b", id = "angle_B", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("C", "Angle opposite side c", id = "angle_C", type = VariableDataType.ANGLE, role = VariableRole.OUTPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Relates the sides and opposite angles of any triangle; useful for AAS, ASA, and ambiguous SSA triangle solving (0, 1, or 2 valid triangles).",
            conditions = listOf("A, B, C ∈ (0°, 180°) with A + B + C = 180°"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "trig_law_cosines",
            name = "Law of Cosines",
            expression = "c² = a² + b² - 2ab · cos(C)",
            plainTextExpression = "c^2 = a^2 + b^2 - 2*a*b*cos(C)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("cosine rule", "cosine law"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("a", "Length of side a", id = "side_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("b", "Length of side b", id = "side_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("c", "Length of side c opposite angle C", id = "side_c", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("C", "Angle opposite side c (0° < C < 180°)", id = "angle_C", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Generalizes the Pythagorean theorem to non-right triangles; supports both SAS (find side c) and SSS (find angle C) modes.",
            specialCases = listOf("C = 90° reduces to c² = a² + b²"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "trig_triangle_sas_area",
            name = "Triangle Area (SAS Trig Formula)",
            expression = "A = (1 / 2) · a · b · sin(C)",
            plainTextExpression = "A = 0.5 * a * b * sin(C)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("sine area formula", "SAS triangle area"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("A", "Area of the triangle", id = "area_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.OUTPUT, unit = "m²", dimension = UnitDimension.AREA),
                VariableDefinition("a", "Length of first adjacent side", id = "side_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("b", "Length of second adjacent side", id = "side_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, unit = "m", dimension = UnitDimension.LENGTH),
                VariableDefinition("C", "Included angle between sides a and b (0° < C < 180°)", id = "angle_C", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Finds the area of any triangle from two side lengths and the angle between them without needing a perpendicular height.",
            units = "Area (m², cm², ft²)",
            conditions = listOf("a > 0, b > 0", "0° < C < 180° (0 < C < π rad)"),
            displayOrder = 6
        ),
        FormulaEntry(
            id = "trig_sine_sum",
            name = "Sine Angle Addition",
            expression = "sin(α + β) = sin(α)cos(β) + cos(α)sin(β)",
            plainTextExpression = "sin(a + b) = sin(a)*cos(b) + cos(a)*sin(b)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("sine sum formula", "compound angle sine"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("α", "First angle", id = "angle_alpha", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("β", "Second angle", id = "angle_beta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Expands the sine of a sum of two angles. For sin(α - β), change the plus sign to minus.",
            specialCases = listOf("sin(α - β) = sin(α)cos(β) - cos(α)sin(β)"),
            displayOrder = 7
        ),
        FormulaEntry(
            id = "trig_cos_sum",
            name = "Cosine Angle Addition",
            expression = "cos(α + β) = cos(α)cos(β) - sin(α)sin(β)",
            plainTextExpression = "cos(a + b) = cos(a)*cos(b) - sin(a)*sin(b)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("cosine sum formula", "compound angle cosine"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("α", "First angle", id = "angle_alpha", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("β", "Second angle", id = "angle_beta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Expands the cosine of a sum of two angles. Notice the sign reversal: for cos(α - β), change the minus sign to plus.",
            specialCases = listOf("cos(α - β) = cos(α)cos(β) + sin(α)sin(β)"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "trig_tan_sum",
            name = "Tangent Angle Addition",
            expression = "tan(α + β) = (tan(α) + tan(β)) / (1 - tan(α)tan(β))",
            plainTextExpression = "tan(a + b) = (tan(a) + tan(b)) / (1 - tan(a)*tan(b))",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("tangent sum formula", "compound angle tangent"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("α", "First angle (cos(α) ≠ 0)", id = "angle_alpha", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("β", "Second angle (cos(β) ≠ 0)", id = "angle_beta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("tan(α + β)", "Evaluated tangent of angle sum", id = "tan_sum_out", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Expands the tangent of a sum of two angles. Guards odd multiples of 90° (π/2) and tan(α)tan(β) = 1 singularities in both DEG and RAD modes.",
            conditions = listOf("cos(α) ≠ 0, cos(β) ≠ 0", "1 - tan(α)tan(β) ≠ 0"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "trig_double_sin",
            name = "Double-Angle Sine",
            expression = "sin(2θ) = 2 · sin(θ) · cos(θ)",
            plainTextExpression = "sin(2*theta) = 2*sin(theta)*cos(theta)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("sin 2x identity"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE),
                VariableDefinition("sin(2θ)", "Value of sin(2θ)", id = "sin_2theta_out", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Special case of sine angle addition with α = β = θ. Widely used to simplify integrals and trigonometric equations.",
            displayOrder = 10
        ),
        FormulaEntry(
            id = "trig_double_cos",
            name = "Double-Angle Cosine",
            expression = "cos(2θ) = cos²(θ) - sin²(θ)",
            plainTextExpression = "cos(2*theta) = cos(theta)^2 - sin(theta)^2",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("cos 2x identity", "power reducing cosine"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians", id = "angle_theta", type = VariableDataType.ANGLE, role = VariableRole.INPUT, dimension = UnitDimension.ANGLE)
            ),
            explanation = "Equivalent forms include 2cos²(θ) - 1 and 1 - 2sin²(θ).",
            specialCases = listOf("cos(2θ) = 2cos²(θ) - 1", "cos(2θ) = 1 - 2sin²(θ)"),
            displayOrder = 11
        ),
        FormulaEntry(
            id = "trig_deg_rad",
            name = "Degrees–Radians Conversion",
            expression = "θ_rad = θ_deg × (π / 180),  θ_deg = θ_rad × (180 / π)",
            plainTextExpression = "θ_rad = θ_deg * (pi / 180), θ_deg = θ_rad * (180 / pi)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("angle conversion", "deg to rad", "rad to deg"),
            readiness = CalculationReadiness.NUMERIC_SPECIAL,
            constants = listOf(piConstant),
            variables = listOf(
                VariableDefinition("θ_rad", "Angle measure in radians", id = "theta_rad", type = VariableDataType.ANGLE, role = VariableRole.OUTPUT, unit = "rad", dimension = UnitDimension.ANGLE),
                VariableDefinition("θ_deg", "Angle measure in degrees", id = "theta_deg", type = VariableDataType.ANGLE, role = VariableRole.INPUT, unit = "°", dimension = UnitDimension.ANGLE)
            ),
            explanation = "Converts angles between degrees and radians using the exact equivalence 180° = π radians.",
            units = "Degrees (°) ↔ Radians (rad)",
            displayOrder = 12
        ),

        // ==================== COORDINATE GEOMETRY (11: 6 T3, 5 T4) ====================
        FormulaEntry(
            id = "coord_distance",
            name = "Euclidean Distance Formula",
            expression = "d = √((x₂ - x₁)² + (y₂ - y₁)²)",
            plainTextExpression = "d = sqrt((x2 - x1)^2 + (y2 - y1)^2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("distance between two points", "2D distance"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("x₁", "x-coordinate of first point", id = "x1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₁", "y-coordinate of first point", id = "y1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x₂", "x-coordinate of second point", id = "x2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₂", "y-coordinate of second point", id = "y2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "Straight-line distance between the points", id = "dist_d", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Calculates the distance between two points on the 2D Cartesian plane using overflow-safe hypot.",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "coord_distance_3d",
            name = "3D Euclidean Distance",
            expression = "d = √((x₂ - x₁)² + (y₂ - y₁)² + (z₂ - z₁)²)",
            plainTextExpression = "d = sqrt((x2 - x1)^2 + (y2 - y1)^2 + (z2 - z1)^2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("distance in 3D space"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("x₁", "x-coordinate of first point", id = "x1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₁", "y-coordinate of first point", id = "y1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("z₁", "z-coordinate of first point", id = "z1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x₂", "x-coordinate of second point", id = "x2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₂", "y-coordinate of second point", id = "y2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("z₂", "z-coordinate of second point", id = "z2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("d", "Straight-line Euclidean distance", id = "dist_d", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Extends the 2D distance formula to three-dimensional Cartesian space using scaled overflow-safe norms.",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "coord_midpoint",
            name = "Midpoint Formula",
            expression = "M = ((x₁ + x₂) / 2, (y₁ + y₂) / 2)",
            plainTextExpression = "M = ((x1 + x2)/2, (y1 + y2)/2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("segment center point"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("x₁", "x-coordinate of first endpoint", id = "x1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₁", "y-coordinate of first endpoint", id = "y1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x₂", "x-coordinate of second endpoint", id = "x2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₂", "y-coordinate of second endpoint", id = "y2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("M", "Midpoint coordinates (x_m, y_m)", id = "midpoint_m", type = VariableDataType.COORDINATE_POINT, role = VariableRole.OUTPUT)
            ),
            explanation = "Finds the exact center point halfway between two points on a coordinate plane.",
            displayOrder = 3
        ),
        FormulaEntry(
            id = "coord_section",
            name = "Section Formula (Internal Division)",
            expression = "P = ((m·x₂ + n·x₁) / (m + n), (m·y₂ + n·y₁) / (m + n))",
            plainTextExpression = "P = ((m*x2 + n*x1)/(m + n), (m*y2 + n*y1)/(m + n))",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("ratio division formula", "internal section formula"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("x₁", "x-coordinate of first endpoint", id = "x1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₁", "y-coordinate of first endpoint", id = "y1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x₂", "x-coordinate of second endpoint", id = "x2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₂", "y-coordinate of second endpoint", id = "y2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("m", "First ratio term (m > 0 for internal division)", id = "ratio_m", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "m > 0 (internal)"),
                VariableDefinition("n", "Second ratio term (n > 0 for internal division)", id = "ratio_n", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "n > 0 (internal)"),
                VariableDefinition("P", "Point dividing the segment in ratio m : n", id = "point_p", type = VariableDataType.COORDINATE_POINT, role = VariableRole.OUTPUT)
            ),
            explanation = "Finds the point on the line segment between two points that divides it internally in ratio m : n (m, n > 0). Setting m = n gives the midpoint formula.",
            conditions = listOf("m > 0 and n > 0 for internal division", "m + n ≠ 0 for general external division"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "coord_slope",
            name = "Slope of a Line",
            expression = "m = (y₂ - y₁) / (x₂ - x₁),  x₂ ≠ x₁",
            plainTextExpression = "m = (y2 - y1) / (x2 - x1), x2 != x1",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("gradient formula", "rise over run"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("m", "Slope (rate of vertical change per unit horizontal change)", id = "slope_m", type = VariableDataType.REAL, role = VariableRole.OUTPUT),
                VariableDefinition("x₁", "x-coordinate of first point", id = "x1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₁", "y-coordinate of first point", id = "y1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x₂", "x-coordinate of second point (x₂ ≠ x₁)", id = "x2", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₂", "y-coordinate of second point", id = "y2", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Measures steepness and direction of a non-vertical line. Vertical lines have undefined slope.",
            conditions = listOf("x₂ ≠ x₁"),
            displayOrder = 5
        ),
        FormulaEntry(
            id = "coord_slope_intercept",
            name = "Slope-Intercept Line Equation",
            expression = "y = m · x + b",
            plainTextExpression = "y = m*x + b",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("y = mx + b", "y = mx + c", "linear equation form"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("m", "Slope of the line", id = "slope_m", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("b", "y-intercept where the line crosses x = 0", id = "intercept_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x", "Horizontal coordinate", id = "coord_x", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y", "Vertical coordinate", id = "coord_y", type = VariableDataType.REAL, role = VariableRole.OUTPUT)
            ),
            explanation = "Expresses a non-vertical line directly in terms of its slope m and vertical intercept b. Distinct from point-slope form, which uses an arbitrary point (x₁, y₁).",
            displayOrder = 6
        ),
        FormulaEntry(
            id = "coord_point_slope",
            name = "Point-Slope Line Equation",
            expression = "y - y₁ = m · (x - x₁)",
            plainTextExpression = "y - y1 = m * (x - x1)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("line through a point"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("m", "Slope of the line", id = "slope_m", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("x₁", "x-coordinate of known point", id = "x1", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₁", "y-coordinate of known point", id = "y1", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Defines a line directly from its slope and a single point it passes through.",
            displayOrder = 7
        ),
        FormulaEntry(
            id = "coord_point_line_dist",
            name = "Perpendicular Distance (Point to Line)",
            expression = "d = |A·x₀ + B·y₀ + C| / √(A² + B²)",
            plainTextExpression = "d = abs(A*x0 + B*y0 + C) / sqrt(A^2 + B^2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("distance from point to line"),
            readiness = CalculationReadiness.STRUCTURED_INPUT,
            variables = listOf(
                VariableDefinition("d", "Shortest perpendicular distance", id = "dist_d", type = VariableDataType.NON_NEGATIVE_REAL, role = VariableRole.OUTPUT),
                VariableDefinition("x₀", "x-coordinate of the point", id = "x0", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("y₀", "y-coordinate of the point", id = "y0", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("A", "x-coefficient of Ax + By + C = 0", id = "line_a", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("B", "y-coefficient of Ax + By + C = 0", id = "line_b", type = VariableDataType.REAL, role = VariableRole.INPUT),
                VariableDefinition("C", "Constant term of Ax + By + C = 0", id = "line_c", type = VariableDataType.REAL, role = VariableRole.INPUT)
            ),
            explanation = "Finds the shortest distance between a point and a line written in general standard form Ax + By + C = 0.",
            conditions = listOf("A² + B² > 0"),
            displayOrder = 8
        ),
        FormulaEntry(
            id = "coord_circle_eq",
            name = "Standard Equation of a Circle",
            expression = "(x - h)² + (y - k)² = r²",
            plainTextExpression = "(x - h)^2 + (y - k)^2 = r^2",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("circle equation", "center-radius form"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("(h, k)", "Coordinates of the circle's center", id = "center_hk", type = VariableDataType.COORDINATE_POINT, role = VariableRole.INPUT),
                VariableDefinition("r", "Radius of the circle (r > 0)", id = "radius_r", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "r > 0")
            ),
            explanation = "Describes all points (x, y) located at distance r from center (h, k).",
            conditions = listOf("r > 0"),
            displayOrder = 9
        ),
        FormulaEntry(
            id = "coord_ellipse_eq",
            name = "Standard Equation of an Ellipse",
            expression = "(x - h)² / a² + (y - k)² / b² = 1",
            plainTextExpression = "(x - h)^2 / a^2 + (y - k)^2 / b^2 = 1",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("ellipse conic equation"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("(h, k)", "Center of the ellipse", id = "center_hk", type = VariableDataType.COORDINATE_POINT, role = VariableRole.INPUT),
                VariableDefinition("a", "Horizontal semi-axis length (a > 0)", id = "semi_a", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "a > 0"),
                VariableDefinition("b", "Vertical semi-axis length (b > 0)", id = "semi_b", type = VariableDataType.POSITIVE_REAL, role = VariableRole.INPUT, restriction = "b > 0")
            ),
            explanation = "Represents an axis-aligned ellipse centered at (h, k). When a = b = r, it reduces to a circle of radius r.",
            conditions = listOf("a > 0", "b > 0"),
            displayOrder = 10
        ),
        FormulaEntry(
            id = "coord_parabola_vertex",
            name = "Vertex Form of a Parabola",
            expression = "y = a · (x - h)² + k",
            plainTextExpression = "y = a * (x - h)^2 + k",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("parabola equation", "completed square parabola"),
            readiness = CalculationReadiness.REFERENCE_ONLY,
            variables = listOf(
                VariableDefinition("(h, k)", "Coordinates of the vertex (turning point)", id = "vertex_hk", type = VariableDataType.COORDINATE_POINT, role = VariableRole.INPUT),
                VariableDefinition("a", "Opening direction and vertical stretch (a ≠ 0)", id = "coeff_a", type = VariableDataType.REAL, role = VariableRole.INPUT, restriction = "a ≠ 0")
            ),
            explanation = "Displays a vertical parabola's vertex directly. Opens upward if a > 0 and downward if a < 0; axis of symmetry is x = h.",
            conditions = listOf("a ≠ 0"),
            displayOrder = 11
        )
    )
}
