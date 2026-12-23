package com.jfetch;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
     Provides utility methods for parsing JSON and converting it
     between JSON strings, JSON nodes, and Java objects.
*/
public final class JsonMapper {
     private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
                                                                 .registerModule(new JavaTimeModule());

     private JsonMapper() {}

     /**
     Parses a JSON string into a JsonNode.

     @param json the JSON string to parse
     @return the parsed JSON node
     @throws IllegalArgumentException if the JSON string is invalid
     */
     public static JsonNode parse(String json) {
          try {
               return OBJECT_MAPPER.readTree(json);
          }
          catch(JsonProcessingException e) {
               throw new IllegalArgumentException(
                    "Failed to parse JSON", e
               );
          }
     }

     /**
     Parses a JSON string and maps it to a specified Java class.

     @param json the JSON string to parse
     @param type the class to map the JSON to
     @param <T> the type of the returned object
     @return the mapped Java object
     @throws IllegalArgumentException if the JSON cannot be mapped
     */
     public static <T> T convert(String json, Class<T> type) {
          try {
               return OBJECT_MAPPER.readValue(json, type);
          }
          catch(JsonProcessingException e) {
               throw new IllegalArgumentException(
                    "Failed to map JSON to " + type.getName(), e
               );
          }
     }

     /**
     Parses a JSON string and maps it to a specified generic type.

     @param json the JSON string to parse
     @param type the type reference describing the target type
     @param <T> the type of the returned object
     @return the mapped Java object
     @throws IllegalArgumentException if the JSON cannot be mapped
     */
     public static <T> T convert(String json, TypeReference<T> type) {
          try {
               return OBJECT_MAPPER.readValue(json, type);
          }
          catch(JsonProcessingException e) {
               throw new IllegalArgumentException(
                    "Failed to map JSON to " + type.getType().getTypeName(), e
               );
          }
     }

     /**
     Converts a JsonNode into a specified Java class.

     @param node the JSON node to convert
     @param type the class to map the JSON node to
     @param <T> the type of the returned object
     @return the converted Java object
     @throws IllegalArgumentException if the node cannot be converted
     */
     public static <T> T convert(JsonNode node, Class<T> type) {
          try {
               return OBJECT_MAPPER.convertValue(node, type);
          }
          catch(IllegalArgumentException e) {
               throw new IllegalArgumentException(
                    "Failed to convert JSON node to " + type.getName(), e
               );
          }
     }

     /**
     Converts a JsonNode into a specified generic type.

     @param node the JSON node to convert
     @param type the type reference describing the target type
     @param <T> the type of the returned object
     @return the converted Java object
     @throws IllegalArgumentException if the node cannot be converted
     */
     public static <T> T convert(JsonNode node, TypeReference<T> type) {
          try {
               return OBJECT_MAPPER.convertValue(node, type);
          }
          catch(IllegalArgumentException e) {
               throw new IllegalArgumentException(
                    "Failed to convert JSON node to " + type.getType().getTypeName(), e
               );
          }
     }

     /**
     Retrieves a nested JSON node using a dot-separated path.

     Supports object properties and array indexes.

     @param node the JSON node to search
     @param path the dot-separated path to the desired value
     @return the resulting JSON node, or null if the path does not exist
     */
     public static JsonNode get(JsonNode node, String path) {
          if(node == null || path == null || path.isBlank()) {
               return node;
          }

          // Traverses each segment of the path
          for(String key : path.split("\\.")) {
               if(node == null || node.isNull()) {
                    return null;
               }

               // Resolves array indexes
               if(node.isArray()) {
                    try {
                         node = node.get(Integer.parseInt(key));
                    }
                    catch(NumberFormatException e) {
                         return null;
                    }
               }
               else {
                    node = node.get(key);
               }

               // Stops if the requested path doesn't exist
               if(node == null || node.isMissingNode()) {
                    return null;
               }
          }

          return node;
     }

     /**
     Retrieves a nested JSON value and maps it to the specified type.

     @param node the JSON node to search
     @param path the dot-separated path to the desired value
     @param type the class to map the value to
     @return the mapped value, or null if the path doesn't exist
     */
     public static <T> T get(JsonNode node, String path, Class<T> type) {
          JsonNode value = get(node, path);
          return value == null ? null : convert(value, type);
     }

     /**
     Retrieves a nested JSON value and maps it using the specified type reference.

     @param node the JSON node to search
     @param path the dot-separated path to the desired value
     @param type the type reference to map the value to
     @return the mapped value, or null if the path doesn't exist
     */
     public static <T> T get(JsonNode node, String path, TypeReference<T> type) {
          JsonNode value = get(node, path);
          return value == null ? null : convert(value, type);
     }
}