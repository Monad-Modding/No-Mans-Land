#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

uniform mat4 ProjMat;
uniform vec4 ColorModulator;
uniform vec2 ScreenResolution;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float linearizeDepth(float depthSample) {
    vec4 forward = vec4(ProjMat[0].w, ProjMat[1].w, ProjMat[2].w, ProjMat[3].w);
    vec4 deep = vec4(ProjMat[0].z, ProjMat[1].z, ProjMat[2].z, ProjMat[3].z);
    float slope = dot(deep.xyz, forward.xyz) / dot(forward.xyz, forward.xyz);
    return (deep.w - slope * forward.w) / (depthSample * 2.0 - 1.0 - slope);
}

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a == 0.0) discard;

    float depthSample = texture(Sampler1, gl_FragCoord.xy / ScreenResolution).r;
    float depth = linearizeDepth(depthSample);
    float particleDepth = linearizeDepth(gl_FragCoord.z);

    float opacity = smoothstep(0.0, 32.0, depth - particleDepth);

    fragColor = color * vertexColor * ColorModulator * vec4(1.0, 1.0, 1.0, opacity);
}
