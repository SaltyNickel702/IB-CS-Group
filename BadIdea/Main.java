import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {
    public static int gridSize = 7;
    public static boolean[][][] grid = new boolean[gridSize][gridSize][gridSize];
    public static boolean[][][] nextGrid;

    private final Group worldGroup = new Group();
    private final Group cellsGroup = new Group();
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

        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-650);
        camera.setNearClip(0.1);
        camera.setFarClip(2000.0);
        scene.setCamera(camera);

        initMouseControl(scene);

        renderGrid();

        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(800), event -> {
            stepSimulation();
            renderGrid();
        }));
        timeline.setCycleCount(6); 
        timeline.play();

        primaryStage.setTitle("3D Conway Cubes Simulation (Drag to Rotate)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void renderGrid() {
        cellsGroup.getChildren().clear();

        PhongMaterial aliveMaterial = new PhongMaterial(Color.CORNFLOWERBLUE);
        aliveMaterial.setSpecularColor(Color.WHITE);

        double offset = (gridSize - 1) * SPACING / 2.0;

        for (int x = 0; x < gridSize; x++) {
            for (int y = 0; y < gridSize; y++) {
                for (int z = 0; z < gridSize; z++) {
                    if (grid[x][y][z]) {
                        Box cube = new Box(CELL_SIZE, CELL_SIZE, CELL_SIZE);
                        cube.setMaterial(aliveMaterial);
                        cube.setTranslateX(x * SPACING - offset);
                        cube.setTranslateY(y * SPACING - offset);
                        cube.setTranslateZ(z * SPACING - offset);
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


    public static void stepSimulation() {
        nextGrid = new boolean[gridSize][gridSize][gridSize];
        updateAllCells();
        grid = nextGrid;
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

    public static void main(String[] args) {
        launch(args);
    }
}