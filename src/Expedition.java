import java.util.Random;

public class Expedition {

    private char[][] map;
    private int rows;
    private int cols;
    private int row;
    private int column;
    private int energy;
    private int maxEnergy;
    private int collectedRelics;
    private int requiredRelics;
    private int moves;
    private String status;

    public Expedition() {
        map = new char[0][0];
        rows = 0;
        cols = 0;
        row = -1;
        column = -1;
        energy = 0;
        maxEnergy = 0;
        collectedRelics = 0;
        requiredRelics = 0;
        moves = 0;
        status = "NOT_STARTED";
    }

    public boolean startNewGame(int numRows, int numCols) {
        if (numRows < 5 || numRows > 12 || numCols < 5 || numCols > 12) {
            return false;
        }


        map = new char[numRows][numCols];
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                map[r][c] = '.';
            }
        }
        map[0][0] = 'S';

        Random rand = new Random(System.currentTimeMillis());


        placeRandomly(rand, 'X', numRows, numCols);
        for (int i = 0; i < 3; i++) {
            placeRandomly(rand, 'R', numRows, numCols);
        }
        for (int i = 0; i < 3; i++) {
            placeRandomly(rand, 'H', numRows, numCols);
        }
        placeRandomly(rand, 'C', numRows, numCols);

        rows = numRows;
        cols = numCols;
        row = 0;
        column = 0;
        maxEnergy = 4 * numRows * numCols;
        energy = maxEnergy;
        collectedRelics = 0;
        requiredRelics = countTiles(map, 'R', numRows, numCols);
        moves = 0;
        status = "ACTIVE";
        return true;
    }
    private void placeRandomly(Random rand, char symbol, int numRows, int numCols) {
        int r = rand.nextInt(numRows);
        int c = rand.nextInt(numCols);
        while (map[r][c] != '.') {
            r = rand.nextInt(numRows);
            c = rand.nextInt(numCols);
        }
        map[r][c] = symbol;
    }
    private int countTiles(char[][] grid, char symbol, int numRows, int numCols) {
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
    public char[][] getMap() {
        char[][] copy = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                copy[r][c] = map[r][c];
            }
        }
        return copy;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics() {
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }

    public String getStatus() {
        return status;
    }

    public int getScore() {

        return 100 * collectedRelics + 5 * energy;
    }

    private boolean isActive() {
        switch (status) {
            case "ACTIVE":
                return true;
            default:
                return false;
        }
    }

    public String move(String direction) {
        if (!isActive()) {
            return "NOT_ACTIVE";
        }
        if (direction == null) {
            return "INVALID_COMMAND";
        }

        int newRow = row;
        int newCol = column;
        switch (direction) {
            case "U":
                newRow = row - 1;
                break;
            case "D":
                newRow = row + 1;
                break;
            case "L":
                newCol = column - 1;
                break;
            case "R":
                newCol = column + 1;
                break;
            default:
                return "INVALID_COMMAND";
        }

        //  a move outside the map changes nothing.
        if (newRow < 0 || newRow >= rows || newCol < 0 || newCol >= cols) {
            return "BLOCKED";
        }

        row = newRow;
        column = newCol;
        moves++;
        energy--;

        // no  energy left: defeat, and the tile effect is not applied
        if (energy == 0) {
            status = "DEFEAT";
            return "DEFEAT";
        }

        char tile = map[row][column];
        switch (tile) {
            case 'R':
                collectedRelics++;
                map[row][column] = '.';
                break;
            case 'H':
                energy = energy - 2;
                break;
            case 'C':
                energy = energy + 5;
                if (energy > maxEnergy) {
                    energy = maxEnergy;
                }
                map[row][column] = '.';
                break;
            default:
                break;
        }

        if (energy <= 0) {
            energy = 0;
            status = "DEFEAT";
            return "DEFEAT";
        }

        // 7. Reaching the exit ends the game.
        if (tile == 'X') {
            if (collectedRelics == requiredRelics) {
                status = "VICTORY";
                return "VICTORY";
            }
            status = "ABANDONED";
            return "ABANDONED";
        }

        return "MOVED";
    }

    public String execute(String command) {
        return "INVALID_COMMAND";
    }

    public String renderMap() {
        String result = "";
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == row && c == column) {
                    result = result + '@';
                } else {
                    result = result + map[r][c];
                }
                if (c < cols - 1) {
                    result = result + ' ';
                }
            }
            if (r < rows - 1) {
                result = result + '\n';
            }
        }
        return result;
    }
}
