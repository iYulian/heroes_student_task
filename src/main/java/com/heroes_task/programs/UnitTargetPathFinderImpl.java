package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;

    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        boolean[][] blocked = getBlocked(existingUnitList, startX, startY, targetX, targetY);
        boolean[][] visited = getVisited(startX, startY);
        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> pathQueue = getPathQueue(startX, startY);

        while (!pathQueue.isEmpty()) {
            Edge current = pathQueue.poll();
            int x = current.getX();
            int y = current.getY();

            if (x == targetX && y == targetY) {
                return restorePath(current, previous);
            }

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }

                    int nextX = x + dx;
                    int nextY = y + dy;

                    if (isUnavailable(nextX, nextY, blocked, visited)) {
                        continue;
                    }

                    visited[nextX][nextY] = true;
                    previous[nextX][nextY] = current;

                    pathQueue.add(new Edge(nextX, nextY));
                }
            }
        }
        return Collections.emptyList();
    }

    private static boolean[][] getBlocked(List<Unit> existingUnitList, int startX, int startY, int targetX, int targetY) {
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        blocked[startX][startY] = false;
        blocked[targetX][targetY] = false;
        return blocked;
    }

    private static boolean[][] getVisited(int startX, int startY) {
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        visited[startX][startY] = true;
        return visited;
    }

    private static Queue<Edge> getPathQueue(int startX, int startY) {
        Queue<Edge> pathQueue = new ArrayDeque<>();
        pathQueue.add(new Edge(startX, startY));
        return pathQueue;
    }

    private static boolean isUnavailable(int nextX, int nextY, boolean[][] blocked, boolean[][] visited) {
        if (nextX < 0 || nextX >= WIDTH || nextY < 0 || nextY >= HEIGHT) {
            return true;
        }
        return blocked[nextX][nextY] || visited[nextX][nextY];
    }

    private List<Edge> restorePath(Edge current, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}
