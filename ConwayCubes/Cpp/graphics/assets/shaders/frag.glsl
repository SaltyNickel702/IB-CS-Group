#version 410 core

in vec3 normal;

out vec4 FragColor;

void main()
{
	vec3 sun = normalize(vec3(1,2,1.5));
	FragColor = dot(normal,sun) * vec4(.8,.8,.9,1);
	// FragColor = vec4(normal,1);
}