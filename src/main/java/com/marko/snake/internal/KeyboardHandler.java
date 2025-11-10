package com.marko.snake.internal;

import com.marko.snake.game.Direction;
import com.marko.snake.game.GameState;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWKeyCallback;
import java.util.LinkedList;

public class KeyboardHandler {

    private final long window;
    private GLFWKeyCallback keyCallback;
    private final GameState gameState;
    private final int MAX_QUEUE_SIZE = 2;

    public KeyboardHandler(long window, GameState gameState) {
        this.window = window;
        this.gameState = gameState;
    }

    private Direction getNextReferenceDirection() {
        LinkedList<Direction> queueList = (LinkedList<Direction>)gameState.pendingDirections;

        if (!queueList.isEmpty()) {
            return queueList.getLast();
        }

        return gameState.currentDirection;
    }

    public void setupInput() {
        GLFW.glfwSetKeyCallback(window, keyCallback = new GLFWKeyCallback() {

            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                // We only process the input if the queue isn't full (size < 2)
                if ((action == GLFW.GLFW_PRESS) && (gameState.pendingDirections.size() < MAX_QUEUE_SIZE)) {

                    Direction newDirection = null;
                    Direction referenceDirection = getNextReferenceDirection();

                    if (key == GLFW.GLFW_KEY_W) {
                        if (referenceDirection != Direction.DOWN) newDirection = Direction.UP;
                    } else if (key == GLFW.GLFW_KEY_S) {
                        if (referenceDirection != Direction.UP) newDirection = Direction.DOWN;
                    } else if (key == GLFW.GLFW_KEY_A) {
                        if (referenceDirection != Direction.RIGHT) newDirection = Direction.LEFT;
                    } else if (key == GLFW.GLFW_KEY_D) {
                        if (referenceDirection != Direction.LEFT) newDirection = Direction.RIGHT;
                    }

                    if (newDirection != null) {
                        gameState.pendingDirections.offer(newDirection);

                        if (gameState.currentDirection == Direction.WAITING_FOR_INPUT
                                && !gameState.pendingDirections.isEmpty()) {
                            gameState.currentDirection = gameState.pendingDirections.poll();
                        }
                    }
                }

                if (key == GLFW.GLFW_KEY_ESCAPE && action == GLFW.GLFW_RELEASE) {
                    GLFW.glfwSetWindowShouldClose(window, true);
                }
            }
        });
    }

    public void cleanUp() {
        keyCallback.free();
    }
}