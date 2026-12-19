#version 120

// Upstream post passes' "blit" vertex shader: a full-screen quad, the texture coordinate as given.
varying vec2 texCoord;

void main() {
    texCoord = gl_MultiTexCoord0.xy;

    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
}
