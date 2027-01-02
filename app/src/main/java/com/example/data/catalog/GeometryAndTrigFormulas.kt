package com.example.data.catalog

/**
 * Verified formulas for Geometry, Mensuration, Trigonometry, and Coordinate Geometry.
 * All original stable IDs (`geo_*`, `trig_*`, `coord_*`) are preserved verbatim.
 */
internal object GeometryAndTrigFormulas {

    val entries: List<FormulaEntry> = buildList {
        addAll(categoryFormulas(FormulaCategory.GEOMETRY) {
            formula(
                id = "geo_pythagorean",
                name = "Pythagorean Theorem",
                expression = "a² + b² = c²",
                plain = "a^2 + b^2 = c^2",
                readiness = SPECIAL,
                aliases = listOf("Pythagoras theorem", "right triangle hypotenuse"),
                units = "Length (m, cm, in, etc.)",
                conditions = listOf("Right triangle with 90° angle between sides a and b", "When solving for a leg, c must be strictly greater than the known leg"),
                explanation = "Relates the side lengths of any right-angled triangle in Euclidean geometry. Switch modes to solve for hypotenuse c or either leg (requiring c > other leg)."
            ) {
                inp("a", "Length of leg a", "leg_a", type = POS, unit = "m", dim = LEN)
                inp("b", "Length of leg b", "leg_b", type = POS, unit = "m", dim = LEN)
                out("c", "Length of the hypotenuse opposite the 90° angle", "hyp_c", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_triangle_area",
                name = "Area of a Triangle (Base–Height)",
                expression = "A = (1 / 2) · b · h",
                plain = "A = 0.5 * b * h",
                readiness = DIRECT,
                aliases = listOf("triangle area", "half base times height"),
                units = "Area (m², cm², ft²)",
                explanation = "Calculates triangle area when the base and its corresponding perpendicular altitude are known. Use Heron's formula when only the three side lengths are given."
            ) {
                out("A", "Area of the triangle", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("b", "Length of the chosen base", "base_b", type = POS, unit = "m", dim = LEN)
                inp("h", "Perpendicular height to base b", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_heron",
                name = "Heron's Triangle Area",
                expression = "A = √(s(s - a)(s - b)(s - c)),  s = (a + b + c) / 2",
                plain = "A = sqrt(s*(s-a)*(s-b)*(s-c)), s = (a+b+c)/2",
                readiness = SPECIAL,
                aliases = listOf("Hero's formula", "triangle area from three sides"),
                units = "Area (m², cm²)",
                conditions = listOf("Triangle inequality holds: a + b > c, b + c > a, a + c > b"),
                explanation = "Computes the area of any triangle knowing only its three side lengths without requiring a height. Uses Kahan's sorted formula for stability on thin triangles."
            ) {
                inp("a", "Length of side a", "side_a", type = POS, unit = "m", dim = LEN)
                inp("b", "Length of side b", "side_b", type = POS, unit = "m", dim = LEN)
                inp("c", "Length of side c", "side_c", type = POS, unit = "m", dim = LEN)
                mid("s", "Semi-perimeter (a + b + c) / 2", "semi_s", type = POS, unit = "m", dim = LEN)
                out("A", "Area of the triangle", "area_a", type = POS, unit = "m²", dim = AREA)
            }
            formula(
                id = "geo_equilateral_area",
                name = "Area of an Equilateral Triangle",
                expression = "A = (√3 / 4) · a²",
                plain = "A = (sqrt(3) / 4) * a^2",
                readiness = DIRECT,
                aliases = listOf("equilateral triangle area"),
                units = "Area (m², cm², ft²)",
                explanation = "Specialized formula for a triangle with all three sides equal and all interior angles equal to 60°. Its height is h = (√3 / 2) · a."
            ) {
                out("A", "Area of the equilateral triangle", "area_A", type = POS, unit = "m²", dim = AREA)
                inp("a", "Length of each equal side", "side_a", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_rectangle_area",
                name = "Area & Perimeter of a Rectangle",
                expression = "A = l · w,  P = 2 · (l + w)",
                plain = "A = l * w, P = 2 * (l + w)",
                readiness = SPECIAL,
                aliases = listOf("rectangle area", "rectangle perimeter"),
                units = "Area (m², cm²), Length (m, cm)",
                explanation = "Computes enclosed area and boundary distance for a rectangle. For a square with side s, set l = w = s."
            ) {
                out("A", "Interior area of the rectangle", "area_a", type = POS, unit = "m²", dim = AREA)
                out("P", "Total perimeter around the boundary", "perim_p", type = POS, unit = "m", dim = LEN)
                inp("l", "Length of the rectangle", "length_l", type = POS, unit = "m", dim = LEN)
                inp("w", "Width of the rectangle", "width_w", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_parallelogram_area",
                name = "Area of a Parallelogram",
                expression = "A = b · h",
                plain = "A = b * h",
                readiness = DIRECT,
                aliases = listOf("parallelogram area"),
                units = "Area (m², cm², ft²)",
                explanation = "Multiplies the base length by the perpendicular altitude (not the slanted side length)."
            ) {
                out("A", "Area of the parallelogram", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("b", "Length of the base", "base_b", type = POS, unit = "m", dim = LEN)
                inp("h", "Perpendicular height between parallel bases", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_trapezoid_area",
                name = "Area of a Trapezoid",
                expression = "A = ((a + b) / 2) · h",
                plain = "A = ((a + b) / 2) * h",
                readiness = DIRECT,
                aliases = listOf("trapezium area", "area of trapezoid"),
                units = "Area (m², cm², ft²)",
                explanation = "Multiplies the average length of the two parallel sides by the perpendicular height between them."
            ) {
                out("A", "Area of the trapezoid", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("a", "Length of first parallel base", "base_a", type = POS, unit = "m", dim = LEN)
                inp("b", "Length of second parallel base", "base_b", type = POS, unit = "m", dim = LEN)
                inp("h", "Perpendicular distance between the parallel bases", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_rhombus_area",
                name = "Area of a Rhombus",
                expression = "A = (d₁ · d₂) / 2",
                plain = "A = (d1 * d2) / 2",
                readiness = DIRECT,
                aliases = listOf("diamond area", "rhombus diagonals"),
                units = "Area (m², cm², ft²)",
                explanation = "Computes the area of any rhombus (or kite) from half the product of its perpendicular diagonals."
            ) {
                out("A", "Area of the rhombus", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("d₁", "Length of first diagonal", "diag_d1", type = POS, unit = "m", dim = LEN)
                inp("d₂", "Length of second diagonal", "diag_d2", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_circle_area",
                name = "Area of a Circle",
                expression = "A = π · r²",
                plain = "A = pi * r^2",
                readiness = DIRECT,
                aliases = listOf("circle area", "pi r squared"),
                units = "Area (m², cm², ft²)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Calculates the interior area of a circle from its radius r."
            ) {
                out("A", "Area enclosed by the circle", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("r", "Radius of the circle", "radius_r", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_circle_circumference",
                name = "Circumference of a Circle",
                expression = "C = 2 · π · r",
                plain = "C = 2 * pi * r",
                readiness = DIRECT,
                aliases = listOf("perimeter of circle", "circle circumference"),
                units = "Length (m, cm, in)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Gives the distance around the boundary of a circle."
            ) {
                out("C", "Perimeter (circumference) of the circle", "circ_c", type = POS, unit = "m", dim = LEN)
                inp("r", "Radius of the circle (diameter d = 2r)", "radius_r", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_sector_area",
                name = "Area of a Circular Sector",
                expression = "A = (θ / 360°) · π · r²  =  (1 / 2) · r² · θ_rad",
                plain = "A = (θ / 360°) * pi * r^2 = 0.5 * r^2 * θ_rad",
                readiness = SPECIAL,
                aliases = listOf("sector area", "pie slice area"),
                units = "Area (m², cm², ft²)",
                conditions = listOf("r > 0", "θ > 0 (≤ 360° / 2π rad for a single circle)"),
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Calculates the area of a slice of a circle bounded by two radii and an arc. Toggle DEG or RAD to supply the central angle in degrees or radians."
            ) {
                out("A", "Area of the circular sector", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("r", "Radius of the circle", "radius_r", type = POS, unit = "m", dim = LEN)
                inp("θ", "Central angle (use DEG/RAD toggle)", "angle_theta", type = ANGLE, dim = ANG, rest = "θ > 0")
            }
            formula(
                id = "geo_arc_length",
                name = "Arc Length of a Circle",
                expression = "L = r · θ_rad  =  (θ / 360°) · 2 · π · r",
                plain = "L = r * θ_rad = (θ / 360°) * 2 * pi * r",
                readiness = SPECIAL,
                aliases = listOf("circular arc length"),
                units = "Length (m, cm, in)",
                conditions = listOf("r > 0", "θ > 0"),
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Measures the distance along the circumference subtended by central angle θ. Toggle DEG or RAD to choose angle units."
            ) {
                out("L", "Curved length of the circular arc", "arc_l", type = POS, unit = "m", dim = LEN)
                inp("r", "Radius of the circle", "radius_r", type = POS, unit = "m", dim = LEN)
                inp("θ", "Central angle (use DEG/RAD toggle)", "angle_theta", type = ANGLE, dim = ANG, rest = "θ > 0")
            }
            formula(
                id = "geo_polygon_angles",
                name = "Sum of Interior Angles (Polygon)",
                expression = "S = (n - 2) × 180°",
                plain = "S = (n - 2) * 180 deg",
                readiness = DIRECT,
                aliases = listOf("polygon angle sum", "interior angle total"),
                units = "Degrees (°)",
                conditions = listOf("n ≥ 3, integer"),
                explanation = "Gives the total interior angle measure of any simple n-sided polygon. For a regular polygon, each interior angle equals S / n."
            ) {
                out("S", "Sum of all interior angles", "sum_s", type = ANGLE, unit = "°", dim = ANG)
                out("Regular ∠", "Each interior angle if polygon is regular (S / n)", "regular_angle", type = ANGLE, unit = "°", dim = ANG)
                inp("n", "Number of sides (n ≥ 3)", "sides_n", type = POS_INT, rest = "n ≥ 3")
            }
        })
        addAll(categoryFormulas(FormulaCategory.MENSURATION) {
            formula(
                id = "men_cube_volume_sa",
                name = "Cube Volume & Surface Area",
                expression = "V = a³,  SA = 6 · a²",
                plain = "V = a^3, SA = 6 * a^2",
                readiness = SPECIAL,
                aliases = listOf("cube volume", "cube surface area"),
                units = "Volume (m³, cm³), Area (m², cm²)",
                explanation = "Calculates the 3D capacity and total outer area of a cube with edge length a. Its space diagonal is d = a · √3."
            ) {
                out("V", "Volume enclosed by the cube", "volume_v", type = POS, unit = "m³", dim = VOL)
                out("SA", "Total surface area across all 6 faces", "surface_sa", type = POS, unit = "m²", dim = AREA)
                inp("a", "Length of one edge", "edge_a", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_cuboid_volume_sa",
                name = "Rectangular Prism (Cuboid)",
                expression = "V = l · w · h,  SA = 2 · (l·w + w·h + h·l)",
                plain = "V = l*w*h, SA = 2*(l*w + w*h + h*l)",
                readiness = SPECIAL,
                aliases = listOf("box volume", "cuboid surface area", "rectangular solid"),
                units = "Volume (m³, cm³), Area (m², cm²)",
                explanation = "Gives the volume and total surface area of a right rectangular box. Its space diagonal is √(l² + w² + h²)."
            ) {
                out("V", "Volume of the cuboid", "volume_v", type = POS, unit = "m³", dim = VOL)
                out("SA", "Total surface area of the 6 faces", "surface_sa", type = POS, unit = "m²", dim = AREA)
                inp("l", "Length of the cuboid", "length_l", type = POS, unit = "m", dim = LEN)
                inp("w", "Width of the cuboid", "width_w", type = POS, unit = "m", dim = LEN)
                inp("h", "Height of the cuboid", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "geo_cylinder_volume",
                name = "Volume of a Cylinder",
                expression = "V = π · r² · h",
                plain = "V = pi * r^2 * h",
                readiness = DIRECT,
                aliases = listOf("cylinder volume", "circular cylinder capacity"),
                units = "Volume (m³, cm³, L)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Multiplies the circular base area πr² by the perpendicular height h."
            ) {
                out("V", "Volume of the right circular cylinder", "volume_v", type = POS, unit = "m³", dim = VOL)
                inp("r", "Radius of the circular base", "radius_r", type = POS, unit = "m", dim = LEN)
                inp("h", "Height of the cylinder", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_cylinder_sa",
                name = "Total Surface Area of a Cylinder",
                expression = "SA = 2 · π · r · (r + h)",
                plain = "SA = 2 * pi * r * (r + h)",
                readiness = DIRECT,
                aliases = listOf("cylinder surface area", "TSA cylinder"),
                units = "Area (m², cm², ft²)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Combines the curved lateral surface area (2πrh) with the areas of the top and bottom circular caps (2πr²)."
            ) {
                out("SA", "Total surface area including both circular bases", "surface_sa", type = POS, unit = "m²", dim = AREA)
                inp("r", "Radius of the circular base", "radius_r", type = POS, unit = "m", dim = LEN)
                inp("h", "Height of the cylinder", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_cone_volume",
                name = "Volume of a Right Circular Cone",
                expression = "V = (1 / 3) · π · r² · h",
                plain = "V = (1/3) * pi * r^2 * h",
                readiness = DIRECT,
                aliases = listOf("cone volume"),
                units = "Volume (m³, cm³, L)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Equals one-third the volume of a cylinder sharing the same base radius and perpendicular height."
            ) {
                out("V", "Volume of the cone", "volume_v", type = POS, unit = "m³", dim = VOL)
                inp("r", "Radius of the circular base", "radius_r", type = POS, unit = "m", dim = LEN)
                inp("h", "Perpendicular height from base to apex", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_cone_sa",
                name = "Total Surface Area of a Cone",
                expression = "SA = π · r · (r + l),  l = √(r² + h²)",
                plain = "SA = pi * r * (r + l), l = sqrt(r^2 + h^2)",
                readiness = SPECIAL,
                aliases = listOf("cone surface area", "slant height cone"),
                units = "Area (m², cm², ft²)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Adds the circular base area (πr²) to the curved lateral surface area (πrl), where slant height l follows from the Pythagorean theorem."
            ) {
                out("SA", "Total surface area of the closed cone", "surface_sa", type = POS, unit = "m²", dim = AREA)
                inp("r", "Radius of the circular base", "radius_r", type = POS, unit = "m", dim = LEN)
                inp("l", "Slant height along the side (l ≥ r when provided directly)", "slant_l", type = POS, unit = "m", dim = LEN, opt = true)
                inp("h", "Perpendicular height (used to derive l)", "height_h", type = POS, unit = "m", dim = LEN, opt = true)
            }
            formula(
                id = "geo_sphere_volume",
                name = "Volume of a Sphere",
                expression = "V = (4 / 3) · π · r³",
                plain = "V = (4/3) * pi * r^3",
                readiness = DIRECT,
                aliases = listOf("sphere volume", "ball volume"),
                units = "Volume (m³, cm³, L)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Determines the three-dimensional space enclosed by a sphere of radius r."
            ) {
                out("V", "Volume of the sphere", "volume_v", type = POS, unit = "m³", dim = VOL)
                inp("r", "Radius of the sphere", "radius_r", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_sphere_sa",
                name = "Surface Area of a Sphere",
                expression = "SA = 4 · π · r²",
                plain = "SA = 4 * pi * r^2",
                readiness = DIRECT,
                aliases = listOf("sphere surface area"),
                units = "Area (m², cm², ft²)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Equals four times the area of a great circle (πr²) with the same radius."
            ) {
                out("SA", "Outer surface area of the sphere", "surface_sa", type = POS, unit = "m²", dim = AREA)
                inp("r", "Radius of the sphere", "radius_r", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_hemisphere_volume_sa",
                name = "Hemisphere Volume & Total Surface Area",
                expression = "V = (2 / 3) · π · r³,  TSA = 3 · π · r²",
                plain = "V = (2/3) * pi * r^3, TSA = 3 * pi * r^2",
                readiness = SPECIAL,
                aliases = listOf("half sphere volume", "hemisphere TSA"),
                units = "Volume (m³, cm³), Area (m², cm²)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Half a sphere has half the volume, while its total surface area adds the flat circular cross-section (πr²) to the curved dome (2πr²)."
            ) {
                out("V", "Volume of the solid hemisphere", "volume_v", type = POS, unit = "m³", dim = VOL)
                out("TSA", "Total surface area including the flat circular base", "surface_tsa", type = POS, unit = "m²", dim = AREA)
                inp("r", "Radius of the hemisphere", "radius_r", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_pyramid_volume",
                name = "Volume of a Pyramid",
                expression = "V = (1 / 3) · B · h",
                plain = "V = (1/3) * B * h",
                readiness = DIRECT,
                aliases = listOf("pyramid volume", "square pyramid volume"),
                units = "Volume (m³, cm³, ft³)",
                explanation = "Applies to any pyramid regardless of base polygon shape—equals one-third the product of base area and perpendicular height."
            ) {
                out("V", "Volume of the pyramid", "volume_v", type = POS, unit = "m³", dim = VOL)
                inp("B", "Area of the polygonal base", "base_area_b", type = POS, unit = "m²", dim = AREA)
                inp("h", "Perpendicular height from base to apex", "height_h", type = POS, unit = "m", dim = LEN)
            }
            formula(
                id = "men_frustum_volume",
                name = "Volume of a Conical Frustum",
                expression = "V = (1 / 3) · π · h · (R² + R·r + r²)",
                plain = "V = (1/3) * pi * h * (R^2 + R*r + r^2)",
                readiness = DIRECT,
                aliases = listOf("truncated cone volume", "bucket volume"),
                units = "Volume (m³, cm³, L)",
                specialCases = listOf("r = 0 gives cone volume", "R = r gives cylinder volume"),
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Calculates the volume of a cone with its top sliced parallel to the base. Reduces to a cone when r = 0 and a cylinder when R = r."
            ) {
                out("V", "Volume of the frustum", "volume_v", type = POS, unit = "m³", dim = VOL)
                inp("h", "Perpendicular height between circular faces", "height_h", type = POS, unit = "m", dim = LEN)
                inp("R", "Radius of the larger base", "radius_R", type = POS, unit = "m", dim = LEN)
                inp("r", "Radius of the smaller base (0 ≤ r ≤ R)", "radius_r", type = NONNEG, unit = "m", dim = LEN)
            }
        })
        addAll(categoryFormulas(FormulaCategory.TRIGONOMETRY) {
            formula(
                id = "trig_pythagorean_id",
                name = "Pythagorean Identity",
                expression = "sin²(θ) + cos²(θ) = 1",
                plain = "sin(theta)^2 + cos(theta)^2 = 1",
                aliases = listOf("fundamental trig identity", "sine squared plus cosine squared"),
                explanation = "Fundamental trigonometric identity derived from the unit circle x² + y² = 1."
            ) {
                inp("θ", "Angle in degrees or radians", "angle_theta", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_tangent_secant_id",
                name = "Tangent & Secant Identity",
                expression = "1 + tan²(θ) = sec²(θ)",
                plain = "1 + tan(theta)^2 = sec(theta)^2",
                aliases = listOf("secant identity", "tan sec Pythagorean"),
                conditions = listOf("cos(θ) ≠ 0"),
                explanation = "Obtained by dividing sin²(θ) + cos²(θ) = 1 through by cos²(θ). Valid wherever tangent and secant are defined."
            ) {
                inp("θ", "Angle where cos(θ) ≠ 0", "angle_theta", type = ANGLE, dim = ANG, rest = "cos(θ) ≠ 0")
            }
            formula(
                id = "trig_cot_cosec_id",
                name = "Cotangent & Cosecant Identity",
                expression = "1 + cot²(θ) = csc²(θ)",
                plain = "1 + cot(theta)^2 = csc(theta)^2",
                aliases = listOf("cosecant identity", "cot csc Pythagorean"),
                conditions = listOf("sin(θ) ≠ 0"),
                explanation = "Obtained by dividing sin²(θ) + cos²(θ) = 1 through by sin²(θ). Valid wherever cotangent and cosecant are defined."
            ) {
                inp("θ", "Angle where sin(θ) ≠ 0", "angle_theta", type = ANGLE, dim = ANG, rest = "sin(θ) ≠ 0")
            }
            formula(
                id = "trig_law_sines",
                name = "Law of Sines",
                expression = "a / sin(A) = b / sin(B) = c / sin(C)",
                plain = "a/sin(A) = b/sin(B) = c/sin(C)",
                readiness = SPECIAL,
                aliases = listOf("sine rule", "sine law"),
                conditions = listOf("A, B, C ∈ (0°, 180°) with A + B + C = 180°"),
                explanation = "Relates the sides and opposite angles of any triangle; useful for AAS, ASA, and ambiguous SSA triangle solving (0, 1, or 2 valid triangles)."
            ) {
                inp("a", "Side opposite angle A", "side_a", type = POS, unit = "m", dim = LEN)
                inp("b", "Side opposite angle B", "side_b", type = POS, unit = "m", dim = LEN)
                out("c", "Side opposite angle C", "side_c", type = POS, unit = "m", dim = LEN)
                inp("A", "Angle opposite side a", "angle_A", type = ANGLE, dim = ANG)
                inp("B", "Angle opposite side b", "angle_B", type = ANGLE, dim = ANG)
                out("C", "Angle opposite side c", "angle_C", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_law_cosines",
                name = "Law of Cosines",
                expression = "c² = a² + b² - 2ab · cos(C)",
                plain = "c^2 = a^2 + b^2 - 2*a*b*cos(C)",
                readiness = SPECIAL,
                aliases = listOf("cosine rule", "cosine law"),
                specialCases = listOf("C = 90° reduces to c² = a² + b²"),
                explanation = "Generalizes the Pythagorean theorem to non-right triangles; supports both SAS (find side c) and SSS (find angle C) modes."
            ) {
                inp("a", "Length of side a", "side_a", type = POS, unit = "m", dim = LEN)
                inp("b", "Length of side b", "side_b", type = POS, unit = "m", dim = LEN)
                out("c", "Length of side c opposite angle C", "side_c", type = POS, unit = "m", dim = LEN)
                inp("C", "Angle opposite side c (0° < C < 180°)", "angle_C", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_triangle_sas_area",
                name = "Triangle Area (SAS Trig Formula)",
                expression = "A = (1 / 2) · a · b · sin(C)",
                plain = "A = 0.5 * a * b * sin(C)",
                readiness = SPECIAL,
                aliases = listOf("sine area formula", "SAS triangle area"),
                units = "Area (m², cm², ft²)",
                conditions = listOf("a > 0, b > 0", "0° < C < 180° (0 < C < π rad)"),
                explanation = "Finds the area of any triangle from two side lengths and the angle between them without needing a perpendicular height."
            ) {
                out("A", "Area of the triangle", "area_a", type = POS, unit = "m²", dim = AREA)
                inp("a", "Length of first adjacent side", "side_a", type = POS, unit = "m", dim = LEN)
                inp("b", "Length of second adjacent side", "side_b", type = POS, unit = "m", dim = LEN)
                inp("C", "Included angle between sides a and b (0° < C < 180°)", "angle_C", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_sine_sum",
                name = "Sine Angle Addition",
                expression = "sin(α + β) = sin(α)cos(β) + cos(α)sin(β)",
                plain = "sin(a + b) = sin(a)*cos(b) + cos(a)*sin(b)",
                aliases = listOf("sine sum formula", "compound angle sine"),
                specialCases = listOf("sin(α - β) = sin(α)cos(β) - cos(α)sin(β)"),
                explanation = "Expands the sine of a sum of two angles. For sin(α - β), change the plus sign to minus."
            ) {
                inp("α", "First angle", "angle_alpha", type = ANGLE, dim = ANG)
                inp("β", "Second angle", "angle_beta", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_cos_sum",
                name = "Cosine Angle Addition",
                expression = "cos(α + β) = cos(α)cos(β) - sin(α)sin(β)",
                plain = "cos(a + b) = cos(a)*cos(b) - sin(a)*sin(b)",
                aliases = listOf("cosine sum formula", "compound angle cosine"),
                specialCases = listOf("cos(α - β) = cos(α)cos(β) + sin(α)sin(β)"),
                explanation = "Expands the cosine of a sum of two angles. Notice the sign reversal: for cos(α - β), change the minus sign to plus."
            ) {
                inp("α", "First angle", "angle_alpha", type = ANGLE, dim = ANG)
                inp("β", "Second angle", "angle_beta", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_tan_sum",
                name = "Tangent Angle Addition",
                expression = "tan(α + β) = (tan(α) + tan(β)) / (1 - tan(α)tan(β))",
                plain = "tan(a + b) = (tan(a) + tan(b)) / (1 - tan(a)*tan(b))",
                readiness = SPECIAL,
                aliases = listOf("tangent sum formula", "compound angle tangent"),
                conditions = listOf("cos(α) ≠ 0, cos(β) ≠ 0", "1 - tan(α)tan(β) ≠ 0"),
                explanation = "Expands the tangent of a sum of two angles. Guards odd multiples of 90° (π/2) and tan(α)tan(β) = 1 singularities in both DEG and RAD modes."
            ) {
                inp("α", "First angle (cos(α) ≠ 0)", "angle_alpha", type = ANGLE, dim = ANG)
                inp("β", "Second angle (cos(β) ≠ 0)", "angle_beta", type = ANGLE, dim = ANG)
                out("tan(α + β)", "Evaluated tangent of angle sum", "tan_sum_out")
            }
            formula(
                id = "trig_double_sin",
                name = "Double-Angle Sine",
                expression = "sin(2θ) = 2 · sin(θ) · cos(θ)",
                plain = "sin(2*theta) = 2*sin(theta)*cos(theta)",
                readiness = SPECIAL,
                aliases = listOf("sin 2x identity"),
                explanation = "Special case of sine angle addition with α = β = θ. Widely used to simplify integrals and trigonometric equations."
            ) {
                inp("θ", "Angle in degrees or radians", "angle_theta", type = ANGLE, dim = ANG)
                out("sin(2θ)", "Value of sin(2θ)", "sin_2theta_out")
            }
            formula(
                id = "trig_double_cos",
                name = "Double-Angle Cosine",
                expression = "cos(2θ) = cos²(θ) - sin²(θ)",
                plain = "cos(2*theta) = cos(theta)^2 - sin(theta)^2",
                aliases = listOf("cos 2x identity", "power reducing cosine"),
                specialCases = listOf("cos(2θ) = 2cos²(θ) - 1", "cos(2θ) = 1 - 2sin²(θ)"),
                explanation = "Equivalent forms include 2cos²(θ) - 1 and 1 - 2sin²(θ)."
            ) {
                inp("θ", "Angle in degrees or radians", "angle_theta", type = ANGLE, dim = ANG)
            }
            formula(
                id = "trig_deg_rad",
                name = "Degrees–Radians Conversion",
                expression = "θ_rad = θ_deg × (π / 180),  θ_deg = θ_rad × (180 / π)",
                plain = "θ_rad = θ_deg * (pi / 180), θ_deg = θ_rad * (180 / pi)",
                readiness = SPECIAL,
                aliases = listOf("angle conversion", "deg to rad", "rad to deg"),
                units = "Degrees (°) ↔ Radians (rad)",
                constants = listOf(CalqFormulaConstants.pi),
                explanation = "Converts angles between degrees and radians using the exact equivalence 180° = π radians."
            ) {
                out("θ_rad", "Angle measure in radians", "theta_rad", type = ANGLE, unit = "rad", dim = ANG)
                inp("θ_deg", "Angle measure in degrees", "theta_deg", type = ANGLE, unit = "°", dim = ANG)
            }
        })
        addAll(categoryFormulas(FormulaCategory.COORDINATE_GEOMETRY) {
            formula(
                id = "coord_distance",
                name = "Euclidean Distance Formula",
                expression = "d = √((x₂ - x₁)² + (y₂ - y₁)²)",
                plain = "d = sqrt((x2 - x1)^2 + (y2 - y1)^2)",
                readiness = STRUCTURED,
                aliases = listOf("distance between two points", "2D distance"),
                explanation = "Calculates the distance between two points on the 2D Cartesian plane using overflow-safe hypot."
            ) {
                inp("x₁", "x-coordinate of first point", "x1")
                inp("y₁", "y-coordinate of first point", "y1")
                inp("x₂", "x-coordinate of second point", "x2")
                inp("y₂", "y-coordinate of second point", "y2")
                out("d", "Straight-line distance between the points", "dist_d", type = NONNEG)
            }
            formula(
                id = "coord_distance_3d",
                name = "3D Euclidean Distance",
                expression = "d = √((x₂ - x₁)² + (y₂ - y₁)² + (z₂ - z₁)²)",
                plain = "d = sqrt((x2 - x1)^2 + (y2 - y1)^2 + (z2 - z1)^2)",
                readiness = STRUCTURED,
                aliases = listOf("distance in 3D space"),
                explanation = "Extends the 2D distance formula to three-dimensional Cartesian space using scaled overflow-safe norms."
            ) {
                inp("x₁", "x-coordinate of first point", "x1")
                inp("y₁", "y-coordinate of first point", "y1")
                inp("z₁", "z-coordinate of first point", "z1")
                inp("x₂", "x-coordinate of second point", "x2")
                inp("y₂", "y-coordinate of second point", "y2")
                inp("z₂", "z-coordinate of second point", "z2")
                out("d", "Straight-line Euclidean distance", "dist_d", type = NONNEG)
            }
            formula(
                id = "coord_midpoint",
                name = "Midpoint Formula",
                expression = "M = ((x₁ + x₂) / 2, (y₁ + y₂) / 2)",
                plain = "M = ((x1 + x2)/2, (y1 + y2)/2)",
                readiness = STRUCTURED,
                aliases = listOf("segment center point"),
                explanation = "Finds the exact center point halfway between two points on a coordinate plane."
            ) {
                inp("x₁", "x-coordinate of first endpoint", "x1")
                inp("y₁", "y-coordinate of first endpoint", "y1")
                inp("x₂", "x-coordinate of second endpoint", "x2")
                inp("y₂", "y-coordinate of second endpoint", "y2")
                out("M", "Midpoint coordinates (x_m, y_m)", "midpoint_m", type = POINT)
            }
            formula(
                id = "coord_section",
                name = "Section Formula (Internal Division)",
                expression = "P = ((m·x₂ + n·x₁) / (m + n), (m·y₂ + n·y₁) / (m + n))",
                plain = "P = ((m*x2 + n*x1)/(m + n), (m*y2 + n*y1)/(m + n))",
                readiness = STRUCTURED,
                aliases = listOf("ratio division formula", "internal section formula"),
                conditions = listOf("m > 0 and n > 0 for internal division", "m + n ≠ 0 for general external division"),
                explanation = "Finds the point on the line segment between two points that divides it internally in ratio m : n (m, n > 0). Setting m = n gives the midpoint formula."
            ) {
                inp("x₁", "x-coordinate of first endpoint", "x1")
                inp("y₁", "y-coordinate of first endpoint", "y1")
                inp("x₂", "x-coordinate of second endpoint", "x2")
                inp("y₂", "y-coordinate of second endpoint", "y2")
                inp("m", "First ratio term (m > 0 for internal division)", "ratio_m", type = POS, rest = "m > 0 (internal)")
                inp("n", "Second ratio term (n > 0 for internal division)", "ratio_n", type = POS, rest = "n > 0 (internal)")
                out("P", "Point dividing the segment in ratio m : n", "point_p", type = POINT)
            }
            formula(
                id = "coord_slope",
                name = "Slope of a Line",
                expression = "m = (y₂ - y₁) / (x₂ - x₁),  x₂ ≠ x₁",
                plain = "m = (y2 - y1) / (x2 - x1), x2 != x1",
                readiness = STRUCTURED,
                aliases = listOf("gradient formula", "rise over run"),
                conditions = listOf("x₂ ≠ x₁"),
                explanation = "Measures steepness and direction of a non-vertical line. Vertical lines have undefined slope."
            ) {
                out("m", "Slope (rate of vertical change per unit horizontal change)", "slope_m")
                inp("x₁", "x-coordinate of first point", "x1")
                inp("y₁", "y-coordinate of first point", "y1")
                inp("x₂", "x-coordinate of second point (x₂ ≠ x₁)", "x2")
                inp("y₂", "y-coordinate of second point", "y2")
            }
            formula(
                id = "coord_slope_intercept",
                name = "Slope-Intercept Line Equation",
                expression = "y = m · x + b",
                plain = "y = m*x + b",
                aliases = listOf("y = mx + b", "y = mx + c", "linear equation form"),
                explanation = "Expresses a non-vertical line directly in terms of its slope m and vertical intercept b. Distinct from point-slope form, which uses an arbitrary point (x₁, y₁)."
            ) {
                inp("m", "Slope of the line", "slope_m")
                inp("b", "y-intercept where the line crosses x = 0", "intercept_b")
                inp("x", "Horizontal coordinate", "coord_x")
                out("y", "Vertical coordinate", "coord_y")
            }
            formula(
                id = "coord_point_slope",
                name = "Point-Slope Line Equation",
                expression = "y - y₁ = m · (x - x₁)",
                plain = "y - y1 = m * (x - x1)",
                aliases = listOf("line through a point"),
                explanation = "Defines a line directly from its slope and a single point it passes through."
            ) {
                inp("m", "Slope of the line", "slope_m")
                inp("x₁", "x-coordinate of known point", "x1")
                inp("y₁", "y-coordinate of known point", "y1")
            }
            formula(
                id = "coord_point_line_dist",
                name = "Perpendicular Distance (Point to Line)",
                expression = "d = |A·x₀ + B·y₀ + C| / √(A² + B²)",
                plain = "d = abs(A*x0 + B*y0 + C) / sqrt(A^2 + B^2)",
                readiness = STRUCTURED,
                aliases = listOf("distance from point to line"),
                conditions = listOf("A² + B² > 0"),
                explanation = "Finds the shortest distance between a point and a line written in general standard form Ax + By + C = 0."
            ) {
                out("d", "Shortest perpendicular distance", "dist_d", type = NONNEG)
                inp("x₀", "x-coordinate of the point", "x0")
                inp("y₀", "y-coordinate of the point", "y0")
                inp("A", "x-coefficient of Ax + By + C = 0", "line_a")
                inp("B", "y-coefficient of Ax + By + C = 0", "line_b")
                inp("C", "Constant term of Ax + By + C = 0", "line_c")
            }
            formula(
                id = "coord_circle_eq",
                name = "Standard Equation of a Circle",
                expression = "(x - h)² + (y - k)² = r²",
                plain = "(x - h)^2 + (y - k)^2 = r^2",
                aliases = listOf("circle equation", "center-radius form"),
                conditions = listOf("r > 0"),
                explanation = "Describes all points (x, y) located at distance r from center (h, k)."
            ) {
                inp("(h, k)", "Coordinates of the circle's center", "center_hk", type = POINT)
                inp("r", "Radius of the circle (r > 0)", "radius_r", type = POS, rest = "r > 0")
            }
            formula(
                id = "coord_ellipse_eq",
                name = "Standard Equation of an Ellipse",
                expression = "(x - h)² / a² + (y - k)² / b² = 1",
                plain = "(x - h)^2 / a^2 + (y - k)^2 / b^2 = 1",
                aliases = listOf("ellipse conic equation"),
                conditions = listOf("a > 0", "b > 0"),
                explanation = "Represents an axis-aligned ellipse centered at (h, k). When a = b = r, it reduces to a circle of radius r."
            ) {
                inp("(h, k)", "Center of the ellipse", "center_hk", type = POINT)
                inp("a", "Horizontal semi-axis length (a > 0)", "semi_a", type = POS, rest = "a > 0")
                inp("b", "Vertical semi-axis length (b > 0)", "semi_b", type = POS, rest = "b > 0")
            }
            formula(
                id = "coord_parabola_vertex",
                name = "Vertex Form of a Parabola",
                expression = "y = a · (x - h)² + k",
                plain = "y = a * (x - h)^2 + k",
                aliases = listOf("parabola equation", "completed square parabola"),
                conditions = listOf("a ≠ 0"),
                explanation = "Displays a vertical parabola's vertex directly. Opens upward if a > 0 and downward if a < 0; axis of symmetry is x = h."
            ) {
                inp("(h, k)", "Coordinates of the vertex (turning point)", "vertex_hk", type = POINT)
                inp("a", "Opening direction and vertical stretch (a ≠ 0)", "coeff_a", rest = "a ≠ 0")
            }
        })
    }
}
