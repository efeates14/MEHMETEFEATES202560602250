import java.util.Random;

public class MapGenerator {

    // creates a new map with S at [0][0] 1 exit 3 relics 3 hazards and 1 cache
    public static char[][] generate(int numRows, int numCols) {
        char[][] grid = new char[numRows][numCols];
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                grid[r][c] = '.';
            }
        }
        grid[0][0] = 'S';

        Random rand = new Random(System.currentTimeMillis());

        placeRandomly(grid, rand, 'X', numRows, numCols);
        for (int i = 0; i < 3; i++) {
            placeRandomly(grid, rand, 'R', numRows, numCols);
        }
        for (int i = 0; i < 3; i++) {
            placeRandomly(grid, rand, 'H', numRows, numCols);
        }
        placeRandomly(grid, rand, 'C', numRows, numCols);

        return grid;
    }

    public static void placeRandomly(char[][] grid, Random rand, char symbol, int numRows, int numCols) {
        int r = rand.nextInt(numRows);
        int c = rand.nextInt(numCols);
        while (grid[r][c] != '.') {
            r = rand.nextInt(numRows);
            c = rand.nextInt(numCols);
        }
        grid[r][c] = symbol;
    }

    // counts how many cells of the map contain the given symbol
    public static int countTiles(char[][] grid, char symbol, int numRows, int numCols) {
        int count = 0;
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                if (grid[r][c] == symbol) {
                    count++;
                }
            }
        }
        return count;
    }
}