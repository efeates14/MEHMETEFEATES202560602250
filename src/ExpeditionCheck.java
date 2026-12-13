public class ExpeditionCheck {

    public static void main(String[] args) {
        int failures = 0;

        // a new object has the starting values.
        Expedition fresh = new Expedition();
        failures += check(hasStatus(fresh, "NOT_STARTED"), "new object status is NOT_STARTED");
        failures += check(fresh.getRow() == -1 && fresh.getColumn() == -1, "new object position is (-1, -1)");
        failures += check(fresh.getEnergy() == 0 && fresh.getMoves() == 0 && fresh.getScore() == 0,
                "new object energy, moves and score are 0");
        failures += check(fresh.getMap().length == 0, "new object map is 0 by 0");

        // two Expedition objects do not share state
        Expedition a = new Expedition();
        Expedition b = new Expedition();
        a.startNewGame(5, 5);
        b.startNewGame(12, 8);
        a.move("D");
        failures += check(a.getMoves() == 1 && b.getMoves() == 0, "moving a does not change moves of b");
        failures += check(b.getRow() == 0 && b.getColumn() == 0, "moving a does not change position of b");
        failures += check(a.getMaxEnergy() == 100 && b.getMaxEnergy() == 384, "each object has its own max energy");
        failures += check(a.getMap().length == 5 && b.getMap().length == 12 && b.getMap()[0].length == 8,
                "each object has its own map size");

        // getMap returns a safe copy
        char[][] copy = a.getMap();
        copy[0][0] = 'Z';
        copy[1] = new char[5];
        char[][] again = a.getMap();
        failures += check(again[0][0] == 'S', "changing a cell of the copy does not change the game");
        failures += check(again[1].length == 5 && again[1][0] != 0, "replacing a row of the copy does not change the game");
        failures += check(a.getMap() != a.getMap(), "every getMap call returns a new array");

        // the generated map has the right tiles
        Expedition counted = new Expedition();
        counted.startNewGame(7, 9);
        char[][] terrain = counted.getMap();
        failures += check(terrain[0][0] == 'S', "start is at [0][0]");
        failures += check(MapGenerator.countTiles(terrain, 'S', 7, 9) == 1, "exactly 1 start");
        failures += check(MapGenerator.countTiles(terrain, 'X', 7, 9) == 1, "exactly 1 exit");
        failures += check(MapGenerator.countTiles(terrain, 'R', 7, 9) == 3, "exactly 3 relics");
        failures += check(MapGenerator.countTiles(terrain, 'H', 7, 9) == 3, "exactly 3 hazards");
        failures += check(MapGenerator.countTiles(terrain, 'C', 7, 9) == 1, "exactly 1 supply cache");
        failures += check(MapGenerator.countTiles(terrain, '@', 7, 9) == 0, "player @ is not stored in the map");
        failures += check(counted.getRequiredRelics() == 3, "required relics is 3");

        // invalid sizes return false and change nothing
        int movesBefore = a.getMoves();
        int rowBefore = a.getRow();
        int energyBefore = a.getEnergy();
        int statusBefore = resultCode(a.getStatus());
        failures += check(!a.startNewGame(4, 5), "4 rows is rejected");
        failures += check(!a.startNewGame(5, 13), "13 columns is rejected");
        failures += check(a.getMoves() == movesBefore && a.getRow() == rowBefore && a.getEnergy() == energyBefore,
                "rejected new game leaves the old game unchanged");
        failures += check(a.getMap().length == 5 && resultCode(a.getStatus()) == statusBefore,
                "rejected new game keeps old map and status");

        // a new game fully resets the state
        a.move("R");
        a.move("D");
        failures += check(a.startNewGame(6, 7), "6x7 game starts");
        failures += check(a.getRow() == 0 && a.getColumn() == 0, "new game: position is (0, 0)");
        failures += check(a.getMoves() == 0 && a.getCollectedRelics() == 0, "new game: moves and relics are 0");
        failures += check(a.getEnergy() == 168 && a.getMaxEnergy() == 168, "new game: energy is 4 * 6 * 7");
        failures += check(a.getMap().length == 6 && a.getMap()[0].length == 7, "new game: map is 6x7");
        failures += check(hasStatus(a, "ACTIVE"), "new game: status is ACTIVE");

        //gameplay from Stage 2 still works
        failures += check(sameResult(a.move("U"), "BLOCKED"), "moving up from the start is BLOCKED");
        failures += check(a.getMoves() == 0 && a.getEnergy() == 168, "BLOCKED move changes nothing");
        failures += check(sameResult(a.move("x"), "INVALID_COMMAND"), "unknown direction is INVALID_COMMAND");
        failures += check(sameResult(fresh.move("D"), "NOT_ACTIVE"), "move before starting is NOT_ACTIVE");

        System.out.println();
        if (failures == 0) {
            System.out.println("All checks passed.");
        } else {
            System.out.println(failures + " check(s) failed.");
        }
    }

    // prints the result of one check. Returns 1 if it failed, 0 if it passed
    public static int check(boolean passed, String name) {
        if (passed) {
            System.out.println("PASS  " + name);
            return 0;
        }
        System.out.println("FAIL  " + name);
        return 1;
    }

    // true if the game has the expected status.
    public static boolean hasStatus(Expedition game, String expected) {
        return sameResult(game.getStatus(), expected);
    }

    public static boolean sameResult(String first, String second) {
        return resultCode(first) == resultCode(second);
    }

    public static int resultCode(String word) {
        switch (word) {
            case "NOT_STARTED":
                return 1;
            case "ACTIVE":
                return 2;
            case "VICTORY":
                return 3;
            case "DEFEAT":
                return 4;
            case "ABANDONED":
                return 5;
            case "MOVED":
                return 6;
            case "BLOCKED":
                return 7;
            case "INVALID_COMMAND":
                return 8;
            case "NOT_ACTIVE":
                return 9;
            default:
                return 0;
        }
    }
}