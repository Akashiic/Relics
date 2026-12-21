#version 130

// 1.7.10 copy of upstream's core/relic_aura.fsh (gl_FragColor instead of an out variable).
//
// Unlike upstream it reads nothing from GL state but its own uniforms and vertex data: the star glow is the radial
// alpha profile of textures/sky/star_glow.png written out below instead of a texture fetch, and the layer index and
// count arrive with the vertices (see relic_aura.vsh). Sampling a bound texture and gl_VertexID both depend on how the
// item renderer left the GL state, and under Angelica that gave every relic a flat pastel disc.

uniform float Time;
uniform float Phase;
uniform vec4 StartColor;
uniform vec4 EndColor;
uniform int Flawless;

in vec2 texCoord0;
flat in vec4 layerColor;
flat in int layerIndex;
flat in int layerCount;
flat in float layerScale;

const float PI = 3.14159265;

// Alpha of star_glow.png (32x32, centered on texel 16,15) at whole-texel distances from its center; zero from 13 on.
const float GLOW[14] = float[14](255.0, 161.0, 108.0, 75.0, 55.0, 39.0, 26.0, 18.0, 12.0, 8.0, 5.0, 3.0, 2.0, 0.0);

float starGlow(vec2 offset) {
    float radius = length(offset);

    if (!(radius < 13.0))
        return 0.0;

    int index = int(radius);

    return mix(GLOW[index], GLOW[index + 1], radius - float(index)) / 255.0;
}

void main() {
    vec2 offset = floor(texCoord0 * 32.0) - 15.5;

    if (Flawless == 0)
        offset /= 0.75;

    float radius = length(offset);

    if (radius >= 16.0)
        discard;

    float angle = atan(offset.y, offset.x);
    float phase = Time * 1.35 + Phase + float(layerIndex) * 2.4;
    float wave = 0.064 * sin(3.0 * angle - phase + 0.18 * radius)
               + 0.042 * sin(5.0 * angle + phase * 0.73 - 0.24 * radius);
    float glow = starGlow(offset / (1.1 * layerScale * (1.0 + wave)));
    glow /= float(layerCount) * layerScale * layerScale;
    float halo = (1.0 - exp(-10.5 * glow)) * (0.93 + 0.06 * sin(phase) + wave) * (1.0 - smoothstep(13.0, 16.0, radius));
    vec3 color = mix(layerColor.rgb, vec3(1.0), min(0.65, halo * halo * 0.78));
    float alpha = min(1.0, halo * layerColor.a * (Flawless == 1 ? 0.85 : 1.0));

    // Never NaN, whatever the inputs: a NaN here is what turns the halo into a flat disc on some drivers.
    alpha = alpha > 0.0 ? alpha : 0.0;

    gl_FragColor = vec4(color * alpha, alpha);

    if (Flawless == 0 || layerIndex != layerCount - 1)
        return;

    float rotation = angle - Time * 0.37;
    float ray = round(rotation * 4.0 / PI);
    float side = abs(sin(rotation - ray * PI / 4.0)) * radius;
    float reach = 12.8 + (1.0 - 2.0 * mod(ray, 2.0)) * (1.2 + 0.64 * sin(Time * 2.3));
    float width = 1.28 * (1.0 - smoothstep(5.0, reach + 2.0, radius)) + 0.35;
    float fade = smoothstep(reach - 2.3, reach + 0.65, radius);
    float beam = smoothstep(2.5, 5.8, radius) * (1.0 - fade) * (1.0 - smoothstep(width - 0.38, width + 0.52, side));
    float core = (1.0 - smoothstep(0.0, width + 0.14, side)) * (1.0 - smoothstep(8.0, reach + 1.0, radius));
    vec3 tint = mix(EndColor.rgb, StartColor.rgb, 0.65);
    vec3 rayColor = mix(tint, mix(StartColor.rgb, vec3(1.0), 0.7), core);

    gl_FragColor = mix(gl_FragColor, vec4(rayColor, 1.0), beam * StartColor.a);
}
