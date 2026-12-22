package com.jfetch;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.http.HttpHeaders;
import java.net.http.HttpResponse;
import java.util.Map;

/**
     Represents the response returned by an HTTP request.

     Provides access to the response status, body, headers,
     and methods for parsing JSON responses.
*/
public class Response {
     private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
                                                            .registerModule(new JavaTimeModule());

     private final int statusCode;
     private final String body;
     private final HttpHeaders headers;

     // Custom messages for client side errors
     private static final Map<Integer, String> CLIENT_ERROR_MESSAGES = Map.ofEntries(
          Map.entry(Integer.valueOf(400), "Invalid request. Please check your input."),
          Map.entry(Integer.valueOf(401), "You need to log in to perform this action."),
          Map.entry(Integer.valueOf(403), "You don't have permission to perform this action."),
          Map.entry(Integer.valueOf(404), "The requested resource could not be found."),
          Map.entry(Integer.valueOf(405), "This action is not supported."),
          Map.entry(Integer.valueOf(406), "The requested format is not supported."),
          Map.entry(Integer.valueOf(408), "The request timed out. Please try again."),
          Map.entry(Integer.valueOf(409), "This action conflicts with existing data."),
          Map.entry(Integer.valueOf(410), "The requested resource is no longer available."),
          Map.entry(Integer.valueOf(413), "The submitted data is too large."),
          Map.entry(Integer.valueOf(415), "The submitted format is not supported."),
          Map.entry(Integer.valueOf(422), "The submitted data could not be processed."),
          Map.entry(Integer.valueOf(429), "Too many requests. Please try again later.")
     );

     /**
     Creates a Response from Java's HTTP response object.

     @param response the HTTP response returned by Java's HttpClient
     */
     public Response(HttpResponse<String> response) {
          this.statusCode = response.statusCode();
          this.body = response.body();
          this.headers = response.headers();
     }

     /**
     Returns the HTTP status code of the response.

     @return the HTTP status code
     */
     public int statusCode() {
          return statusCode;
     }

     /**
     Returns the message of the response, if it exists. If it doesn't exist, a default message is returned

     @return the message
     */
     public String message() {
          JsonNode json = json();

          if(json == null) return "The request could not be completed.";

          String message = json.get("message") != null ? json.get("message").asText() : null;
          
          // If message is null, return based on status code
          if(message == null) {
               if(isSuccess()) return "Success";
               if(isClientError()) return CLIENT_ERROR_MESSAGES.getOrDefault(statusCode, "The request could not be completed.");
               if(isServerError()) return "Something went wrong! Please try again later";
          }
          
          return message;
     }

     /**
     Determines the response message, returning a default value if no message is available.

     @param defaultValue the value to return if the response message is missing
     @return the response message or the default value
     */
     public String message(String defaultValue) {
          JsonNode json = json();

          if(json == null) return defaultValue;

          String message = json.get("message") != null ? json.get("message").asText() : defaultValue;

          return message;
     }

     /**
     Returns the main body of the response.

     @return
     */
     public JsonNode body() {
          JsonNode json = json();

          if(json == null || json.isNull() || !json.has("body")) {
               return null;
          }

          JsonNode body = json.get("body");
          return body.isNull() ? null : body;
     }

     /**
     Maps the response body field to a specified Java class.

     @param type the class to map the body to
     @param <T> the type of the returned object
     @return the body mapped to the specified type
     @throws IllegalArgumentException if the body cannot be mapped
     */
     public <T> T body(Class<T> type) {
          JsonNode body = body();
          if (body == null) return null;

          try {
               return OBJECT_MAPPER.treeToValue(body(), type);
          }
          catch(JsonProcessingException e) {
               throw new IllegalArgumentException(
                    "Failed to map response body to " + type.getName(), e
               );
          }
     }

     /**
     Maps the response body field to a specified generic type.

     @param type the type reference describing the target object
     @param <T> the type of the returned object
     @return the body mapped to the specified type
     @throws IllegalArgumentException if the body cannot be mapped
     */
     public <T> T body(TypeReference<T> type) {
          JsonNode body = body();
          if (body == null) return null;

          try {
               return OBJECT_MAPPER.convertValue(body(), type);
          }
          catch(IllegalArgumentException e) {
               throw new IllegalArgumentException(
                    "Failed to map response body to " + type.getType().getTypeName(), e
               );
          }
     }

     /**
     Retrieves a nested value from the response body as a JsonNode.
     
     @param path dot-separated path to the value
     @return the value as a JsonNode
     */
     public JsonNode fromBody(String path) {
          return json("body." + path);
     }

     /**
     Retrieves a nested value from the response body as a JsonNode, returning a default value if the path doesn't exist.

     @param path dot-separated path to the value
     @param defaultValue the value to return if the path doesn't exist
     @return the resulting JsonNode or the default value
     */
     public JsonNode fromBody(String path, JsonNode defaultValue) {
          return json("body." + path, defaultValue);
     }

     /**
     Retrieves a nested value from the response body and converts it to the specified type.

     @param path dot-separated path to the value
     @param type target class
     @param <T> target type
     @return the converted value
     */
     public <T> T fromBody(String path, Class<T> type) {
          return json("body." + path, type);
     }

     /**
     Retrieves a nested value from the response body and converts it to the specified type, returning a default value if the path doesn't exist or conversion fails.

     @param path dot-separated path to the value
     @param type the class to map the value to
     @param defaultValue the value to return if retrieval or conversion fails
     @param <T> the type of the returned object
     @return the converted value or the default value
     */
     public <T> T fromBody(String path, Class<T> type, T defaultValue) {
          return json("body." + path, type, defaultValue);
     }

     /**
     Retrieves a nested value from the response body and converts it using the specified type reference.
     
     @param path dot-separated path to the value
     @param type target type reference
     @param <T> target type
     @return the converted value
     */
     public <T> T fromBody(String path, TypeReference<T> type) {
          return json("body." + path, type);
     }

     /**
     Retrieves a nested value from the response body and converts it using the specified type reference, returning a default value if the path doesn't exist or conversion fails.

     @param path dot-separated path to the value
     @param type the type reference describing the target type
     @param defaultValue the value to return if retrieval or conversion fails
     @param <T> the type of the returned object
     @return the converted value or the default value
     */
     public <T> T fromBody(String path, TypeReference<T> type, T defaultValue) {
          return json("body." + path, type, defaultValue);
     }

     /**
     Returns the response body as plain text.

     @return the response body as a String
     */
     public String text() {
          return body;
     }

     /**
     Parses the response body as JSON.

     @return the response body as a Jackson JsonNode
     @throws IllegalArgumentException if the response body is not valid JSON
     */
     public JsonNode json() {
          return JsonMapper.parse(body);
     }


     /**
     Determines the response JSON, returning a default value if the body cannot be parsed.

     @param defaultValue the JSON value to return if parsing fails
     @return the parsed response JSON or the default value
     */
     public JsonNode json(JsonNode defaultValue) {
          JsonNode json = JsonMapper.parse(body);
          return json != null ? json : defaultValue;
     }

     /**
     Retrieves a nested JSON value using a dot-separated path.

     @param path the path to the desired JSON value
     @return the resulting JSON node, or null if the path doesn't exist
     */
     public JsonNode json(String path) {
          return JsonMapper.get(json(), path);
     }

     /**
     Retrieves a nested JSON value using a dot-separated path, returning a default value if the path doesn't exist.

     @param path the path to the desired JSON value
     @param defaultValue the value to return if the path doesn't exist
     @return the resulting JSON node, or the default value
     */
     public JsonNode json(String path, JsonNode defaultValue) {
          JsonNode node = JsonMapper.get(json(), path);
          return node != null ? node : defaultValue;
     }

     /**
     Parses the response body as JSON and maps it to a Java class.

     @param type the class to map the JSON response to
     @param <T> the type of the returned object
     @return the response body mapped to the specified type
     @throws IllegalArgumentException if the response body cannot be mapped
     */
     public <T> T json(Class<T> type) {
          return JsonMapper.convert(json(), type);
     }

     /**
     Parses the response body as JSON and maps it to a Java class, returning a default value if mapping fails.

     @param type the class to map the JSON response to
     @param defaultValue the value to return if mapping fails
     @param <T> the type of the returned object
     @return the mapped response body or the default value
     */
     public <T> T json(Class<T> type, T defaultValue) {
          T value = JsonMapper.convert(json(), type);
          return value != null ? value : defaultValue;
     }

     /**
     Retrieves a nested JSON value and maps it to the specified type.

     @param path the path to the desired JSON value
     @param type the class to map the value to
     @return the mapped value, or null if the path doesn't exist
     */
     public <T> T json(String path, Class<T> type) {
          return JsonMapper.get(json(), path, type);
     }

     /**
     Retrieves a nested JSON value and maps it to the specified type, returning a default value if the path doesn't exist or mapping fails.

     @param path the path to the desired JSON value
     @param type the class to map the value to
     @param defaultValue the value to return if retrieval or mapping fails
     @param <T> the type of the returned object
     @return the mapped value or the default value
     */
     public <T> T json(String path, Class<T> type, T defaultValue) {
          T value = JsonMapper.get(json(), path, type);
          return value != null ? value : defaultValue;
     }

     /**
     Parses the response body as JSON and maps it to a Java class.

     @param type the type reference describing the target object
     @param <T> the type of the returned object
     @return the response body mapped to the specified type
     @throws IllegalArgumentException if the response body cannot be mapped
     */
     public <T> T json(TypeReference<T> type) {
          return JsonMapper.convert(json(), type);
     }

     /**
     Parses the response body as JSON and maps it to the specified type reference, returning a default value if mapping fails.

     @param type the type reference describing the target object
     @param defaultValue the value to return if mapping fails
     @param <T> the type of the returned object
     @return the mapped response body or the default value
     */
     public <T> T json(TypeReference<T> type, T defaultValue) {
          T value = JsonMapper.convert(json(), type);
          return value != null ? value : defaultValue;
     }

     /**
     Retrieves a nested JSON value and maps it using the specified type reference.

     @param path the path to the desired JSON value
     @param type the type reference to map the value to
     @return the mapped value, or null if the path doesn't exist
     */
     public <T> T json(String path, TypeReference<T> type) {
          return JsonMapper.get(json(), path, type);
     }

     /**
     Retrieves a nested JSON value and maps it using the specified type reference, returning a default value if the path doesn't exist or mapping fails.

     @param path the path to the desired JSON value
     @param type the type reference to map the value to
     @param defaultValue the value to return if retrieval or mapping fails
     @param <T> the type of the returned object
     @return the mapped value or the default value
     */
     public <T> T json(String path, TypeReference<T> type, T defaultValue) {
          T value = JsonMapper.get(json(), path, type);
          return value != null ? value : defaultValue;
     }

     /**
      Converts a JSON node into the specified Java type.

     @param node the JSON node to convert
     @param type the class to map the JSON node to
     @param <T> the type of the returned object
     @return the converted Java object or the default value
     */
     public <T> T json(JsonNode node, Class<T> type) {
          return JsonMapper.convert(node, type);
     }

     /**
      Converts a JSON node into the specified Java type, returning a default value if conversion fails.

     @param node the JSON node to convert
     @param type the class to map the JSON node to
     @param defaultValue the value to return if conversion fails
     @param <T> the type of the returned object
     @return the converted Java object or the default value
     */
     public <T> T json(JsonNode node, Class<T> type, T defaultValue) {
          T value = JsonMapper.convert(node, type);
          return value != null ? value : defaultValue;
     }

     /**
     Converts a JSON node into a specified Java type.
     
     @param node the JSON node to convert
     @param type the type reference describing the target type
     @param <T> the type of the returned object
     @return the converted Java object
     @throws IllegalArgumentException if the node cannot be converted
     */
     public <T> T json(JsonNode node, TypeReference<T> type) {
          return JsonMapper.convert(node, type);
     }

     /**
     Converts a JSON node into the specified Java type using a type reference, returning a default value if conversion fails.

     @param node the JSON node to convert
     @param type the type reference describing the target type
     @param defaultValue the value to return if conversion fails
     @param <T> the type of the returned object
     @return the converted Java object or the default value
     */
     public <T> T json(JsonNode node, TypeReference<T> type, T defaultValue) {
          T value = JsonMapper.convert(node, type);
          return value != null ? value : defaultValue;
     }

     /**
     Returns all HTTP headers included in the response.

     @return the response headers
     */
     public Headers headers() {
          return Headers.from(headers);
     }

     /**
     Returns all raw HTTP headers included in the response.

     @return the raw response headers
     */
     public HttpHeaders rawHeaders() {
          return headers;
     }

     /**
     Returns the first value of the specified response header.

     @param name the name of the header to retrieve
     @return the first header value, or null if the header does not exist
     */
     public String header(String name) {
          return headers.firstValue(name).orElse(null);
     }

     /**
     Determines whether the response indicates an informational status.

     @return true if the status code is between 100 and 199
     */
     public boolean isInformational() {
          return statusCode() >= 100 && statusCode() <= 199;
     }

     /**
     Determines whether the response has a successful HTTP status.

     @return true if the status code is between 200 and 299
     */
     public boolean isSuccess() {
          return statusCode >= 200 && statusCode < 300;
     }

     /**
     Determines whether the response indicates a redirect.

     @return true if the status code is between 300 and 399
     */
     public boolean isRedirect() {
          return statusCode() >= 300 && statusCode() <= 399;
     }

     /**
     Determines whether the response indicates a client error.

     @return true if the status code is between 400 and 499
     */
     public boolean isClientError() {
          return statusCode >= 400 && statusCode < 500;
     }

     /**
     Determines whether the response indicates a server error.

     @return true if the status code is between 500 and 599
     */
     public boolean isServerError() {
          return statusCode >= 500 && statusCode < 600;
     }

     /**
     Determines whether the response contains a body.

     @return true if the response body is not null
     */
     public boolean hasBody() {
          return body() != null;
     }

     /**
     Determines whether the response body is empty.

     @return true if the response body is null or contains no JSON content
     */
     public boolean isEmpty() {
          return json() == null || json().isEmpty();
     }

     /**
     Returns a formatted string representation of this response.

     @return the response details with formatted JSON content
     */
     @Override
     public String toString() {
          String formattedBody;

          try {
               formattedBody = OBJECT_MAPPER
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(OBJECT_MAPPER.readTree(body));
          }
          catch(JsonProcessingException e) {
               formattedBody = body;
          }

          return "Response{" +
               "\n     statusCode=" + statusCode +
               ",\n     headers=" + headers.map() +
               ",\n     body=\n" + formattedBody +
               "\n}";
     }
}