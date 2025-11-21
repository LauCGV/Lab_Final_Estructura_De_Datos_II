package barco;


// Ship.java
import java.util.*;

public class Ship {
    private final int startX, startY, length;
    private final boolean horizontal;
    private final Set<String> hits = new HashSet<>();

    public Ship(int startX, int startY, int length, boolean horizontal) {
        this.startX = startX;
        this.startY = startY;
        this.length = length;
        this.horizontal = horizontal;
    }

    public List<int[]> cells() {
        List<int[]> list = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            int x = horizontal ? startX + i : startX;
            int y = horizontal ? startY : startY + i;
            list.add(new int[]{x, y});
        }
        return list;
    }

    public void markHit(int x, int y) {
        hits.add(x + "," + y);
    }

    public boolean isSunk() {
        return hits.size() >= length;
    }
}
