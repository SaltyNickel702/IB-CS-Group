#version 410 core
layout (location = 0) in vec3 pos;
layout (location = 1) in vec3 normalIn;


uniform mat4 worldMat;
uniform mat4 viewMat;
uniform mat4 screenMat;


out vec3 normal;

void main()
{
    vec4 world = worldMat * vec4(pos,1);
    vec4 view = viewMat * world;  // bypass camera
    vec4 clip = screenMat * view;

    gl_Position = clip;

	normal = normalIn;
}