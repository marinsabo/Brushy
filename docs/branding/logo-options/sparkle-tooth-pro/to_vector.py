#!/usr/bin/env python3
"""Regenerate the launcher vectors with python3 to_vector.py.

Only paths and plain rectangles are needed by this logo. Transformed or
object-bounding-box gradients additionally require fontTools.
"""
import math
from pathlib import Path
import re
import xml.etree.ElementTree as ET

HERE = Path(__file__).resolve().parent
DRAWABLE = HERE.parents[3] / "app/src/main/res/drawable"
SVG = "{http://www.w3.org/2000/svg}"
ANDROID = "http://schemas.android.com/apk/res/android"
AAPT = "http://schemas.android.com/aapt"
ET.register_namespace("android", ANDROID)
ET.register_namespace("aapt", AAPT)


def android(**attrs):
    return {f"{{{ANDROID}}}{name}": str(value) for name, value in attrs.items()}


def fraction(value):
    return float(value.rstrip("%")) / (100 if value.endswith("%") else 1)


def color(value, opacity=1):
    rgb = value.removeprefix("#")
    if len(rgb) == 3:
        rgb = "".join(channel * 2 for channel in rgb)
    if not re.fullmatch(r"[a-fA-F0-9]{6}", rgb):
        raise ValueError(f"Unsupported color {value}")
    return f"#{round(opacity * 255):02X}{rgb}" if opacity != 1 else f"#{rgb}"


def transform_matrix(value):
    from fontTools.misc.transform import Identity, Transform

    matrix = Identity
    while value.strip():
        match = re.match(r"[\s,]*([a-zA-Z]+)\(([^()]*)\)", value)
        if match is None:
            raise ValueError(f"Invalid gradientTransform: {value}")
        name, args = match.groups()
        numbers = [float(n) for n in re.findall(r"[-+]?(?:\d*\.\d+|\d+\.?)(?:[eE][-+]?\d+)?", args)]
        if name == "matrix" and len(numbers) == 6:
            operation = Transform(*numbers)
        elif name == "translate" and len(numbers) in (1, 2):
            operation = Identity.translate(*numbers)
        elif name == "scale" and len(numbers) in (1, 2):
            operation = Identity.scale(*numbers)
        elif name == "rotate" and len(numbers) in (1, 3):
            angle, *center = numbers
            x, y = center or (0, 0)
            operation = Identity.translate(x, y).rotate(math.radians(angle)).translate(-x, -y)
        elif name in ("skewX", "skewY") and len(numbers) == 1:
            angle = math.radians(numbers[0])
            operation = Identity.skew(angle, 0) if name == "skewX" else Identity.skew(0, angle)
        else:
            raise ValueError(f"Unsupported gradient transform: {match[0]}")
        matrix = matrix.transform(operation)
        value = value[match.end():]
    return matrix


def bounds(shape):
    if shape.tag == SVG + "rect":
        x, y, width, height = rect_geometry(shape)
        return x, y, x + width, y + height

    from fontTools.pens.boundsPen import BoundsPen
    from fontTools.svgLib.path import parse_path

    pen = BoundsPen(None)
    parse_path(shape.attrib["d"], pen)
    return pen.bounds


def rect_geometry(shape):
    return tuple(float(shape.get(name, "0")) for name in ("x", "y", "width", "height"))


def gradient_attrs(gradient, shape, size):
    user_space = gradient.get("gradientUnits", "objectBoundingBox") == "userSpaceOnUse"
    transform = gradient.get("gradientTransform")
    if transform or not user_space:
        from fontTools.misc.transform import Identity

        matrix = transform_matrix(transform) if transform else Identity
        if not user_space:
            left, top, right, bottom = bounds(shape)
            matrix = Identity.translate(left, top).scale(right - left, bottom - top).transform(matrix)
        a, b, c, d, tx, ty = matrix
    else:
        a, b, c, d, tx, ty = 1, 0, 0, 1, 0, 0

    def coordinate(name, default):
        value = gradient.get(name, default)
        return fraction(value) * (size if user_space and value.endswith("%") else 1)

    def point(x, y):
        return a * x + c * y + tx, b * x + d * y + ty

    if gradient.tag == SVG + "linearGradient":
        x1, y1 = coordinate("x1", "0%"), coordinate("y1", "0%")
        x2, y2 = coordinate("x2", "100%"), coordinate("y2", "0%")
        start_x, start_y = point(x1, y1)
        dx, dy = x2 - x1, y2 - y1
        # A linear gradient is a projection. Transform its normal by the
        # inverse transpose so skew and unequal axis scales preserve its stops.
        determinant = a * d - b * c
        nx, ny = (d * dx - b * dy) / determinant, (a * dy - c * dx) / determinant
        scale = (dx * dx + dy * dy) / (nx * nx + ny * ny)
        return dict(type="linear", startX=start_x, startY=start_y,
                    endX=start_x + nx * scale, endY=start_y + ny * scale)

    if gradient.tag != SVG + "radialGradient":
        raise ValueError(f"Unsupported gradient: {gradient.tag}")
    cx, cy = coordinate("cx", "50%"), coordinate("cy", "50%")
    if (coordinate("fx", gradient.get("cx", "50%")) != cx
            or coordinate("fy", gradient.get("cy", "50%")) != cy
            or coordinate("fr", "0%") != 0):
        raise ValueError("VectorDrawable radial gradients require a centered, point focus")
    radius_scale = math.hypot(a, b)
    if not (math.isclose(radius_scale, math.hypot(c, d))
            and abs(a * c + b * d) <= radius_scale ** 2 * 1e-12):
        raise ValueError("VectorDrawable cannot express an elliptical or skewed radial gradient")
    center_x, center_y = point(cx, cy)
    return dict(type="radial", centerX=center_x, centerY=center_y,
                gradientRadius=coordinate("r", "50%") * radius_scale)


def convert(source, destination):
    svg = ET.parse(source).getroot()
    if svg.attrib["viewBox"].split() != ["0", "0", "108", "108"]:
        raise ValueError(f"Unexpected viewBox in {source}")
    size = 108
    vector = ET.Element("vector", android(width="108dp", height="108dp",
                                          viewportWidth=size, viewportHeight=size))
    gradients = {element.attrib["id"]: element for element in svg.findall(f"{SVG}defs/*")}

    def add_shapes(parent):
        for shape in parent:
            if shape.tag == SVG + "defs":
                continue
            if shape.tag == SVG + "g" and set(shape.attrib) <= {"id"}:
                add_shapes(shape)
                continue
            if shape.tag == SVG + "path" and set(shape.attrib) == {"fill", "d"}:
                data = shape.attrib["d"]
            elif shape.tag == SVG + "rect" and set(shape.attrib) <= {"fill", "x", "y", "width", "height"}:
                x, y, width, height = rect_geometry(shape)
                data = f"M{x:g},{y:g}H{x + width:g}V{y + height:g}H{x:g}Z"
            else:
                raise ValueError(f"Unsupported SVG shape or attributes: {shape.tag}")

            path = ET.SubElement(vector, "path", android(pathData=data))
            fill = shape.attrib["fill"]
            if fill.startswith("url(#") and fill.endswith(")"):
                gradient = gradients[fill[5:-1]]
                tile_mode = {"pad": "clamp", "reflect": "mirror", "repeat": "repeat"}
                attr = ET.SubElement(path, f"{{{AAPT}}}attr", {"name": "android:fillColor"})
                target = ET.SubElement(attr, "gradient", android(
                    **gradient_attrs(gradient, shape, size),
                    tileMode=tile_mode[gradient.get("spreadMethod", "pad")]))
                for stop in gradient.findall(SVG + "stop"):
                    ET.SubElement(target, "item", android(
                        offset=fraction(stop.attrib["offset"]),
                        color=color(stop.attrib["stop-color"], fraction(stop.get("stop-opacity", "1")))))
            else:
                path.set(f"{{{ANDROID}}}fillColor", color(fill))

    add_shapes(svg)
    ET.indent(vector, space="    ")
    destination.write_text('<?xml version="1.0" encoding="utf-8"?>\n'
                           + ET.tostring(vector, encoding="unicode") + "\n", encoding="utf-8")


if __name__ == "__main__":
    DRAWABLE.mkdir(parents=True, exist_ok=True)
    for layer in ("background", "foreground", "monochrome"):
        convert(HERE / f"icon-{layer}.svg", DRAWABLE / f"ic_launcher_{layer}.xml")
