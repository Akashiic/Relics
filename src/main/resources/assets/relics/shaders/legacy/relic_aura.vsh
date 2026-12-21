#version 130

// 1.7.10 copy of upstream's core/relic_aura.vsh: fixed-function inputs instead of Position/UV0/Color.
//
// Upstream takes the layer from gl_VertexID / 4 and the layer count from a uniform. Here both ride on the texture
// coordinates, which RelicAuraRenderer writes as (2 * layer + u, 2 * layerCount + v) with u and v in 0..1, so the aura
// does not depend on how the active Tessellator (vanilla or Angelica's) numbers or batches its vertices.

out vec2 texCoord0;
flat out vec4 layerColor;
flat out int layerIndex;
flat out int layerCount;
flat out float layerScale;

void main() {
    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;

    vec2 uv = gl_MultiTexCoord0.xy;
    vec2 layer = floor(uv * 0.5 + 0.001);

    texCoord0 = uv - layer * 2.0;
    layerColor = gl_Color;
    layerIndex = int(layer.x);
    layerCount = max(1, int(layer.y));
    layerScale = pow(0.7, float(layerIndex) / float(max(1, layerCount - 1)));
}
