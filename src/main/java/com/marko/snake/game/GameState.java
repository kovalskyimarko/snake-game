package com.marko.snake.game;

import com.marko.snake.internal.Vector2D;

import java.util.LinkedList;
import java.util.Queue;

public class GameState {
    public Direction currentDirection;
    public Queue<Direction> pendingDirections;
    public boolean gameOver;
    public boolean grow;

    public Snake snake;
    public Apple apple;
    public Map map;

    public void start() {
        currentDirection = Direction.WAITING_FOR_INPUT;
        pendingDirections = new LinkedList<>();
        gameOver = false;
        grow = false;
        snake = new Snake();
        apple = new Apple();

        snake.bodyCoordinates.add(new Vector2D(Map.HEIGHT/2, Map.WIDTH/2));
        apple.generateCoords(snake, Map.WIDTH, Map.HEIGHT);

        map = new Map();
        map.init();
        map.drawSnake(snake);
        map.setCellAt(apple.coords, Map.APPLE);
    }
}
