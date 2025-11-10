package com.marko.snake.game;

import java.util.LinkedList;

import com.marko.snake.internal.Vector2D;

public class Snake {
    public LinkedList<Vector2D> bodyCoordinates = new LinkedList<>();

    public void moveSnake(Direction direction, boolean grow) {
        Vector2D head = bodyCoordinates.getLast();
        Vector2D newHead = new Vector2D(head.x, head.y);

        switch (direction) {
            case UP:
                newHead.y -= 1;
                break;
            case DOWN:
                newHead.y += 1;
                break;
            case LEFT:
                newHead.x -= 1;
                break;
            case RIGHT:
                newHead.x += 1;
                break;
        }

        bodyCoordinates.addLast(newHead);
        if (!grow) {
            bodyCoordinates.removeFirst();
        }
    }
}
