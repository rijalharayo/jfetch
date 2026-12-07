# Response

`Response` represents the response returned by an HTTP request.

It provides access to the HTTP status, response body, headers, JSON parsing methods, and various convenience utilities.

## Status Code

Get the HTTP status code using:

```java
response.statusCode();
```

For example:

```java
Response response = Http.get(
     "https://api.example.com/users"
);

System.out.println(response.statusCode());
```

## Response Message

Get the response message using:

```java
response.message();
```

If the response contains a `"message"` field, JFetch returns its value. Otherwise, a default message is provided based on the HTTP status code.

You can also provide your own default message:

```java
response.message("Request completed");
```

The supplied default value is returned if the response does not contain a `"message"` field.

## Response Body

Get the main body of the response as a Jackson `JsonNode` using:

```java
response.body();
```

For example:

```java
JsonNode body = response.body();
```

You can also map the response body directly to a Java class:

```java
User user = response.body(User.class);
```

For generic types, use Jackson's `TypeReference`:

```java
List<User> users = response.body(
     new TypeReference<List<User>>() {}
);
```

If the response does not contain a `"body"` field or its value is `null`, these methods return `null`.

## Plain Text Response

Get the raw response body as plain text using:

```java
response.text();
```

For example:

```java
String body = response.text();

System.out.println(body);
```

## JSON Response

JFetch can parse the entire response as a Jackson `JsonNode` using:

```java
response.json();
```

For example:

```java
Response response = Http.get(
     "https://pokeapi.co/api/v2/pokemon/yveltal"
);

JsonNode pokemon = response.json();

System.out.println(pokemon.get("name").asText());
```

### Default Values

You can provide a default `JsonNode` to use when parsing produces no value:

```java
JsonNode pokemon = response.json(defaultJson);
```

This is useful when you want to avoid receiving `null` for an empty response.

## Nested JSON Retrieval

JFetch supports retrieving nested JSON values using dot-separated paths.

```java
response.json("data.user.name");
```

Each segment represents an object property or an array index.

For example, given:

```json
{
     "data": {
          "users": [
               {
                    "name": "John"
               }
          ]
     }
}
```

You can retrieve the first user's name using:

```java
JsonNode name = response.json("data.users.0.name");
```

You can also provide a default value:

```java
JsonNode name = response.json(
     "data.users.0.name",
     defaultNode
);
```

If the specified path does not exist, the default value is returned. Without a default value, the method returns `null`.

### Mapping Nested JSON Values

You can map nested JSON values directly to Java classes:

```java
User user = response.json("data.users.0", User.class);
```

For generic types:

```java
List<User> users = response.json(
     "data.users",
     new TypeReference<List<User>>() {}
);
```

Default values are also supported:

```java
User user = response.json(
     "data.users.0",
     User.class,
     defaultUser
);
```

The same functionality is available with `TypeReference`:

```java
List<User> users = response.json(
     "data.users",
     new TypeReference<List<User>>() {},
     defaultUsers
);
```

## Mapping JSON to a Java Class

JFetch allows you to map the entire JSON response directly to Java classes using:

```java
response.json(User.class);
```

For example, consider this Java record:

```java
public record User(
     String name,
     String email
) {
}
```

You can map the response directly:

```java
User user = response.json(User.class);

System.out.println(user.name());
```

You can also provide a default value:

```java
User user = response.json(User.class, defaultUser);
```

### Mapping Generic Types

JFetch also supports generic types using Jackson's `TypeReference`. This is useful when mapping JSON arrays into Java collections such as `List<User>`.

```java
List<User> users = response.json(
     new TypeReference<List<User>>() {}
);
```

A default value can also be supplied:

```java
List<User> users = response.json(
     new TypeReference<List<User>>() {},
     defaultUsers
);
```

### Mapping Individual JSON Nodes

You can convert an individual `JsonNode` into a Java object or generic type using the overloaded `json()` method.

For a single object:

```java
JsonNode userNode = response.json().get("body").get("user");

User user = response.json(userNode, User.class);
```

For a collection:

```java
JsonNode usersNode = response.json().get("body").get("users");

List<User> users = response.json(
     usersNode,
     new TypeReference<List<User>>() {}
);
```

You can also provide default values for these conversions:

```java
User user = response.json(
     userNode,
     User.class,
     defaultUser
);
```

```java
List<User> users = response.json(
     usersNode,
     new TypeReference<List<User>>() {},
     defaultUsers
);
```

This allows you to map complete JSON responses and individual nested nodes without manually extracting and assigning fields.

JFetch uses Jackson for JSON deserialization.

If the response contains fields that are not present in the Java class, Jackson's normal deserialization rules apply. To ignore unknown fields, use annotations such as `@JsonIgnoreProperties(ignoreUnknown = true)` on your model class.

## Response Body Utilities

JFetch provides additional methods for conveniently working with nested values inside the response body.

### Nested Body Retrieval

Use `fromBody()` to retrieve nested values directly from the response's `"body"` field.

```java
response.fromBody("user.name");
```

This is equivalent to:

```java
response.json("body.user.name");
```

You can also provide a default value:

```java
JsonNode name = response.fromBody("user.name", defaultNode);
```

### Mapping Nested Body Values

You can map nested body values directly to Java classes:

```java
User user = response.fromBody("user", User.class);
```

For generic types:

```java
List<User> users = response.fromBody(
     "users",
     new TypeReference<List<User>>() {}
);
```

Default values are supported for both `Class` and `TypeReference`:

```java
User user = response.fromBody(
     "user",
     User.class,
     defaultUser
);
```

```java
List<User> users = response.fromBody(
     "users",
     new TypeReference<List<User>>() {},
     defaultUsers
);
```

These methods provide a convenient alternative to manually including `"body."` in every JSON path.

### Checking the Response Body

Check whether the response contains a body:

```java
response.hasBody();
```

Returns `true` if the response contains a non-null `"body"` value.

You can also check whether the parsed JSON response is empty:

```java
response.isEmpty();
```

Returns `true` if the response JSON is `null` or contains no JSON content.

## Response Headers

Get all response headers using:

```java
response.headers();
```

This returns JFetch's custom `Headers` object.

To retrieve a specific header:

```java
response.header("Content-Type");
```

`header()` returns the first value of the specified header, or `null` if the header does not exist.

For access to Java's original `HttpHeaders` object, use:

```java
HttpHeaders headers = response.rawHeaders();
```

## Status Helpers

`Response` provides convenience methods for checking common HTTP status categories.

### Informational Response

```java
response.isInformational();
```

Returns `true` for status codes from `100` through `199`.

### Successful Response

```java
response.isSuccess();
```

Returns `true` for status codes from `200` through `299`.

### Redirect

```java
response.isRedirect();
```

Returns `true` for status codes from `300` through `399`.

### Client Error

```java
response.isClientError();
```

Returns `true` for status codes from `400` through `499`.

### Server Error

```java
response.isServerError();
```

Returns `true` for status codes from `500` through `599`.

For example:

```java
if(response.isSuccess()) {
     System.out.println("Request succeeded");
}

if(response.isRedirect()) {
     System.out.println("Request redirected");
}

if(response.isClientError()) {
     System.out.println("Client error");
}

if(response.isServerError()) {
     System.out.println("Server error");
}
```

## String Representation

Use `toString()` to get a formatted representation of the response:

```java
System.out.println(response);
```

The output includes the HTTP status code, response headers, and response body.

Valid JSON bodies are automatically pretty-printed with indentation and line breaks. If the body is not valid JSON, the raw content is displayed instead.

## Complete Example

```java
Response response = Http.get(
     "https://pokeapi.co/api/v2/pokemon/yveltal"
);

System.out.println("Status: " + response.statusCode());
System.out.println("Message: " + response.message());
System.out.println("Content-Type: " + response.header("Content-Type"));

if(response.isSuccess()) {
     System.out.println(response.json("name").asText());
}
```

## JSON Parsing Errors

If the response body cannot be parsed as JSON, `json()` throws an `IllegalArgumentException`.

Similarly, `json(Class<T>)` and `json(TypeReference<T>)` throw an `IllegalArgumentException` if the response cannot be mapped to the specified type.

The same applies to nested JSON retrieval and conversion methods.

Default-value overloads return the supplied default when the retrieval or conversion produces `null`. They do not suppress parsing or conversion exceptions.

This keeps Jackson's checked `JsonProcessingException` from being exposed directly through the JFetch API.