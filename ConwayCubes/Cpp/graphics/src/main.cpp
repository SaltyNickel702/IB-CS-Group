#include "Render.h"
#include "Conway.h"


Render* r;
Render::Scene* s;
Render::Shader* sh;
vector<glm::vec3> cubes;
Render::Camera::Perspective cam;

Space* spc;

int main () {
	r = new Render(1800,1200,"Conway's Cubes");
	s = new Render::Scene("scene1", *r);
	sh = new Render::Shader("vert.glsl","frag.glsl",*r);


	spc = new Space(R"(.#.
..#
###)");

	cam.fov = 70.0f;
	cam.near = 0.1f;
	cam.far = 100.0f;
	cam.aspectRatio = 2.0f;

	Render::Mesh cube(*r);
	cube.vertexComp(vector<unsigned int>{3,3}); //pos, uv
	cube.vertices(vector<float>{
		// Front (+Z)
		-0.5,-0.5,0.5,  0,0,1,
		0.5,-0.5,0.5,   0,0,1,
		0.5,0.5,0.5,    0,0,1,
		-0.5,0.5,0.5,   0,0,1,

		// Back (-Z)
		0.5,-0.5,-0.5,  0,0,-1,
		-0.5,-0.5,-0.5, 0,0,-1,
		-0.5,0.5,-0.5,  0,0,-1,
		0.5,0.5,-0.5,   0,0,-1,

		// Right (+X)
		0.5,-0.5,0.5,   1,0,0,
		0.5,-0.5,-0.5,  1,0,0,
		0.5,0.5,-0.5,   1,0,0,
		0.5,0.5,0.5,    1,0,0,

		// Left (-X)
		-0.5,-0.5,-0.5, -1,0,0,
		-0.5,-0.5,0.5,  -1,0,0,
		-0.5,0.5,0.5,   -1,0,0,
		-0.5,0.5,-0.5,  -1,0,0,

		// Top (+Y)
		-0.5,0.5,0.5,   0,1,0,
		0.5,0.5,0.5,    0,1,0,
		0.5,0.5,-0.5,   0,1,0,
		-0.5,0.5,-0.5,  0,1,0,

		// Bottom (-Y)
		-0.5,-0.5,-0.5, 0,-1,0,
		0.5,-0.5,-0.5,  0,-1,0,
		0.5,-0.5,0.5,   0,-1,0,
		-0.5,-0.5,0.5,  0,-1,0
	});
	cube.indices(vector<unsigned int>{
		// Front (+Z)
		0,1,2,
		0,2,3,

		// Back (-Z)
		4,5,6,
		4,6,7,

		// Right (+X)
		8,9,10,
		8,10,11,

		// Left (-X)
		12,13,14,
		12,14,15,

		// Top (+Y)
		16,17,18,
		16,18,19,

		// Bottom (-Y)
		20,21,22,
		20,22,23
	});

	Render::TickFunc draw(*r);
	draw.permanent.store(true);
	draw.f = [&]() {
		if (glfwGetKey(r->window, GLFW_KEY_ESCAPE)) {
			r->running.store(false);
			return;
		};
		if (!cube.isLoaded()) return;

		glUseProgram(sh->ID);
		glEnable(GL_DEPTH_TEST);

		glUniformMatrix4fv(glGetUniformLocation(sh->ID, "viewMat"), 1, GL_FALSE, glm::value_ptr(cam.getTransform())); 
		glUniformMatrix4fv(glGetUniformLocation(sh->ID, "screenMat"), 1, GL_FALSE, glm::value_ptr(cam.getPerspective()));
		GLint worldMatUniform = glGetUniformLocation(sh->ID, "worldMat");

		glBindVertexArray(cube.VAO);
		for (glm::vec3 v : cubes) {
			cube.pos = v;

			glUniformMatrix4fv(worldMatUniform, 1, GL_FALSE, glm::value_ptr(cube.getTransform()));

			glDrawElements(GL_TRIANGLES, cube.totalIndices(), GL_UNSIGNED_INT, 0);
		}
		glBindVertexArray(0);
	};

	s->loadFunc = [&]() {
		cube.updateBuffer();
	};

	s->addAsset(sh);
	s->addAsset(&draw);
	s->addAsset(&cube);

	r->setScene(s);

	r->running.store(true);

	while (r->running.load()) {
		cubes = spc->output();

		glm::vec3 d = spc->dim();
		cam.pos = glm::normalize(d) * glm::length(d*0.5f) * 2.3f;
		if (glm::length(d) > 0)
			cam.rot = glm::quatLookAtLH(-glm::normalize(d), glm::vec3(0, 1, 0));		

		std::this_thread::sleep_for(1s);
		spc->iterate();
	}
	

	if (r->Thread->joinable()) r->Thread->join();
}