package com.jfetch;

import java.net.http.HttpHeaders;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
Represents HTTP request headers.

Headers can be created using key-value pairs and applied
to an HTTP request.
*/
public class Headers {
     private final Map<String, String> headers;

     private Headers(Map<String, String> headers) {
          this.headers = headers;
     }

     /**
     Creates headers from key-value pairs.

     @param values alternating header names and values
     @return the created headers
     @throws IllegalArgumentException if an odd number of values is provided
     */
     public static Headers of(String... values) {
          if(values.length % 2 != 0) {
               throw new IllegalArgumentException("Headers must contain pairs of names and values");
          }

          Map<String, String> headers = new HashMap<>();

          for(int i = 0; i < values.length; i += 2) {
               headers.put(values[i], values[i + 1]);
          }

          return new Headers(headers);
     }

     /**
     Creates headers from Java's HttpHeaders.

     @param headers the HTTP headers to convert
     @return the created headers
     */
     public static Headers from(HttpHeaders headers) {
          Map<String, String> values = new HashMap<>();

          headers.map().forEach((name, list) ->
               values.put(name, String.join(", ", list))
          );

          return new Headers(values);
     }

     /**
     Returns a header value by name.

     @param name the header name
     @return the header value, or null if not found
     */
     public String get(String name) {
          return headers.get(name);
     }

     /**
     Returns all headers.

     @return the HTTP headers
     */
     public Map<String, String> values() {
          return Map.copyOf(headers);
     }

     /**
     Converts these headers into Java's HttpHeaders.

     @return the converted HTTP headers
     */
     public HttpHeaders to() {
          Map<String, List<String>> values = new HashMap<>();

          headers.forEach((name, value) ->
               values.put(name, List.of(value))
          );

          return HttpHeaders.of(values, (name, value) -> true);
     }

     /**
     Returns a string representation of these headers.

     @return the headers as a string
     */
     @Override
     public String toString() {
          return headers.toString();
     }
}