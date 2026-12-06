## JsonMapper

`JsonMapper` provides utility methods for parsing JSON and converting it between JSON strings, Jackson `JsonNode` objects, and Java objects.

### Parsing JSON

Use `parse()` to convert a JSON string into a `JsonNode`:

```java
JsonNode json = JsonMapper.parse(jsonString);
```

### Mapping JSON Strings

Map a JSON string directly to a Java class:

```java
User user = JsonMapper.convert(jsonString, User.class);
```

For generic types, use `TypeReference`:

```java
List<User> users = JsonMapper.convert(
     jsonString,
     new TypeReference<List<User>>() {}
);
```

### Converting JSON Nodes

Convert an existing `JsonNode` into a Java class:

```java
User user = JsonMapper.convert(jsonNode, User.class);
```

For generic types:

```java
List<User> users = JsonMapper.convert(
     jsonNode,
     new TypeReference<List<User>>() {}
);
```

### Retrieving Nested JSON Values

Use `get()` with a dot-separated path to retrieve nested JSON values:

```java
JsonNode name = JsonMapper.get(json, "user.profile.name");
```

It supports both object properties and array indexes:

```java
JsonNode firstUser = JsonMapper.get(json, "users.0");
```

If the specified path does not exist, `get()` returns `null`.

### Retrieving and Mapping Nested Values

You can also map a nested JSON value directly to a Java class:

```java
User user = JsonMapper.get(
     json,
     "users.0",
     User.class
);
```

For generic types:

```java
List<User> users = JsonMapper.get(
     json,
     "data.users",
     new TypeReference<List<User>>() {}
);
```

This combines nested JSON retrieval and type conversion into a single operation.

### Error Handling

Invalid JSON strings and failed conversions throw an `IllegalArgumentException`.

`JsonMapper` wraps Jackson's underlying exceptions so callers can work with a consistent exception type.