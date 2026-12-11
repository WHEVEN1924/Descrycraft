#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec2 guiPosition;
layout(location = 1) flat in vec4 parameters;
layout(location = 0) out vec4 fragColor;

uint hash(uint x) {
    x ^= x >> 16;
    x *= 0x7feb352dU;
    x ^= x >> 15;
    x *= 0x846ca68bU;
    x ^= x >> 16;
    return x;
}

float rand01(uint x) {
    return float(hash(x)) * (1.0 / 4294967295.0);
}

void main() {
    uvec4 bytes = uvec4(round(parameters * 255.0));
    uvec2 cell = uvec2(floor(guiPosition));
    uint seed = (bytes.g << 8) | bytes.b;
    uint key = seed * 0x9E3779B9U ^ cell.x * 0x85EBCA6BU ^ cell.y * 0xC2B2AE35U;
    uint h = hash(key);
    if (float(h) * (1.0 / 4294967295.0) >= parameters.r) {
        discard;
    }
    float r1 = rand01(h ^ 0x68E31DA4U);
    float r2 = rand01(h ^ 0xB5297A4DU);
    float r3 = rand01(h ^ 0x1B56C4E9U);
    float alpha;
    float grey;
    if (bytes.a < 192U) {
        alpha = (22.0 + 72.0 * r2) / 255.0;
        grey = (r1 < 0.5 ? 228.0 + 27.0 * r3 : 12.0 + 27.0 * r3) / 255.0;
    } else {
        alpha = (96.0 + 160.0 * r2) / 255.0;
        grey = r1;
    }
    fragColor = vec4(vec3(grey), alpha);
}
