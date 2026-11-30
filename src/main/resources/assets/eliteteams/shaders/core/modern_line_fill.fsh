#version 150

in vec2 f_Position;
in vec4 f_Color;

uniform vec4 LinePoints;
uniform float Radius;

out vec4 fragColor;

float aastep(float x) {
    vec2 grad = vec2(dFdx(x), dFdy(x));
    float afwidth = 0.7 * length(grad);
    return smoothstep(-afwidth, afwidth, x);
}

float sdLine(vec2 p, vec2 a, vec2 b) {
    vec2 ba = b - a, pa = p - a;
    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
    return length(pa - h * ba);
}

void main() {
    float dis = sdLine(f_Position, LinePoints.xy, LinePoints.zw) - Radius;

    float a = 1.0 - aastep(dis);

    fragColor = f_Color * a;
}
