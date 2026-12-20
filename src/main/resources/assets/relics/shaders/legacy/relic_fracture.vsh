#version 130

out vec2 texCoord0;

void main() {
    texCoord0 = gl_MultiTexCoord0.xy;

    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
}
