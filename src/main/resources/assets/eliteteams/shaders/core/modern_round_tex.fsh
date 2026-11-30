#version 150

in vec2 f_Position;
in vec4 f_Color;

uniform vec4 InnerRect;
uniform float Radius;
uniform vec4 UVMin;
uniform vec4 UVMax;
uniform sampler2D Sampler0;

out vec4 fragColor;

float aastep(float x) {
    vec2 grad = vec2(dFdx(x), dFdy(x));
    float afwidth = 0.7 * length(grad);
    return smoothstep(-afwidth, afwidth, x);
}

void main() {
    vec2 tl = InnerRect.xy - f_Position;
    vec2 br = f_Position - InnerRect.zw;

    vec2 dis = max(br, tl);

    float v = length(max(vec2(0.0), dis)) - Radius;

    float a = 1.0 - aastep(v);

    vec2 shapeMin = InnerRect.xy - Radius;
    vec2 shapeMax = InnerRect.zw + Radius;
    vec2 t = clamp((f_Position - shapeMin) / (shapeMax - shapeMin), 0.0, 1.0);
    vec2 uv = mix(UVMin.xy, UVMax.xy, t);

    vec4 texColor = texture(Sampler0, uv);
    fragColor = texColor * f_Color * a;
}
