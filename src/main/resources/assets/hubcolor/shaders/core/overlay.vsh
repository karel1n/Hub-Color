#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:globals.glsl>

in vec3 Position;
in vec4 Color;
in vec3 Normal;
in float LineWidth;
out vec4 tint;

void main() {
    mat4 camera = ProjMat * ModelViewMat;
    vec4 p = camera * vec4(Position, 1.0);
    vec2 direction;
    // In LINES mode each endpoint produces two vertices, including indexed draws.
    if (dot(Normal, Normal) < 0.5) {
        direction = p.xy;
        // A mob behind the camera must not create a mirrored line.
        if (p.w <= 0.0 || p.z < -p.w) {
            p = vec4(0.0, 0.0, 2.0, 1.0);
        } else if ((gl_VertexID & 2) == 0) {
            p = vec4(0.0, 0.0, 0.0, 1.0);
        }
    } else {
        // Homogeneous tangent avoids division by w at the camera plane.
        vec4 axis = camera * vec4(Normal, 0.0);
        direction = axis.xy * p.w - p.xy * axis.w;
    }
    vec2 pixels = direction * ScreenSize;
    vec2 side = vec2(-pixels.y, pixels.x) / max(length(pixels), 0.00001);
    float signAcross = (gl_VertexID & 1) == 0 ? -1.0 : 1.0;
    p.xy += side * signAcross * LineWidth * p.w / ScreenSize;
    gl_Position = p;
    tint = Color;
}
