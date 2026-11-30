#version 120

// The vertex position as a direction (upstream astral_nebula.vsh).
varying vec3 direction;

void main() {
    direction = gl_Vertex.xyz;

    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
}
