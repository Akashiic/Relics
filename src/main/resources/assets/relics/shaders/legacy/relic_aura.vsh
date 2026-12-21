#version 130

// 1.7.10 copy of upstream's core/relic_aura.vsh: fixed-function inputs instead of Position/UV0/Color.

uniform int LayerCount;

out vec2 texCoord0;
flat out vec4 layerColor;
flat out int layerIndex;
flat out float layerScale;

void main() {
    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
    texCoord0 = gl_MultiTexCoord0.xy;
    layerColor = gl_Color;
    layerIndex = gl_VertexID / 4;
    layerScale = pow(0.7, float(layerIndex) / float(max(1, LayerCount - 1)));
}
