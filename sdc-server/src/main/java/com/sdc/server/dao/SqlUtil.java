package com.sdc.server.dao;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class SqlUtil {
    public static String resourceToString(String resourceName) {
        InputStream in = SqlUtil.class.getClassLoader().getResourceAsStream(resourceName);
        if (in == null) throw new IllegalArgumentException("Resource not found: " + resourceName);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return sb.toString();
    }
}