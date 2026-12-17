import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;

public class Main extends Application {
    public static int sizeX = 7;
    public static int sizeY = 7;
    public static int sizeZ = 7;

    public static boolean[][][] grid = new boolean[sizeX][sizeY][sizeZ];
    public static boolean[][][] nextGrid;
    private int currentStep = 0;

    private final Group worldGroup = new Group();
    private final Group cellsGroup = new Group();
    private PerspectiveCamera camera;
    private static final double CELL_SIZE = 35.0;
    private static final double SPACING = 42.0;

    private double anchorX, anchorY;
    private double anchorAngleX = 25;
    private double anchorAngleY = -35;
    private final Rotate rotateX = new Rotate(25, Rotate.X_AXIS);
    private final Rotate rotateY = new Rotate(-35, Rotate.Y_AXIS);

    @Override
    public void start(Stage primaryStage) {
        grid[3][2][3] = true;
        grid[4][3][3] = true;
        grid[2][4][3] = true;
        grid[3][4][3] = true;
        grid[4][4][3] = true;

        worldGroup.getChildren().add(cellsGroup);
        worldGroup.getTransforms().addAll(rotateX, rotateY);

        PointLight light1 = new PointLight(Color.WHITE);
        light1.setTranslateX(-300);
        light1.setTranslateY(-300);
        light1.setTranslateZ(-500);
        worldGroup.getChildren().add(light1);

        Scene scene = new Scene(worldGroup, 800, 600, true, SceneAntialiasing.BALANCED);
        scene.setFill(Color.rgb(25, 28, 36));

        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(5000.0);
        scene.setCamera(camera);

        initMouseControl(scene);

        renderGrid();
        updateTitle(primaryStage);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                stepSimulation();
                currentStep++;
                renderGrid();
                updateTitle(primaryStage);
            }
        });

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void updateTitle(Stage stage) {
        stage.setTitle(String.format(
            "Conway Cubes",
            currentStep, sizeX, sizeY, sizeZ
        ));
    }

    private void renderGrid() {
        cellsGroup.getChildren().clear();

        int maxDim = Math.max(sizeX, Math.max(sizeY, sizeZ));
        camera.setTranslateZ(-maxDim * SPACING * 2.2);

        PhongMaterial aliveMaterial = new PhongMaterial(Color.CORNFLOWERBLUE);
        aliveMaterial.setSpecularColor(Color.WHITE);

        double offsetX = (sizeX - 1) * SPACING / 2.0;
        double offsetY = (sizeY - 1) * SPACING / 2.0;
        double offsetZ = (sizeZ - 1) * SPACING / 2.0;

        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    if (grid[x][y][z]) {
                        Box cube = new Box(CELL_SIZE, CELL_SIZE, CELL_SIZE);
                        cube.setMaterial(aliveMaterial);
                        cube.setTranslateX(x * SPACING - offsetX);
                        cube.setTranslateY(y * SPACING - offsetY);
                        cube.setTranslateZ(z * SPACING - offsetZ);
                        cellsGroup.getChildren().add(cube);
                    }
                }
            }
        }
    }

    private void initMouseControl(Scene scene) {
        scene.setOnMousePressed(event -> {
            anchorX = event.getSceneX();
            anchorY = event.getSceneY();
            anchorAngleX = rotateX.getAngle();
            anchorAngleY = rotateY.getAngle();
        });

        scene.setOnMouseDragged(event -> {
            rotateX.setAngle(anchorAngleX - (anchorY - event.getSceneY()) * 0.5);
            rotateY.setAngle(anchorAngleY + (anchorX - event.getSceneX()) * 0.5);
        });
    }


    public static void expandIfNeeded() {
        boolean growNegX = false, growPosX = false;
        boolean growNegY = false, growPosY = false;
        boolean growNegZ = false, growPosZ = false;

        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    if (grid[x][y][z]) {
                        if (x == 0) growNegX = true;
                        if (x == sizeX - 1) growPosX = true;
                        if (y == 0) growNegY = true;
                        if (y == sizeY - 1) growPosY = true;
                        if (z == 0) growNegZ = true;
                        if (z == sizeZ - 1) growPosZ = true;
                    }
                }
            }
        }

        if (!growNegX && !growPosX && !growNegY && !growPosY && !growNegZ && !growPosZ) {
            return;
        }

        int newSizeX = sizeX + (growNegX ? 1 : 0) + (growPosX ? 1 : 0);
        int newSizeY = sizeY + (growNegY ? 1 : 0) + (growPosY ? 1 : 0);
        int newSizeZ = sizeZ + (growNegZ ? 1 : 0) + (growPosZ ? 1 : 0);

        int shiftX = growNegX ? 1 : 0;
        int shiftY = growNegY ? 1 : 0;
        int shiftZ = growNegZ ? 1 : 0;

        boolean[][][] expanded = new boolean[newSizeX][newSizeY][newSizeZ];
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    expanded[x + shiftX][y + shiftY][z + shiftZ] = grid[x][y][z];
                }
            }
        }

        grid = expanded;
        sizeX = newSizeX;
        sizeY = newSizeY;
        sizeZ = newSizeZ;
    }

    public static void stepSimulation() {
        expandIfNeeded();

        nextGrid = new boolean[sizeX][sizeY][sizeZ];
        updateAllCells();
        grid = nextGrid;
    }

    public static void updateAllCells() {
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    updateCell(x, y, z);
                }
            }
        }
    }

    public static void updateCell(int x, int y, int z) {
        if (x < 0 || x >= sizeX || y < 0 || y >= sizeY || z < 0 || z >= sizeZ) {
            throw new IllegalArgumentException("Coordinates out of bounds");
        }
        int aliveNeighbors = countAliveNeighbors(x, y, z);
        if (grid[x][y][z]) {
            nextGrid[x][y][z] = (aliveNeighbors == 2 || aliveNeighbors == 3);
        } else {
            nextGrid[x][y][z] = (aliveNeighbors == 3);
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
                    if (nx >= 0 && nx < sizeX && ny >= 0 && ny < sizeY && nz >= 0 && nz < sizeZ) {
                        if (grid[nx][ny][nz]) {
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }

    public static void main(String[] args) {
        launch(args);
    }
}