package com.marko.snake.game;

import com.marko.snake.internal.KeyboardHandler;
import com.marko.snake.internal.Vector2D;
import org.lwjgl.Version;
import org.lwjgl.opengl.GL;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Game {

    private GameState gameState;
    private KeyboardHandler keyboardHandler;
    private Renderer renderer;
    private long window;

    public void run() {
        init();
        runEventLoop();

        keyboardHandler.cleanUp();
        renderer.cleanup();
        glfwDestroyWindow(window);

        glfwTerminate();
    }

    private void init() {
        initializeGLFW();
        createWindow();
        setupAndInitOpenGLContext();

        renderer = new Renderer();

        gameState = new GameState();
        gameState.start();
        keyboardHandler = new KeyboardHandler(window, gameState);
        keyboardHandler.setupInput();
    }

    private void initializeGLFW() {
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
    }

    private void createWindow() {
        window = glfwCreateWindow(300, 300, "Snake game", NULL, NULL);
        if (window == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }
    }

    private void setupAndInitOpenGLContext() {
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwShowWindow(window);
        GL.createCapabilities();

        int[] width = new int[1];
        int[] height = new int[1];
        glfwGetFramebufferSize(window, width, height);

        glViewport(0, 0, width[0], height[0]);
        initOpenGlContext();
    }

    private void initOpenGlContext() {
        glClearColor(0.1f, 0.1f, 0.1f, 1.0f);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glDisable(GL_DEPTH_TEST);
    }

    private void runEventLoop() {
        double lastTime = glfwGetTime();
        double deltaTime = 0.15;

        while (!glfwWindowShouldClose(window)) {
            glfwPollEvents();

            double now = glfwGetTime();
            // We will do delta time for game loop as we don't want the snake to move real fast
            if (now - lastTime >= deltaTime) {
                gameLoop();
                lastTime = now;
            }

            glClear(GL_COLOR_BUFFER_BIT);
            renderer.drawMap(gameState.map);

            if (gameState.gameOver) {
                glfwSetWindowShouldClose(window, true);
            }

            glfwSwapBuffers(window);
        }
    }

    private void gameLoop() {
        gameState.map.clear(gameState.snake); // Clears previous snake coordinates

        Direction nextDirection = gameState.pendingDirections.poll();

        if (nextDirection != null) {
            gameState.currentDirection = nextDirection;
        }

        if (gameState.currentDirection != Direction.WAITING_FOR_INPUT) {
            gameState.snake.moveSnake(gameState.currentDirection, gameState.grow);
        }

        Vector2D head = gameState.snake.bodyCoordinates.getLast();

        gameState.gameOver = (head.x >= Map.WIDTH)
                || (head.y >= Map.HEIGHT)
                || (head.x < 0)
                || (head.y < 0);

        if (gameState.snake.bodyCoordinates.size() > 2) {
            for (int i = 0; i < gameState.snake.bodyCoordinates.size() - 1; i++) {
                if (head.equals(gameState.snake.bodyCoordinates.get(i))) {
                    gameState.gameOver = true;
                    break;
                }
            }
        }

        if (gameState.snake.bodyCoordinates.size() == Map.WIDTH * Map.HEIGHT) {
            gameState.gameOver = true;
        }

        if (gameState.gameOver) {
            return;
        }

        if (gameState.grow) {
            gameState.apple.generateCoords(gameState.snake, Map.WIDTH, Map.HEIGHT);
            gameState.map.setCellAt(gameState.apple.coords, Map.APPLE);
        }

        gameState.grow = head.equals(gameState.apple.coords);

        gameState.map.drawSnake(gameState.snake); // draws new snake coordinates
    }
}