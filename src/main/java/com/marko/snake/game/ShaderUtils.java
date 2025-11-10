package com.marko.snake.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

import static org.lwjgl.opengl.GL33.*;

public class ShaderUtils {

    public static int loadShader(String resourcePath, int type) {
        String source = readResource(resourcePath);

        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);

        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE) {
            throw new RuntimeException("Shader compilation failed (" + resourcePath + "): "
                    + glGetShaderInfoLog(shader));
        }

        return shader;
    }

    private static String readResource(String resourcePath) {
        InputStream in = ShaderUtils.class.getClassLoader().getResourceAsStream(resourcePath);
        if (in == null) {
            throw new RuntimeException("Resource not found: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read resource: " + resourcePath, e);
        }
    }
}
