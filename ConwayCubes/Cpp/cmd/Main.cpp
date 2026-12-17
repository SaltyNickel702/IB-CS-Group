#include <iostream>
#include <vector>
#include <sstream>

using namespace std;

struct Vec3 {
    int x = 0;
    int y = 0;
    int z = 0;

    // --- Vector-to-Vector Arithmetic ---
    Vec3 operator+(const Vec3& rhs) const {
        return {x + rhs.x, y + rhs.y, z + rhs.z};
    }

    Vec3 operator-(const Vec3& rhs) const {
        return {x - rhs.x, y - rhs.y, z - rhs.z};
    }

    // Unary negation (-v)
    Vec3 operator-() const {
        return {-x, -y, -z};
    }

    // --- Scalar Arithmetic (v * 2, v / 2) ---
    Vec3 operator*(int scalar) const {
        return {x * scalar, y * scalar, z * scalar};
    }

    Vec3 operator/(int scalar) const {
        return {x / scalar, y / scalar, z / scalar};
    }

    // --- Compound Assignment ---
    Vec3& operator+=(const Vec3& rhs) {
        x += rhs.x;
        y += rhs.y;
        z += rhs.z;
        return *this;
    }

    Vec3& operator-=(const Vec3& rhs) {
        x -= rhs.x;
        y -= rhs.y;
        z -= rhs.z;
        return *this;
    }

    Vec3& operator*=(int scalar) {
        x *= scalar;
        y *= scalar;
        z *= scalar;
        return *this;
    }

    Vec3& operator/=(int scalar) {
        x /= scalar;
        y /= scalar;
        z /= scalar;
        return *this;
    }

    // --- Comparison ---
    bool operator==(const Vec3& rhs) const {
        return x == rhs.x && y == rhs.y && z == rhs.z;
    }

    bool operator!=(const Vec3& rhs) const {
        return !(*this == rhs);
    }
};
inline Vec3 operator*(int scalar, const Vec3& v) {
    return {v.x * scalar, v.y * scalar, v.z * scalar};
}
inline std::ostream& operator<<(std::ostream& os, const Vec3& v) {
    os << "(" << v.x << ", " << v.y << ", " << v.z << ")";
    return os;
}

template <typename T>
struct Grid {
	Grid (Vec3 d, T f) : g(d.x, vector<vector<T>>(d.y, vector<T>(d.z,f))) {
		
	}
	Grid (Vec3 d, Grid<T> copy, Vec3 offset, T padding) : Grid(d, padding) {
		Vec3 cd = copy.dim();
		for (int x = 0; x < cd.x; x++) {
			for (int y = 0; y < cd.y; y++) {
				for (int z = 0; z < cd.z; z++) {
					set(Vec3(x,y,z) + offset, copy.get(Vec3(x,y,z)));
				}
			}
		}
	}
	Grid () : Grid(Vec3(0,0,0), static_cast<T>(0)) {};

	Vec3 dim() { return Vec3(g.size(),g.at(0).size(),g.at(0).at(0).size()); };

	void set(Vec3 p, T val) {g.at(p.x).at(p.y).at(p.z) = val;};
	T get (Vec3 p) { return g.at(p.x).at(p.y).at(p.z); };

	void trim() { // Gemini made this
		if (g.empty() || g[0].empty() || g[0][0].empty()) return;

		Vec3 d = dim();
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
		spc = Grid<bool>(Vec3(width, height, 1), false);

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				spc.set(Vec3(x, y, 0), lines[y][x] == '#');
			}
		}
	}
	
	bool get(Vec3 p) {
		Vec3 dim = spc.dim();
		if (p.x >= 0 && p.y >= 0 && p.z >= 0 && p.x < dim.x && p.y < dim.y && p.z < dim.z) {
			return spc.get(p);
		}
		return false;
	}

	void iterate () {
		Vec3 dimOld = spc.dim();
		Vec3 dimNew = dimOld + Vec3(2,2,2);
		Vec3 off = Vec3(1,1,1);

		vector<Vec3> checks = {
			// 6 Face-adjacent neighbors
			Vec3(1,0,0),
			Vec3(-1,0,0),
			Vec3(0,1,0),
			Vec3(0,-1,0),
			Vec3(0,0,1),
			Vec3(0,0,-1),

			// 12 Edge-adjacent neighbors
			Vec3(1,1,0),
			Vec3(1,-1,0),
			Vec3(-1,1,0),
			Vec3(-1,-1,0),
			Vec3(1,0,1),
			Vec3(1,0,-1),
			Vec3(-1,0,1),
			Vec3(-1,0,-1),
			Vec3(0,1,1),
			Vec3(0,1,-1),
			Vec3(0,-1,1),
			Vec3(0,-1,-1),

			// 8 Corner-adjacent neighbors
			Vec3(1,1,1),
			Vec3(1,1,-1),
			Vec3(1,-1,1),
			Vec3(1,-1,-1),
			Vec3(-1,1,1),
			Vec3(-1,1,-1),
			Vec3(-1,-1,1),
			Vec3(-1,-1,-1)
		};

		Grid<bool> newSpc(dimNew, false);

		for (int x = -1; x <= dimOld.x; x++) {
			for (int y = -1; y <= dimOld.y; y++) {
				for (int z = -1; z <= dimOld.z; z++) {
					int sum = 0;
					Vec3 p(x,y,z);
					for (Vec3 v : checks) {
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

	vector<string> output () {
		Vec3 dim = spc.dim();

		vector<string> v;

		for (int z = 0; z < dim.z; z++) {
			string s;
			for (int y = 0; y < dim.y; y++) {
				for (int x = 0; x < dim.x; x++) {
					s.append((get(Vec3(x,y,z)) ? "#" : "."));
				}
				s.append("\n");
			}
			v.push_back(s);
		}

		return v;
	}

	private:
		Grid<bool> spc;
};

int main () {
	Space s(R"(.#.
..#
###)");

	for (string s : s.output()) cout << s << endl;
	cout << endl;

	s.iterate();
	for (string s : s.output()) cout << s << endl;
	cout << endl;

	s.iterate();
	for (string s : s.output()) cout << s << endl;
	cout << endl;
	


	return 0;
}