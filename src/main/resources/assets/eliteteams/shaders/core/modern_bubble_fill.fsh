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

float dot2(vec2 v) {
    return dot(v, v);
}

// Oriented triangle signed distance (Inigo Quilez), negative inside.
float sdTriangle(vec2 p, vec2 p0, vec2 p1, vec2 p2) {
    vec2 e0 = p1 - p0;
    vec2 e1 = p2 - p1;
    vec2 e2 = p0 - p2;
    vec2 v0 = p - p0;
    vec2 v1 = p - p1;
    vec2 v2 = p - p2;
    vec2 pq0 = v0 - e0 * clamp(dot(v0, e0) / dot2(e0), 0.0, 1.0);
    vec2 pq1 = v1 - e1 * clamp(dot(v1, e1) / dot2(e1), 0.0, 1.0);
    vec2 pq2 = v2 - e2 * clamp(dot(v2, e2) / dot2(e2), 0.0, 1.0);
    float s = sign(e0.x * e2.y - e0.y * e2.x);
    vec2 d = min(min(vec2(dot2(pq0), s * (v0.x * e0.y - v0.y * e0.x)),
                     vec2(dot2(pq1), s * (v1.x * e1.y - v1.y * e1.x))),
                 vec2(dot2(pq2), s * (v2.x * e2.y - v2.y * e2.x)));
    return -sqrt(d.x + d.y) * sign(d.y);
}

void main() {
    // Rounded-rectangle distance of the bubble body
    vec2 tl = InnerRect.xy - f_Position;
    vec2 br = f_Position - InnerRect.zw;
    vec2 dis = max(br, tl);
    float box = length(max(vec2(0.0), dis)) - Radius;

    // The tail wedge: its base sits on the bubble edge (asymmetric, the
    // top base point is high and the bottom one is near the middle) and
    // the tip drops below the middle toward the sender's face.
    float tail = sdTriangle(f_Position, TailA, TailB, TailC);

    // The lower edge (TailB -> TailC) is carved into a concave curve by
    // subtracting a circle that sits just outside the triangle, so the
    // tail sweeps out of the bubble and curls down to the face like a
    // classic messenger tail, instead of a straight arrowhead wedge.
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
        vec2 biteCenter = mid + normal * (biteRadius - 0.28 * edgeLen);
        float bite = length(f_Position - biteCenter) - biteRadius;
        tail = max(tail, -bite);
    }

    // Union with the tail: one continuous field, so the seam between
    // the bubble edge and the tail never double-blends or gaps.
    float v = min(box, tail);

    float a = 1.0 - aastep(v);

    fragColor = f_Color * a;
}
