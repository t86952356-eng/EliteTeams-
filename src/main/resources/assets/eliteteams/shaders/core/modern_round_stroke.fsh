#version 150

in vec2 f_Position;
in vec4 f_Color;

uniform vec4 InnerRect;
uniform float Radius;
uniform float StrokeRadius;

out vec4 fragColor;

float aastep(float x) {
    vec2 grad = vec2(dFdx(x), dFdy(x));
    float afwidth = 0.7 * length(grad);
    return smoothstep(-afwidth, afwidth, x);
}

void main() {
    // InnerRect is the spine of the OUTER boundary (the stroked rect
    // shrunk by its corner radius), so the full half extents are the
    // spine's half extents grown by the radius.
    vec2 c = (InnerRect.xy + InnerRect.zw) * 0.5;
    vec2 spineHalf = (InnerRect.zw - InnerRect.xy) * 0.5;
    vec2 q = abs(f_Position - c) - spineHalf;

    // Exact signed distance to the rounded rectangle boundary. The
    // stroke is the band of pixels within StrokeRadius of the boundary:
    // an outline hugging the rect at any radius, including zero (sharp
    // corners), never filling the interior.
    float sd = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - Radius;

    float v = abs(sd) - StrokeRadius;

    float a = 1.0 - aastep(v);

    fragColor = f_Color * a;
}
