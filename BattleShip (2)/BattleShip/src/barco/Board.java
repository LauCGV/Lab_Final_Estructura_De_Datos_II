package barco;


// Board.java
// Lógica del tablero usando una matriz int[][]
// 0 = agua, 1 = barco, 2 = impacto (HIT), 3 = fallo (MISS)
import java.util.*;

public class Board {
    public static final int SIZE = 10;
    private final int[][] grid; // estado visible para el propietario
    private final List<Ship> ships;
    private final Random rand = new Random();

    public Board() {
        this.grid = new int[SIZE][SIZE];
        this.ships = new ArrayList<>();
    }
    

    public int[][] getGrid() { return grid; }
    public List<Ship> getShips() { return ships; }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }
    
    
    // Coloca una lista estándar de barcos: 5,4,3,3,2
    public void autoPlaceFleet() {
        ships.clear();
        for (int i = 0; i < SIZE; i++) Arrays.fill(grid[i], 0);
        int[] lengths = {5,4,3,3,2};
        for (int len : lengths) placeRandomShip(len);
    }

    private void placeRandomShip(int len) {
        boolean placed = false;
        for (int attempts = 0; attempts < 1000 && !placed; attempts++) {
            boolean horizontal = rand.nextBoolean();
            int x = rand.nextInt(SIZE);
            int y = rand.nextInt(SIZE);
            if (canPlace(x, y, len, horizontal)) {
                Ship ship = new Ship(x, y, len, horizontal);
                ships.add(ship);
                for (int[] c : ship.cells()) {
                    grid[c[0]][c[1]] = 1;
                }
                placed = true;
            }
        }
        if (!placed) throw new RuntimeException("No se pudo colocar el barco de longitud " + len);
    }

    private boolean canPlace(int x, int y, int len, boolean horizontal) {
        if (horizontal) {
            if (x + len > SIZE) return false;
            for (int i = 0; i < len; i++) {
                if (grid[x+i][y] != 0) return false;
            }
        } else {
            if (y + len > SIZE) return false;
            for (int i = 0; i < len; i++) {
                if (grid[x][y+i] != 0) return false;
            }
        }
        return true;
    }

    // Resuelve un ataque en (x,y) sobre este tablero (defensor)
    public AttackResult receiveAttack(int x, int y) {
        if (!inBounds(x,y)) return new AttackResult("MISS", x, y, false);
        if (grid[x][y] == 2 || grid[x][y] == 3) {
            // Repetido: lo tratamos como fallo para no dar información extra
            return new AttackResult("MISS", x, y, false);
        }
        if (grid[x][y] == 1) {
            grid[x][y] = 2; // impacto
            // encontrar el barco
            Ship hitShip = null;
            outer: for (Ship s : ships) {
                for (int[] c : s.cells()) {
                    if (c[0] == x && c[1] == y) { hitShip = s; break outer; }
                }
            }
            if (hitShip != null) hitShip.markHit(x, y);
            boolean sunk = hitShip != null && hitShip.isSunk();
            boolean defeated = allSunk();
            if (sunk) {
                return new AttackResult(defeated ? "SUNK_ALL" : "SUNK", x, y, true);
            }
            return new AttackResult("HIT", x, y, false);
        } else {
            grid[x][y] = 3; // fallo
            return new AttackResult("MISS", x, y, false);
        }
    }

    public boolean allSunk() {
        for (Ship s : ships) if (!s.isSunk()) return false;
        return true;
    }

    // Resultado del ataque para codificar/decodificar
    public static class AttackResult {
        public final String type; // MISS, HIT, SUNK, SUNK_ALL
        public final int x, y; 
        public final boolean shipSunk;
        public AttackResult(String type, int x, int y, boolean shipSunk) {
            this.type = type; this.x = x; this.y = y; this.shipSunk = shipSunk;
        }
    }
}
