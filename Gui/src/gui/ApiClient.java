/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

public class ApiClient {
    
    private static String token = "";
    private static final String BASE_URL = "http://localhost:5000";
    private static final int TIMEOUT_SECONDS = 30;
    
    // Singleton HttpClient for connection reuse (better performance)
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    
    public static void setToken(String t) {
        token = t;
        System.out.println("Token set: " + (token != null && !token.isEmpty() ? "Present (length: " + token.length() + ")" : "Empty"));
    }
    
    public static String getToken() {
        return token;
    }
    
    public static void clearToken() {
        token = "";
    }
    
    public static boolean isAuthenticated() {
        return token != null && !token.isEmpty();
    }
    
    // Generic request method to avoid code duplication
    private static HttpResponse<String> sendRequest(String path, String method, String jsonBody) throws Exception {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(TIMEOUT_SECONDS));
        
        // Add authorization header if token exists
        if (token != null && !token.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + token);
        }
        
        // Set HTTP method and body
        switch (method.toUpperCase()) {
            case "GET":
                requestBuilder.GET();
                break;
            case "POST":
                requestBuilder.POST(HttpRequest.BodyPublishers.ofString(jsonBody != null ? jsonBody : ""));
                break;
            case "PUT":
                requestBuilder.PUT(HttpRequest.BodyPublishers.ofString(jsonBody != null ? jsonBody : ""));
                break;
            case "DELETE":
                requestBuilder.DELETE();
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
        
        HttpRequest request = requestBuilder.build();
        
        // Log request for debugging
        logRequest(method, path, jsonBody);
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        // Log response for debugging
        logResponse(response);
        
        // Check for authentication errors
        if (response.statusCode() == 401) {
            throw new Exception("Authentication failed. Please login again.");
        }
        
        // Check for other HTTP errors
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorBody = response.body();
            String errorMessage = String.format("HTTP Error %d: %s", 
                response.statusCode(), 
                errorBody != null && !errorBody.isEmpty() ? errorBody : "Unknown error");
            throw new Exception(errorMessage);
        }
        
        return response;
    }
    
    public static String post(String path, String json) throws Exception {
        HttpResponse<String> response = sendRequest(path, "POST", json);
        return response.body();
    }
    
    public static String put(String path, String json) throws Exception {
        HttpResponse<String> response = sendRequest(path, "PUT", json);
        return response.body();
    }
    
    public static String get(String path) throws Exception {
        HttpResponse<String> response = sendRequest(path, "GET", null);
        return response.body();
    }
    
    public static String delete(String path) throws Exception {
        HttpResponse<String> response = sendRequest(path, "DELETE", null);
        return response.body();
    }
    
    // Helper method to safely escape JSON strings
    public static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '/': sb.append("\\/"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
    
    // Logging methods for debugging
    private static void logRequest(String method, String path, String body) {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📤 " + method + " Request: " + BASE_URL + path);
        System.out.println("🔑 Token: " + (token != null && !token.isEmpty() ? "✓ Present" : "✗ Missing"));
        if (body != null && !body.isEmpty()) {
            // Truncate long bodies for readability
            String logBody = body.length() > 500 ? body.substring(0, 500) + "..." : body;
            System.out.println("📦 Body: " + logBody);
        }
    }
    
    private static void logResponse(HttpResponse<String> response) {
        System.out.println("📥 Response Status: " + response.statusCode());
        String responseBody = response.body();
        if (responseBody != null && !responseBody.isEmpty()) {
            // Truncate long responses for readability
            String logBody = responseBody.length() > 500 ? responseBody.substring(0, 500) + "..." : responseBody;
            System.out.println("📦 Response Body: " + logBody);
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }
    
    // Convenience method to check server connectivity
    public static boolean isServerReachable() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/v1/auth/health")) // You may need to add a health endpoint
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            System.err.println("Server unreachable: " + e.getMessage());
            return false;
        }
    }
}