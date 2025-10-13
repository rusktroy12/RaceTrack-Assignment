Racetrack.java
 * Troy Rusk
 * 10/12/2025
 * 
 * Reads a text file representing a racetrack, generates a "weight map"
 * based on the structure of the track, and can print both the raw track
 * and the weights along with the track's dimensions.
 *
 *  format:
 *   - The file is a rectangle of characters.
 *   - '#': wall/obstacle (not drivable)
 *   - '.': drivable track tile
 *   - 'S': start (drivable)
 *   - 'F': finish (drivable)
 *
 * Weight-generation rule (simple & explainable):
 *   For each drivable cell ('.', 'S', 'F'), the weight is:
 *     weight = 1 + number_of_adjacent_walls
 *   where "adjacent" uses 4-neighborhood (up, down, left, right).
 *   Walls ('#') are assigned -1 in the weight map.
 *
 *   Intuition: tighter corridors (more walls touching) receive larger
 *   weights to indicate constrained movement; open track (fewer walls)
 *   receives smaller weights.
 *   - The class is self-contained and does not depend on external libraries.
 */
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class Racetrack {

    private char[][] grid;     // raw track characters
    private int[][] weights;   // computed weight map
    private int rows;
    private int cols;

    /**
     * Loads a racetrack from a text file.
     */
    public void loadFromFile(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            // Read all lines first to determine dimensions
            java.util.List<String> lines = new java.util.ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.endsWith("\n")) line = line.substring(0, line.length()-1);
                lines.add(line);
            }

            if (lines.isEmpty()) {
                throw new IOException("Empty track file: " + path);
            }

            this.rows = lines.size();
            this.cols = lines.get(0).length();
           
            for (String s : lines) {
                if (s.length() != this.cols) {
                    throw new IOException("Non-rectangular track file. Expected width " + this.cols + " but found " + s.length());
                }
            }

            this.grid = new char[rows][cols];
            for (int r = 0; r < rows; r++) {
                this.grid[r] = lines.get(r).toCharArray();
            }
           
            this.weights = new int[rows][cols];
            for (int r = 0; r < rows; r++) {
                Arrays.fill(this.weights[r], 0);
            }
        }
    }

    /**
     * Computes the weight map according to the rule:
     *   - drivable cells ('.', 'S', 'F'): 1 + number of adjacent walls (4-neighborhood)
     */
    public void generateWeights() {
        if (grid == null) throw new IllegalStateException("Track not loaded. Call loadFromFile() first.");
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char ch = grid[r][c];
                if (ch == '#') {
                    weights[r][c] = -1;
                } else {
                    int adjWalls = 0;
                    // up
                    if (isWall(r - 1, c)) adjWalls++;
                    // down
                    if (isWall(r + 1, c)) adjWalls++;
                    // left
                    if (isWall(r, c - 1)) adjWalls++;
                    // right
                    if (isWall(r, c + 1)) adjWalls++;
                    weights[r][c] = 1 + adjWalls;
                }
            }
        }
    }

    private boolean isWall(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) return true; // treat out-of-bounds as walls
        return grid[r][c] == '#';
    }

   
    public int getRows() { return rows; }

    
    public int getCols() { return cols; }

   
    public void printTrack() {
        System.out.println("Track (" + rows + " x " + cols + "):");
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                System.out.print(grid[r][c]);
            }
            System.out.println();
        }
    }

    /** Prints the weight map in aligned columns. */
    public void printWeights() {
        System.out.println("Weight Map (-1 is wall):");
        for (int r = 0; r < rows; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < cols; c++) {
              
                sb.append(String.format("%3d", weights[r][c]));
            }
            System.out.println(sb.toString());
        }
    }

    /** Convenience method: loads, generates weights, and prints everything. */
    public void displayAll(String path) {
        try {
            loadFromFile(path);
            generateWeights();
            printTrack();
            System.out.println();
            printWeights();
        } catch (IOException e) {
            System.err.println("Error reading track: " + e.getMessage());
        }
    }
}
