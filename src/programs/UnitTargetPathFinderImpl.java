package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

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
        if (attackUnit == null || targetUnit == null) {
            return Collections.emptyList();
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                    int ux = unit.getxCoordinate();
                    int uy = unit.getyCoordinate();
                    if (ux >= 0 && ux < WIDTH && uy >= 0 && uy < HEIGHT) {
                        blocked[ux][uy] = true;
                    }
                }
            }
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (startX == targetX && startY == targetY) {
            return Collections.singletonList(new Edge(startX, startY));
        }

        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        int[][] prevX = new int[WIDTH][HEIGHT];
        int[][] prevY = new int[WIDTH][HEIGHT];
        for (int i = 0; i < WIDTH; i++) {
            Arrays.fill(prevX[i], -1);
            Arrays.fill(prevY[i], -1);
        }

        Queue<int[]> queue = new ArrayDeque<>();
        queue.offer(new int[]{startX, startY});
        visited[startX][startY] = true;

        boolean found = false;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int x = cur[0];
            int y = cur[1];

            if (x == targetX && y == targetY) {
                found = true;
                break;
            }

            for (int[] dir : DIRECTIONS) {
                int nx = x + dir[0];
                int ny = y + dir[1];

                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT) continue;
                if (visited[nx][ny] || blocked[nx][ny]) continue;

                visited[nx][ny] = true;
                prevX[nx][ny] = x;
                prevY[nx][ny] = y;
                queue.offer(new int[]{nx, ny});
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        List<Edge> path = new ArrayList<>();
        int curX = targetX;
        int curY = targetY;
        while (true) {
            path.add(new Edge(curX, curY));
            if (curX == startX && curY == startY) break;
            int px = prevX[curX][curY];
            int py = prevY[curX][curY];
            if (px == -1 || py == -1) break;
            curX = px;
            curY = py;
        }

        Collections.reverse(path);
        return path;
    }
}