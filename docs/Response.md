## Response

`Response` represents the response returned by an HTTP request.

It provides access to the HTTP status, response body, headers, and JSON parsing methods.

### Status Code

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

### Response Message

Get the response message using:

```java
response.message();
```

If the response contains a `"message"` field, JFetch returns its value. Otherwise, a default message is provided based on the HTTP status code.

### Response Body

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

### Plain Text Response

Get the raw response body as plain text using:

```java
response.text();
```

For example:

```java
String body = response.text();

System.out.println(body);
```

### JSON Response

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

### Nested JSON Retrieval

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

You can also map nested JSON values directly to Java classes:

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

If the specified path does not exist, these methods return `null`.

### Mapping JSON to a Java Class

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

#### Mapping Generic Types

JFetch also supports generic types using Jackson's `TypeReference`. This is useful when mapping JSON arrays into Java collections such as `List<User>`.

```java
List<User> users = response.json(
     new TypeReference<List<User>>() {}
);
```

#### Mapping Individual JSON Nodes

You can convert an individual `JsonNode` into a Java object or generic type using the overloaded `json()` method.

For a single object:

```java
JsonNode userNode = json.get("body").get("user");

User user = response.json(userNode, User.class);
```

For a collection:

```java
JsonNode usersNode = json.get("body").get("users");

List<User> users = response.json(
     usersNode,
     new TypeReference<List<User>>() {}
);
```

This allows you to map complete JSON responses and individual nested nodes without manually extracting and assigning fields.

JFetch uses Jackson for JSON deserialization.

If the response contains fields that are not present in the Java class, Jackson's normal deserialization rules apply. To ignore unknown fields, use annotations such as `@JsonIgnoreProperties(ignoreUnknown = true)` on your model class.

### Response Headers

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

### Status Helpers

`Response` provides convenience methods for checking common HTTP status categories.

#### Successful Response

```java
response.isSuccess();
```

Returns `true` for status codes from `200` through `299`.

#### Client Error

```java
response.isClientError();
```

Returns `true` for status codes from `400` through `499`.

#### Server Error

```java
response.isServerError();
```

Returns `true` for status codes from `500` through `599`.

For example:

```java
if(response.isSuccess()) {
     System.out.println("Request succeeded");
}

if(response.isClientError()) {
     System.out.println("Client error");
}

if(response.isServerError()) {
     System.out.println("Server error");
}
```

### String Representation

Use `toString()` to get a formatted representation of the response:

```java
System.out.println(response);
```

The output includes the HTTP status code, response headers, and response body.

Valid JSON bodies are automatically pretty-printed with indentation and line breaks. If the body is not valid JSON, the raw content is displayed instead.

### Complete Example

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

### JSON Parsing Errors

If the response body cannot be parsed as JSON, `json()` throws an `IllegalArgumentException`.

Similarly, `json(Class<T>)` and `json(TypeReference<T>)` throw an `IllegalArgumentException` if the response cannot be mapped to the specified type.

This keeps Jackson's checked `JsonProcessingException` from being exposed directly through the JFetch API.