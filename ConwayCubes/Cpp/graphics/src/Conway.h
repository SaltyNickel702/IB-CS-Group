#include <iostream>
#include <vector>
#include <sstream>
#include <glm/glm.hpp>

using namespace std;


template <typename T>
struct Grid {
	Grid (glm::vec3 d, T f) : g(d.x, vector<vector<T>>(d.y, vector<T>(d.z,f))) {
		
	}
	Grid (glm::vec3 d, Grid<T> copy, glm::vec3 offset, T padding) : Grid(d, padding) {
		glm::vec3 cd = copy.dim();
		for (int x = 0; x < cd.x; x++) {
			for (int y = 0; y < cd.y; y++) {
				for (int z = 0; z < cd.z; z++) {
					set(glm::vec3(x,y,z) + offset, copy.get(glm::vec3(x,y,z)));
				}
			}
		}
	}
	Grid () : Grid(glm::vec3(0,0,0), static_cast<T>(0)) {};

	glm::vec3 dim() { return glm::vec3(g.size(),g.at(0).size(),g.at(0).at(0).size()); };

	void set(glm::vec3 p, T val) {g.at(p.x).at(p.y).at(p.z) = val;};
	T get (glm::vec3 p) { return g.at(p.x).at(p.y).at(p.z); };

	void trim() { // Gemini made this
		if (g.empty() || g[0].empty() || g[0][0].empty()) return;

		glm::vec3 d = dim();
		int minX = d.x, minY = d.y, minZ = d.z;
		int maxX = -1,  maxY = -1,  maxZ = -1;

		for (int x = 0; x < d.x; x++) {
			for (int y = 0; y < d.y; y++) {
				for (int z = 0; z < d.z; z++) {
					if (g[x][y][z]) {
						if (x < minX) minX = x;
						if (x > maxX) maxX = x;
						if (y < minY) minY = y;
						if (y > maxY) maxY = y;
						if (z < minZ) minZ = z;
						if (z > maxZ) maxZ = z;
					}
				}
			}
		}

		// Entire grid is empty
		if (maxX == -1) {
			g.clear();
			return;
		}

		// Already trimmed
		if (minX == 0 && maxX == d.x - 1 &&
			minY == 0 && maxY == d.y - 1 &&
			minZ == 0 && maxZ == d.z - 1) {
			return;
		}

		int nx = maxX - minX + 1;
		int ny = maxY - minY + 1;
		int nz = maxZ - minZ + 1;

		vector<vector<vector<T>>> trimmed(nx, vector<vector<T>>(ny, vector<T>(nz)));
		for (int x = 0; x < nx; x++) {
			for (int y = 0; y < ny; y++) {
				for (int z = 0; z < nz; z++) {
					trimmed[x][y][z] = g[x + minX][y + minY][z + minZ];
				}
			}
		}

		g = std::move(trimmed);
	}


	private:
		vector<vector<vector<T>>> g;
};


struct Space {
	Space(string inp) {
		vector<string> lines;
		stringstream ss(inp);
		string line;

		while (getline(ss, line)) {
			if (!line.empty() && line.back() == '\r') line.pop_back();
			if (!line.empty()) lines.push_back(line);
		}

		if (lines.empty()) return;

		int height = lines.size();
		int width = lines[0].size();
		spc = Grid<bool>(glm::vec3(width, height, 1), false);

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				spc.set(glm::vec3(x, y, 0), lines[y][x] == '#');
			}
		}
	}
	
	bool get(glm::vec3 p) {
		glm::vec3 dim = spc.dim();
		if (p.x >= 0 && p.y >= 0 && p.z >= 0 && p.x < dim.x && p.y < dim.y && p.z < dim.z) {
			return spc.get(p);
		}
		return false;
	}

	void iterate () {
		glm::vec3 dimOld = spc.dim();
		glm::vec3 dimNew = dimOld + glm::vec3(2,2,2);
		glm::vec3 off = glm::vec3(1,1,1);

		vector<glm::vec3> checks = {
			// 6 Face-adjacent neighbors
			glm::vec3(1,0,0),
			glm::vec3(-1,0,0),
			glm::vec3(0,1,0),
			glm::vec3(0,-1,0),
			glm::vec3(0,0,1),
			glm::vec3(0,0,-1),

			// 12 Edge-adjacent neighbors
			glm::vec3(1,1,0),
			glm::vec3(1,-1,0),
			glm::vec3(-1,1,0),
			glm::vec3(-1,-1,0),
			glm::vec3(1,0,1),
			glm::vec3(1,0,-1),
			glm::vec3(-1,0,1),
			glm::vec3(-1,0,-1),
			glm::vec3(0,1,1),
			glm::vec3(0,1,-1),
			glm::vec3(0,-1,1),
			glm::vec3(0,-1,-1),

			// 8 Corner-adjacent neighbors
			glm::vec3(1,1,1),
			glm::vec3(1,1,-1),
			glm::vec3(1,-1,1),
			glm::vec3(1,-1,-1),
			glm::vec3(-1,1,1),
			glm::vec3(-1,1,-1),
			glm::vec3(-1,-1,1),
			glm::vec3(-1,-1,-1)
		};

		Grid<bool> newSpc(dimNew, false);

		for (int x = -1; x <= dimOld.x; x++) {
			for (int y = -1; y <= dimOld.y; y++) {
				for (int z = -1; z <= dimOld.z; z++) {
					int sum = 0;
					glm::vec3 p(x,y,z);
					for (glm::vec3 v : checks) {
						sum += get(v + p);
					}
					bool cur = get(p);
					if (cur) {
						newSpc.set(p + off, (sum == 2 || sum == 3));
					} else {
						newSpc.set(p + off, (sum == 3));
					}
				}
			}
		}

		newSpc.trim();

		spc = newSpc;
	}

	vector<glm::vec3> output () {
		glm::vec3 dim = spc.dim();

		vector<glm::vec3> v;

		for (int z = 0; z < dim.z; z++) {
			string s;
			for (int y = 0; y < dim.y; y++) {
				for (int x = 0; x < dim.x; x++) {
					if (get(glm::vec3(x,y,z))) v.push_back(glm::vec3(x,y,z));
				}
			}
		}

		return v;
	}

	glm::vec3 dim() { return spc.dim(); };

	private:
		Grid<bool> spc;
};