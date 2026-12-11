#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
layout(std140) uniform BlurConfig {
    vec4 Parameters;
};
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    float radial = Parameters.w;
    if (radial > 0.001) {
        vec2 delta = texCoord - vec2(0.5);
        vec4 sum = vec4(0.0);
        for (int i = 0; i < 10; i++) {
            float t = float(i) / 9.0;
            vec2 uv = vec2(0.5) + delta * (1.0 + radial * 0.18 * t);
            sum += texture(InSampler, clamp(uv, vec2(0.0), vec2(1.0)));
        }
        fragColor = sum / 10.0;
        return;
    }
    int radius = int(round(Parameters.x));
    vec2 stepUv = Parameters.yz / vec2(textureSize(InSampler, 0));
    vec4 sum = vec4(0.0);
    for (int i = -radius; i <= radius; i++) {
        sum += texture(InSampler, clamp(texCoord + stepUv * float(i), vec2(0.0), vec2(1.0)));
    }
    fragColor = sum / float(radius * 2 + 1);
}
