package com.marko.snake.game;

import com.marko.snake.internal.Vector2D;

public class Apple {

    public Vector2D coords;

    public void generateCoords(Snake snake, int width, int height) {
        int x;
        int y;
        Vector2D v;

        do {
            x = (int) (Math.random() * width);
            y = (int) (Math.random() * height);
            v = new Vector2D(x, y);
        } while (snake.bodyCoordinates.contains(v));

        coords = v;
    }
}
