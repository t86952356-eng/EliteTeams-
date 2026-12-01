#version 150

in vec2 f_Position;
in vec4 f_Color;

uniform vec4 InnerRect;
uniform float Radius;
uniform vec2 TailA;
uniform vec2 TailB;
uniform vec2 TailC;

out vec4 fragColor;

float aastep(float x) {
    vec2 grad = vec2(dFdx(x), dFdy(x));
    float afwidth = 0.7 * length(grad);
    return smoothstep(-afwidth, afwidth, x);
}

// Updates the maximum signed distance to the edge line (negative while
// inside the polygon) and the minimum squared distance to the edge
// segment, for one polygon edge.
void edgeDist(vec2 p, vec2 a, vec2 b, float s, inout float lineMax, inout float segMin2) {
    vec2 e = b - a;
    vec2 ap = p - a;
    vec2 n = vec2(e.y, -e.x) * s;
    float len = max(length(e), 1e-6);
    lineMax = max(lineMax, dot(ap, n) / len);
    vec2 pq = ap - e * clamp(dot(ap, e) / max(dot(e, e), 1e-6), 0.0, 1.0);
    segMin2 = min(segMin2, dot(pq, pq));
}

// Exact triangle signed distance, robust for any winding: inside it is
// the negative perpendicular distance to the nearest edge line, outside
// it is the true distance to the nearest edge segment. Never takes the
// square root of a negative number.
float sdTriangle(vec2 p, vec2 v0, vec2 v1, vec2 v2) {
    float area2 = (v1.x - v0.x) * (v2.y - v0.y) - (v1.y - v0.y) * (v2.x - v0.x);
    float s = area2 > 0.0 ? 1.0 : -1.0;
    float lineMax = -1e9;
    float segMin2 = 1e9;
    edgeDist(p, v0, v1, s, lineMax, segMin2);
    edgeDist(p, v1, v2, s, lineMax, segMin2);
    edgeDist(p, v2, v0, s, lineMax, segMin2);
    return lineMax < 0.0 ? lineMax : sqrt(segMin2);
}

// Smooth (polynomial) minimum: blends two fields over a band of width
// k so the junction between the bubble and the tail has no notch.
float smin(float a, float b, float k) {
    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
    return mix(b, a, h) - k * h * (1.0 - h);
}

void main() {
    // Rounded-rectangle distance of the bubble body
    vec2 tl = InnerRect.xy - f_Position;
    vec2 br = f_Position - InnerRect.zw;
    vec2 dis = max(br, tl);
    float box = length(max(vec2(0.0), dis)) - Radius;

    // The tail: a slim wedge whose base sits on the bubble edge (the
    // top base point above the middle, the bottom one just under it),
    // sweeping down and out toward the sender's face.
    float baseLen = max(distance(TailA, TailB), 1e-6);
    float tail = sdTriangle(f_Position, TailA, TailB, TailC);

    // The lower edge (TailB -> TailC) is carved into a concave curve by
    // subtracting a circle that passes through both of its corners, so
    // the tail curls out of the bubble like a classic messenger tail.
    vec2 edge = TailC - TailB;
    float edgeLen = length(edge);
    if (edgeLen > 0.0001) {
        vec2 dir = edge / edgeLen;
        vec2 normal = vec2(dir.y, -dir.x);
        vec2 mid = (TailB + TailC) * 0.5;
        if (dot(normal, TailA - mid) > 0.0) {
            normal = -normal; // points away from the triangle interior
        }
        float biteRadius = 0.85 * edgeLen;
        float biteH = sqrt(max(biteRadius * biteRadius - 0.25 * edgeLen * edgeLen, 0.0));
        vec2 biteCenter = mid + normal * biteH;
        float bite = length(f_Position - biteCenter) - biteRadius;
        tail = max(tail, -bite);
    }

    // The tip is rounded into a soft point: a circle centered a little
    // back toward the bubble that passes exactly through the tip point.
    vec2 baseMid = (TailA + TailB) * 0.5;
    vec2 toBase = baseMid - TailC;
    float toBaseLen = max(length(toBase), 1e-6);
    float tipRadius = min(0.26 * baseLen, 0.4 * toBaseLen);
    vec2 tipCenter = TailC + (toBase / toBaseLen) * tipRadius;
    tail = min(tail, length(f_Position - tipCenter) - tipRadius);

    // One continuous smooth union: tail and bubble are a single shape,
    // so the seam never double-blends and no notch remains.
    float v = smin(box, tail, 0.26 * baseLen);

    float a = 1.0 - aastep(v);

    fragColor = f_Color * a;
}
