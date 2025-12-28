package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        List<Edge> path = new ArrayList<>();

        if (attackUnit == null || targetUnit == null || existingUnitList == null) {
            return path;
        }

        if (!isValidCoordinate(attackUnit.getxCoordinate(), attackUnit.getyCoordinate()) ||
            !isValidCoordinate(targetUnit.getxCoordinate(), targetUnit.getyCoordinate())) {
            return path;
        }

        boolean[][] grid = new boolean[WIDTH][HEIGHT];

        for (Unit unit : existingUnitList) {
            if (unit != null && unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                int x = unit.getxCoordinate();
                int y = unit.getyCoordinate();
                if (isValidCoordinate(x, y)) {
                    grid[x][y] = true;
                }
            }
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();

        if (startX == endX && startY == endY) {
            path.add(new Edge(startX, startY));
            return path;
        }

        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        int[][][] parent = new int[WIDTH][HEIGHT][2];

        for (int i = 0; i < WIDTH; i++) {
            for (int j = 0; j < HEIGHT; j++) {
                parent[i][j][0] = -1;
                parent[i][j][1] = -1;
            }
        }

        queue.add(new int[]{startX, startY});
        visited[startX][startY] = true;

        boolean found = false;

        while (!queue.isEmpty() && !found) {
            int[] current = queue.poll();
            int x = current[0];
            int y = current[1];

            for (int[] dir : DIRECTIONS) {
                int newX = x + dir[0];
                int newY = y + dir[1];

                if (isValidCoordinate(newX, newY) && !grid[newX][newY] && !visited[newX][newY]) {
                    visited[newX][newY] = true;
                    parent[newX][newY][0] = x;
                    parent[newX][newY][1] = y;
                    queue.add(new int[]{newX, newY});

                    if (newX == endX && newY == endY) {
                        found = true;
                        break;
                    }
                }
            }
        }

        if (found) {
            int x = endX;
            int y = endY;

            while (x != -1 && y != -1) {
                path.add(new Edge(x, y));
                int prevX = parent[x][y][0];
                int prevY = parent[x][y][1];
                x = prevX;
                y = prevY;
            }

            Collections.reverse(path);
        }

        return path;
    }

    private boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}