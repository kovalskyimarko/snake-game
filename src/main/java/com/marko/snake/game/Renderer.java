package com.marko.snake.game;

import com.marko.snake.internal.Vector2D;
import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL33.*;

public class Renderer {

    private int vao;
    private int vbo;
    private int shaderProgram;
    private int uColorLocation;
    private int uTransformLocation;

    public Renderer() {
        initShaders();
        initQuad();
    }

    private void initShaders() {
        int vertexShader = ShaderUtils.loadShader("shaders/vertex.glsl", GL_VERTEX_SHADER);
        int fragmentShader = ShaderUtils.loadShader("shaders/fragment.glsl", GL_FRAGMENT_SHADER);

        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram, vertexShader);
        glAttachShader(shaderProgram, fragmentShader);
        glLinkProgram(shaderProgram);
        glValidateProgram(shaderProgram);

        if (glGetProgrami(shaderProgram, GL_LINK_STATUS) == GL_FALSE) {
            throw new RuntimeException("Could not link shader program");
        }

        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        glUseProgram(shaderProgram);
        uColorLocation = glGetUniformLocation(shaderProgram, "uColor");
        uTransformLocation = glGetUniformLocation(shaderProgram, "uTransform");
        glUseProgram(0);
    }

    private void initQuad() {
        // rectangle (1x1 square in local space)
        float[] vertices = {
                -0.5f, -0.5f,
                0.5f, -0.5f,
                0.5f,  0.5f,
                -0.5f, -0.5f,
                0.5f,  0.5f,
                -0.5f,  0.5f
        };

        vao = glGenVertexArrays(); // Generates unique id for vertex array object
        glBindVertexArray(vao);    // Makes vao active configuration container

        vbo = glGenBuffers();      // Generates unique id for vertex buffer object
        glBindBuffer(GL_ARRAY_BUFFER, vbo); // Binds current vbo to GL_ARRAY_BUFFER

        // Creates a special Java FloatBuffer from the given array.
        // This is required because OpenGL must transfer data using native memory buffers
        FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();

        // Allocates memory on the GPU for the buffer and uploads vertex data to it
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        // Configures vertex attributes
        // Target location = 0 links directly to vertex.glsl (layout (location 0))
        // Size = 2 (x and y)
        // Type = GL_FLOAT all the inputs in the buffer float
        // Normalized = false, as the inputs aren't integers
        // Stride = 2 * Float.BYTES, as we have 2 floats per vertex (x and y)
        // Offset = 0, as we start at the beginning of the buffer
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0);

        // Activates the attribute
        glEnableVertexAttribArray(0);

        // Unbinds the vbo so next operations won't affect it
        glBindBuffer(GL_ARRAY_BUFFER, 0);

        // Unbinds the vao so next operations won't affect it
        glBindVertexArray(0);
    }

    public void drawMap(Map map) {
        glUseProgram(shaderProgram); // tells openGl to use compiled vertex and fragment shaders
        glBindVertexArray(vao);      // binds the vao

        // Calculates the NDC as the OpenGL screen is 2f every tile should be 2.0f / Map.WIDTH
        float tileW = 2.0f / Map.WIDTH;
        float tileH = 2.0f / Map.HEIGHT;

        // Find half of the side and move center later by it
        float halfW = tileW * 0.5f;
        float halfH = tileH * 0.5f;

        // Create a transformBuffer for the matrix
        FloatBuffer transformBuffer = BufferUtils.createFloatBuffer(16);

        // Go through every cell of the grid
        for (int y = 0; y < Map.HEIGHT; y++) {
            for (int x = 0; x < Map.WIDTH; x++) {
                int cell = map.getCellAt(new Vector2D(x, y));

                // Choose a color based on a cell
                float r = 0f, g = 0f, b = 0f;
                if (cell == Map.SNAKE) { r = 0f; g = 1f; b = 0f; }
                else if (cell == Map.APPLE) { r = 1f; g = 0f; b = 0f; }
                else if (cell == Map.EMPTY) {r = 0.5f; g = 0.5f; b = 0.5f;}

                // Move the square to the correct position in NDC square
                // -1.0f - start from the bottom left edge of the screen
                // +x * tileW -> move right by one tile width per grid cell
                // +halfW -> move center to the center of the tile
                float tx = -1.0f + x * tileW + halfW;

                // Move the square to the correct position in NDC square
                // 1.0f - start from the top right edge of the screen
                // -y * tileH -> move down by one tile height per grid cell
                // -halfH -> move center to the center of the tile
                float ty =  1.0f - y * tileH - halfH;

                float[] transform = {
                        tileW, 0f,    0f, 0f,
                        0f,    tileH, 0f, 0f,
                        0f,    0f,    1f, 0f,
                        tx,    ty,    0f, 1f
                };

                transformBuffer.clear();
                transformBuffer.put(transform).flip();

                // Sends the matrix to the GPU
                // Transpose - false -> means the matrix has to be in column major order
                glUniformMatrix4fv(uTransformLocation, false, transformBuffer);

                // Sends the color to the GPU
                glUniform3f(uColorLocation, r, g, b);

                // Start drawing the vertices start from the 0 and count 6 to form 2 triangles -> square
                glDrawArrays(GL_TRIANGLES, 0, 6);
            }
        }

        // Unbinds the vao so next operations won't affect it
        glBindVertexArray(0);

        // Unbinds the program so next operations won't affect it
        glUseProgram(0);
    }

    public void cleanup() {
        glDeleteProgram(shaderProgram);
        glDeleteBuffers(vbo);
        glDeleteVertexArrays(vao);
    }
}
