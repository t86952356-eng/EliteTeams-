#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 f_Position;
out vec4 f_Color;

void main() {
    f_Position = UV0;
    f_Color = Color;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
