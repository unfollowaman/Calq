package com.example.data.catalog

import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
import com.example.data.VariableDataType
import com.example.data.VariableDefinition

/**
 * Verified formulas for Geometry, Mensuration, Trigonometry, and Coordinate Geometry.
 * All original stable IDs (`geo_*`, `trig_*`, `coord_*`) are preserved verbatim.
 */
internal object GeometryAndTrigFormulas {

    val entries: List<FormulaEntry> = listOf(
        // ==================== GEOMETRY (13) ====================
        FormulaEntry(
            id = "geo_pythagorean",
            name = "Pythagorean Theorem",
            expression = "a² + b² = c²",
            plainTextExpression = "a^2 + b^2 = c^2",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("Pythagoras theorem", "right triangle hypotenuse"),
            variables = listOf(
                VariableDefinition("a, b", "Lengths of the two legs of a right triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("c", "Length of the hypotenuse opposite the 90° angle", type = VariableDataType.POSITIVE_REAL)
            ),
            explanation = "Relates the side lengths of any right-angled triangle in Euclidean geometry.",
            units = "Length (m, cm, in, etc.)",
            conditions = listOf("Right triangle with 90° angle between sides a and b"),
            displayOrder = 1
        ),
        FormulaEntry(
            id = "geo_triangle_area",
            name = "Area of a Triangle (Base–Height)",
            expression = "A = (1 / 2) · b · h",
            plainTextExpression = "A = 0.5 * b * h",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("triangle area", "half base times height"),
            variables = listOf(
                VariableDefinition("A", "Area of the triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("b", "Length of the chosen base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular height to base b", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("a, b, c", "Lengths of the three sides of the triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("s", "Semi-perimeter of the triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("A", "Area of the triangle", type = VariableDataType.POSITIVE_REAL)
            ),
            explanation = "Computes the area of any triangle knowing only its three side lengths without requiring a height.",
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
            variables = listOf(
                VariableDefinition("A", "Area of the equilateral triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("a", "Length of each equal side", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("A", "Interior area of the rectangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("P", "Total perimeter around the boundary", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("l, w", "Length and width of the rectangle", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("A", "Area of the parallelogram", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("b", "Length of the base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular height between parallel bases", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("A", "Area of the trapezoid", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("a, b", "Lengths of the two parallel bases", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular distance between the parallel bases", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("A", "Area of the rhombus", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("d₁, d₂", "Lengths of the two perpendicular diagonals", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("A", "Area enclosed by the circle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circle", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("C", "Perimeter (circumference) of the circle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circle (diameter d = 2r)", type = VariableDataType.POSITIVE_REAL)
            ),
            explanation = "Gives the distance around the boundary of a circle.",
            units = "Length (m, cm, in)",
            displayOrder = 10
        ),
        FormulaEntry(
            id = "geo_sector_area",
            name = "Area of a Circular Sector",
            expression = "A = (θ / 360°) · π · r²  =  (1 / 2) · r² · θ_rad",
            plainTextExpression = "A = (theta_deg / 360) * pi * r^2 = 0.5 * r^2 * theta_rad",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("sector area", "pie slice area"),
            variables = listOf(
                VariableDefinition("A", "Area of the circular sector", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("θ", "Central angle in degrees", type = VariableDataType.ANGLE, unit = "°"),
                VariableDefinition("θ_rad", "Central angle in radians", type = VariableDataType.ANGLE, unit = "rad")
            ),
            explanation = "Calculates the area of a slice of a circle bounded by two radii and an arc, shown in both degree and radian forms.",
            units = "Area (m², cm², ft²)",
            displayOrder = 11
        ),
        FormulaEntry(
            id = "geo_arc_length",
            name = "Arc Length of a Circle",
            expression = "L = r · θ_rad  =  (θ / 360°) · 2 · π · r",
            plainTextExpression = "L = r * theta_rad = (theta_deg / 360) * 2 * pi * r",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("circular arc length"),
            variables = listOf(
                VariableDefinition("L", "Curved length of the circular arc", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("θ_rad", "Central angle in radians", type = VariableDataType.ANGLE, unit = "rad"),
                VariableDefinition("θ", "Central angle in degrees", type = VariableDataType.ANGLE, unit = "°")
            ),
            explanation = "Measures the distance along the circumference subtended by central angle θ.",
            units = "Length (m, cm, in)",
            displayOrder = 12
        ),
        FormulaEntry(
            id = "geo_polygon_angles",
            name = "Sum of Interior Angles (Polygon)",
            expression = "S = (n - 2) × 180°",
            plainTextExpression = "S = (n - 2) * 180 deg",
            category = FormulaCategory.GEOMETRY,
            aliases = listOf("polygon angle sum", "interior angle total"),
            variables = listOf(
                VariableDefinition("S", "Sum of all interior angles", type = VariableDataType.ANGLE, unit = "°"),
                VariableDefinition("n", "Number of sides (n ≥ 3)", type = VariableDataType.POSITIVE_INTEGER, restriction = "n ≥ 3")
            ),
            explanation = "Gives the total interior angle measure of any simple n-sided polygon. For a regular polygon, each interior angle equals S / n.",
            units = "Degrees (°)",
            conditions = listOf("n ≥ 3, integer"),
            displayOrder = 13
        ),

        // ==================== MENSURATION (11) ====================
        FormulaEntry(
            id = "men_cube_volume_sa",
            name = "Cube Volume & Surface Area",
            expression = "V = a³,  SA = 6 · a²",
            plainTextExpression = "V = a^3, SA = 6 * a^2",
            category = FormulaCategory.MENSURATION,
            aliases = listOf("cube volume", "cube surface area"),
            variables = listOf(
                VariableDefinition("V", "Volume enclosed by the cube", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("SA", "Total surface area across all 6 faces", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("a", "Length of one edge", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the cuboid", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("SA", "Total surface area of the 6 faces", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("l, w, h", "Length, width, and height", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the right circular cylinder", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circular base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Height of the cylinder", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("SA", "Total surface area including both circular bases", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circular base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Height of the cylinder", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the cone", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circular base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular height from base to apex", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("SA", "Total surface area of the closed cone", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the circular base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("l", "Slant height along the side", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular height", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the sphere", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the sphere", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("SA", "Outer surface area of the sphere", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the sphere", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the solid hemisphere", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("TSA", "Total surface area including the flat circular base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the hemisphere", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the pyramid", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("B", "Area of the polygonal base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular height from base to apex", type = VariableDataType.POSITIVE_REAL)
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
            variables = listOf(
                VariableDefinition("V", "Volume of the frustum", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("h", "Perpendicular height between circular faces", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("R", "Radius of the larger base", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("r", "Radius of the smaller base", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Calculates the volume of a cone with its top sliced parallel to the base. Reduces to a cone when r = 0 and a cylinder when R = r.",
            units = "Volume (m³, cm³, L)",
            specialCases = listOf("r = 0 gives cone volume", "R = r gives cylinder volume"),
            displayOrder = 11
        ),

        // ==================== TRIGONOMETRY (12) ====================
        FormulaEntry(
            id = "trig_pythagorean_id",
            name = "Pythagorean Identity",
            expression = "sin²(θ) + cos²(θ) = 1",
            plainTextExpression = "sin(theta)^2 + cos(theta)^2 = 1",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("fundamental trig identity", "sine squared plus cosine squared"),
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians", type = VariableDataType.ANGLE)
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
            variables = listOf(
                VariableDefinition("θ", "Angle where cos(θ) ≠ 0", type = VariableDataType.ANGLE, restriction = "cos(θ) ≠ 0")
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
            variables = listOf(
                VariableDefinition("θ", "Angle where sin(θ) ≠ 0", type = VariableDataType.ANGLE, restriction = "sin(θ) ≠ 0")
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
            variables = listOf(
                VariableDefinition("a, b, c", "Side lengths of a triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("A, B, C", "Angles opposite sides a, b, and c respectively", type = VariableDataType.ANGLE)
            ),
            explanation = "Relates the sides and opposite angles of any triangle; useful for AAS, ASA, and SSA triangle solving.",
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
            variables = listOf(
                VariableDefinition("a, b, c", "Side lengths of a triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("C", "Angle opposite side c", type = VariableDataType.ANGLE)
            ),
            explanation = "Generalizes the Pythagorean theorem to non-right triangles; useful for SAS and SSS triangle solving.",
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
            variables = listOf(
                VariableDefinition("A", "Area of the triangle", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("a, b", "Lengths of two adjacent sides", type = VariableDataType.POSITIVE_REAL),
                VariableDefinition("C", "Included angle between sides a and b", type = VariableDataType.ANGLE)
            ),
            explanation = "Finds the area of any triangle from two side lengths and the angle between them without needing a perpendicular height.",
            units = "Area (m², cm², ft²)",
            displayOrder = 6
        ),
        FormulaEntry(
            id = "trig_sine_sum",
            name = "Sine Angle Addition",
            expression = "sin(α + β) = sin(α)cos(β) + cos(α)sin(β)",
            plainTextExpression = "sin(a + b) = sin(a)*cos(b) + cos(a)*sin(b)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("sine sum formula", "compound angle sine"),
            variables = listOf(
                VariableDefinition("α, β", "Angles in degrees or radians", type = VariableDataType.ANGLE)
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
            variables = listOf(
                VariableDefinition("α, β", "Angles in degrees or radians", type = VariableDataType.ANGLE)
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
            variables = listOf(
                VariableDefinition("α, β", "Angles where tan is defined and tan(α)tan(β) ≠ 1", type = VariableDataType.ANGLE)
            ),
            explanation = "Expands the tangent of a sum of two angles. For tan(α - β), invert both the numerator and denominator signs.",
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
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians", type = VariableDataType.ANGLE)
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
            variables = listOf(
                VariableDefinition("θ", "Angle in degrees or radians", type = VariableDataType.ANGLE)
            ),
            explanation = "Equivalent forms include 2cos²(θ) - 1 and 1 - 2sin²(θ).",
            specialCases = listOf("cos(2θ) = 2cos²(θ) - 1", "cos(2θ) = 1 - 2sin²(θ)"),
            displayOrder = 11
        ),
        FormulaEntry(
            id = "trig_deg_rad",
            name = "Degrees–Radians Conversion",
            expression = "θ_rad = θ_deg × (π / 180),  θ_deg = θ_rad × (180 / π)",
            plainTextExpression = "rad = deg * (pi / 180), deg = rad * (180 / pi)",
            category = FormulaCategory.TRIGONOMETRY,
            aliases = listOf("angle conversion", "deg to rad", "rad to deg"),
            variables = listOf(
                VariableDefinition("θ_rad", "Angle measure in radians", type = VariableDataType.ANGLE, unit = "rad"),
                VariableDefinition("θ_deg", "Angle measure in degrees", type = VariableDataType.ANGLE, unit = "°")
            ),
            explanation = "Converts angles between degrees and radians using the exact equivalence 180° = π radians.",
            units = "Degrees (°) ↔ Radians (rad)",
            displayOrder = 12
        ),

        // ==================== COORDINATE GEOMETRY (11) ====================
        FormulaEntry(
            id = "coord_distance",
            name = "Euclidean Distance Formula",
            expression = "d = √((x₂ - x₁)² + (y₂ - y₁)²)",
            plainTextExpression = "d = sqrt((x2 - x1)^2 + (y2 - y1)^2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("distance between two points", "2D distance"),
            variables = listOf(
                VariableDefinition("(x₁, y₁)", "Coordinates of the first point", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("(x₂, y₂)", "Coordinates of the second point", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("d", "Straight-line distance between the points", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Calculates the distance between two points on the 2D Cartesian plane.",
            displayOrder = 1
        ),
        FormulaEntry(
            id = "coord_distance_3d",
            name = "3D Euclidean Distance",
            expression = "d = √((x₂ - x₁)² + (y₂ - y₁)² + (z₂ - z₁)²)",
            plainTextExpression = "d = sqrt((x2 - x1)^2 + (y2 - y1)^2 + (z2 - z1)^2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("distance in 3D space"),
            variables = listOf(
                VariableDefinition("(x₁, y₁, z₁)", "Coordinates of the first point in 3D", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("(x₂, y₂, z₂)", "Coordinates of the second point in 3D", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("d", "Straight-line Euclidean distance", type = VariableDataType.NON_NEGATIVE_REAL)
            ),
            explanation = "Extends the 2D distance formula to three-dimensional Cartesian space by adding the squared z-coordinate difference.",
            displayOrder = 2
        ),
        FormulaEntry(
            id = "coord_midpoint",
            name = "Midpoint Formula",
            expression = "M = ((x₁ + x₂) / 2, (y₁ + y₂) / 2)",
            plainTextExpression = "M = ((x1 + x2)/2, (y1 + y2)/2)",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("segment center point"),
            variables = listOf(
                VariableDefinition("(x₁, y₁), (x₂, y₂)", "Endpoints of the line segment", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("M", "Midpoint coordinates", type = VariableDataType.COORDINATE_POINT)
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
            variables = listOf(
                VariableDefinition("(x₁, y₁), (x₂, y₂)", "Endpoints of the segment", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("m : n", "Internal division ratio (m + n ≠ 0)", type = VariableDataType.POSITIVE_REAL, restriction = "m + n ≠ 0"),
                VariableDefinition("P", "Point dividing the segment in ratio m : n", type = VariableDataType.COORDINATE_POINT)
            ),
            explanation = "Finds the point on the line segment between two points that divides it internally in ratio m : n. Setting m = n gives the midpoint formula.",
            conditions = listOf("m + n ≠ 0"),
            displayOrder = 4
        ),
        FormulaEntry(
            id = "coord_slope",
            name = "Slope of a Line",
            expression = "m = (y₂ - y₁) / (x₂ - x₁),  x₂ ≠ x₁",
            plainTextExpression = "m = (y2 - y1) / (x2 - x1), x2 != x1",
            category = FormulaCategory.COORDINATE_GEOMETRY,
            aliases = listOf("gradient formula", "rise over run"),
            variables = listOf(
                VariableDefinition("m", "Slope (rate of vertical change per unit horizontal change)", type = VariableDataType.REAL),
                VariableDefinition("(x₁, y₁), (x₂, y₂)", "Two distinct points on the line", type = VariableDataType.COORDINATE_POINT)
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
            variables = listOf(
                VariableDefinition("m", "Slope of the line", type = VariableDataType.REAL),
                VariableDefinition("b", "y-intercept where the line crosses x = 0", type = VariableDataType.REAL),
                VariableDefinition("x, y", "Coordinates of any point on the line", type = VariableDataType.REAL)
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
            variables = listOf(
                VariableDefinition("m", "Slope of the line", type = VariableDataType.REAL),
                VariableDefinition("(x₁, y₁)", "Known point on the line", type = VariableDataType.COORDINATE_POINT)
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
            variables = listOf(
                VariableDefinition("d", "Shortest perpendicular distance", type = VariableDataType.NON_NEGATIVE_REAL),
                VariableDefinition("(x₀, y₀)", "Coordinates of the point", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("A, B, C", "Coefficients of the line Ax + By + C = 0", type = VariableDataType.REAL)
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
            variables = listOf(
                VariableDefinition("(h, k)", "Coordinates of the circle's center", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("r", "Radius of the circle (r > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "r > 0")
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
            variables = listOf(
                VariableDefinition("(h, k)", "Center of the ellipse", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("a", "Horizontal semi-axis length (a > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "a > 0"),
                VariableDefinition("b", "Vertical semi-axis length (b > 0)", type = VariableDataType.POSITIVE_REAL, restriction = "b > 0")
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
            variables = listOf(
                VariableDefinition("(h, k)", "Coordinates of the vertex (turning point)", type = VariableDataType.COORDINATE_POINT),
                VariableDefinition("a", "Opening direction and vertical stretch (a ≠ 0)", type = VariableDataType.REAL, restriction = "a ≠ 0")
            ),
            explanation = "Displays a vertical parabola's vertex directly. Opens upward if a > 0 and downward if a < 0; axis of symmetry is x = h.",
            conditions = listOf("a ≠ 0"),
            displayOrder = 11
        )
    )
}
