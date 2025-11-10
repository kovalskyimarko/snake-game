package com.marko.snake.game;

import com.marko.snake.internal.Vector2D;

public class Map {

    public static final int WIDTH = 20;  // the x-axis of the grid is going from 0 to 19
    public static final int HEIGHT = 20; // the y-axis of the grid is going from 0 to 19

    public static final int EMPTY = 0;
    public static final int SNAKE = 1;
    public static final int APPLE = 2;

    private final int[][] map = new int[HEIGHT][WIDTH];

    public void init() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                map[y][x] = EMPTY;
            }
        }
    }

    public void clear(Snake snake) {
        snake.bodyCoordinates.forEach(v -> setCellAt(v, EMPTY));
    }

    public int getCellAt(Vector2D v) {
        return map[v.y][v.x];
    }

    public void setCellAt(Vector2D v, int cell) {
        map[v.y][v.x] = cell;
    }

    public void drawSnake(Snake snake) {
        snake.bodyCoordinates.forEach(v -> setCellAt(v, SNAKE));
    }

    /*
    public void printMap() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (map[y][x] == EMPTY) {
                    System.out.print('*');
                }

                else if (map[y][x] == SNAKE) {
                    System.out.print('X');
                }

                else if (map[y][x] == APPLE) {
                    System.out.print('O');
                }
            }
            System.out.println();
        }
    }
     */
}
