## Headers

`Headers` represents custom HTTP request headers.

It provides a simple way to create, access, convert, and pass headers to JFetch HTTP requests.

### Creating Headers

Use `Headers.of()` to create a collection of request headers:

```java
Headers headers = Headers.of(
     "Authorization", "Bearer token",
     "Accept", "application/json"
);
```

The arguments are provided as alternating header names and values.

### Using Headers

Headers can be passed to HTTP request methods:

```java
Response response = Http.get(
     "https://api.example.com/users",
     headers
);
```

Headers can also be combined with query parameters:

```java
Map<String, Object> params = Map.of(
     "page", 1,
     "limit", 10
);

Response response = Http.get(
     "https://api.example.com/users",
     params,
     headers
);
```

They can also be used with request bodies:

```java
Response response = Http.post(
     "https://api.example.com/users",
     RequestBody.json(user),
     headers
);
```

### Multiple Headers

Multiple headers can be specified in a single `Headers.of()` call:

```java
Headers headers = Headers.of(
     "Authorization", "Bearer token",
     "Accept", "application/json",
     "X-Client", "JFetch"
);
```

### Invalid Header Arguments

`Headers.of()` expects header names and values in pairs.

Providing an odd number of arguments throws an `IllegalArgumentException`:

```java
Headers headers = Headers.of(
     "Authorization",
     "Bearer token",
     "Accept"
);
```

This is invalid because `"Accept"` does not have a corresponding header value.

### Accessing Header Values

Use `get()` to retrieve an individual header value:

```java
String authorization = headers.get("Authorization");
```

It returns `null` if the specified header does not exist.

Use `values()` to access the complete collection:

```java
Map<String, String> allHeaders = headers.values();
```

This returns a copy of the internal headers, so modifying the returned map does not modify the `Headers` object.

### Converting Headers

Use `Headers.from()` to create a `Headers` object from Java's `HttpHeaders`:

```java
HttpHeaders rawHeaders = response.rawHeaders();

Headers headers = Headers.from(rawHeaders);
```

Use `to()` to convert a `Headers` object into Java's `HttpHeaders`:

```java
HttpHeaders rawHeaders = headers.to();
```

### String Representation

Use `toString()` to get a string representation of the headers:

```java
System.out.println(headers);
```

This displays the header names and their values.