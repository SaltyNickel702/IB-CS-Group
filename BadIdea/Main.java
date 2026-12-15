public class Main {
    public static int gridSize = 7;
    public static boolean[][][] grid = new boolean[gridSize][gridSize][gridSize];
    public static boolean[][][] nextGrid = new boolean[gridSize][gridSize][gridSize];

    public static void main(String[] args) {
        grid[3][2][3] = true;
        grid[4][3][3] = true;
        grid[2][4][3] = true;
        grid[3][4][3] = true;
        grid[4][4][3] = true;

        for (int i = 0; i < 6; i++) {
            updateAllCells();
            grid = nextGrid;
        }

    }

    public static void updateAllCells() {
        for (int x = 0; x < gridSize; x++) {
            for (int y = 0; y < gridSize; y++) {
                for (int z = 0; z < gridSize; z++) {
                    updateCell(x, y, z);
                }
            }
        }
    }

    public static void updateCell(int x, int y, int z) {
        if (x < 0 || x >= gridSize || y < 0 || y >= gridSize || z < 0 || z >= gridSize) {
            throw new IllegalArgumentException("Coordinates out of bounds");
        }
        if (grid[x][y][z]) {
            int aliveNeighbors = countAliveNeighbors(x, y, z);
            if (aliveNeighbors < 2 || aliveNeighbors > 3) {
                nextGrid[x][y][z] = false;
            }
        } else {
            int aliveNeighbors = countAliveNeighbors(x, y, z);
            if (aliveNeighbors == 3) {
                nextGrid[x][y][z] = true;
            }
        }
    }

    public static int countAliveNeighbors(int x, int y, int z) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    int nx = x + dx;
                    int ny = y + dy;
                    int nz = z + dz;
                    if (nx >= 0 && nx < gridSize && ny >= 0 && ny < gridSize && nz >= 0 && nz < gridSize) {
                        if (grid[nx][ny][nz]) {
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }
}