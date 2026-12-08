# Servlet Architecture — Revision Notes

## 1. What is a Servlet?

A Servlet is a Java component that handles requests and responses using the Servlet API. For HTTP applications, developers commonly extend `HttpServlet` and implement methods such as `doGet()` or `doPost()`.

A Servlet is not a standalone HTTP server. It runs inside a Servlet container.

## 2. Servlet API vs Servlet

These terms are related, but they are not interchangeable.

### Servlet API

The Servlet API is the set of Java interfaces and classes that defines the contract for Servlet-based applications.

Examples include:
- `jakarta.servlet.Servlet`
- `jakarta.servlet.http.HttpServlet`
- `jakarta.servlet.http.HttpServletRequest`
- `jakarta.servlet.http.HttpServletResponse`

The API defines the types and behavior that Servlet containers and Servlet implementations work with.

### Servlet

A Servlet is an application component that implements the Servlet contract. For example, a class extending `HttpServlet` is a Servlet implementation:

```java
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        response.setContentType("text/plain");
        response.getWriter().write("Hello from Servlet!");
    }
}
```

In this example:
- `HttpServlet` is provided by the Servlet API.
- `HelloServlet` is our Servlet implementation.
- Tomcat manages and invokes the Servlet when a mapped request arrives.

A useful Java analogy is an interface and its implementation: the API defines the contract; the application class implements it.

## 3. What is a Servlet container?

A Servlet container is a runtime environment that manages the execution of Servlets.

Its responsibilities include:
- Receiving HTTP requests.
- Creating and providing request and response objects.
- Managing Servlet instances and their lifecycle.
- Applying Servlet URL mappings.
- Invoking the appropriate Servlet.

Apache Tomcat is an implementation of a Servlet container. Tomcat also provides the HTTP server functionality used by our application.

A Servlet does not independently listen on a network port. It relies on the container.

## 4. Servlet does not mean DispatcherServlet

A class implementing the Servlet contract can be a Servlet implementation, but it does not automatically become Spring's `DispatcherServlet`.

For example, `HelloServlet` is a Servlet. `DispatcherServlet` is a particular Servlet implementation supplied by Spring MVC.

Its inheritance chain is:

```text
DispatcherServlet
       |
FrameworkServlet
       |
HttpServlet
       |
Servlet interface
```

More precisely:
- `DispatcherServlet` extends `FrameworkServlet`.
- `FrameworkServlet` extends `HttpServlet`.
- `HttpServlet` implements the Servlet contract.

`DispatcherServlet` is special because it coordinates Spring MVC request processing. It delegates to components such as HandlerMapping and HandlerAdapter.

## 5. Why Tomcat invokes DispatcherServlet

Tomcat expects a Servlet when registering a Servlet through APIs such as `Tomcat.addServlet()`.

A Spring `@RestController` is a Spring-managed Java object; it is not itself a Servlet. Tomcat does not understand Spring MVC annotations such as `@RestController` and `@GetMapping`.

`DispatcherServlet` implements the Servlet contract, so Tomcat can invoke it. Spring MVC then finds and invokes the appropriate controller method.

## 6. Servlet registration and URL mapping

Registering a Servlet makes it known to Tomcat. Mapping associates a URL pattern with that Servlet.

In our embedded Tomcat learning project, we registered `DispatcherServlet` and mapped it to `/api/*`.

Conceptually:

```java
Tomcat.addServlet(context, "dispatcherServlet", dispatcherServlet);
context.addServletMappingDecoded("/api/*", "dispatcherServlet");
```

A Servlet implementation must be registered and mapped for Tomcat to route requests to it.

For example, Tomcat can route:
- `/hello` to `HelloServlet`
- `/api/books` to `DispatcherServlet`
- `/api/books/10` to `DispatcherServlet`

The URL mapping determines which Servlet receives the request.

## 7. Two routing layers

Do not confuse Tomcat's Servlet URL mapping with Spring MVC's HandlerMapping.

```text
HTTP Request
     |
     v
Tomcat — Servlet URL Mapping
     |
     v
DispatcherServlet
     |
     v
Spring MVC — HandlerMapping
     |
     v
Specific Controller Method
```

- **Tomcat Servlet mapping:** selects which Servlet receives the request.
- **Spring MVC HandlerMapping:** identifies the specific controller method that should handle the request.

For example, Tomcat may route `/api/books/10` to DispatcherServlet. Spring MVC's HandlerMapping then selects the controller method mapped to `GET /books/{id}`.

## 8. Spring MVC request-processing components

### DispatcherServlet
The Spring MVC Front Controller. It coordinates the request-processing workflow.

### HandlerMapping
Identifies the specific handler method that matches the incoming request.

### HandlerAdapter
Invokes the selected handler. It keeps DispatcherServlet independent of the invocation details of different handler types. A suitable HandlerAdapter can support a new handler type without requiring DispatcherServlet to be modified.

For annotation-based controllers, Spring MVC commonly uses `RequestMappingHandlerAdapter`. It also resolves method arguments such as `@PathVariable`, `@RequestParam`, and `@RequestBody`.

### HttpMessageConverter
Reads and writes HTTP message bodies. For example, it converts a returned Java object into JSON.

For JSON responses, `MappingJackson2HttpMessageConverter` integrates Jackson:
1. The controller returns a Java object.
2. Spring MVC selects a compatible converter.
3. Jackson serializes the object.
4. Spring MVC writes JSON to the HTTP response body.

Jackson performs serialization; Spring's converter integrates it into Spring MVC's HTTP processing.

If no suitable converter can write the return value, response writing fails. A typical exception is `HttpMessageNotWritableException`; the exact exception depends on the failure.

## 9. Spring Boot also uses DispatcherServlet

When Spring Boot is used with Spring MVC (for example, through `spring-boot-starter-web`), DispatcherServlet is still part of the request-processing architecture.

The difference is configuration:
- In our traditional Spring MVC project, we manually configured embedded Tomcat, registered DispatcherServlet, and mapped it.
- In Spring Boot, auto-configuration handles much of this setup.
- Spring MVC still uses DispatcherServlet, HandlerMapping, HandlerAdapter, and HttpMessageConverter.

Spring Boot does not replace Spring MVC. It simplifies application setup and configuration.

Spring Boot's default DispatcherServlet mapping is `/`, while our learning project explicitly used `/api/*`.

## 10. Responsibility summary

| Component | Responsibility |
|---|---|
| Servlet API | Defines the Servlet programming contract and related types |
| Servlet | Application component implementing the Servlet contract |
| Servlet container | Manages Servlet execution and lifecycle |
| Tomcat | Provides the Servlet container and HTTP server runtime |
| DispatcherServlet | Spring MVC Front Controller |
| HandlerMapping | Finds the specific handler method |
| HandlerAdapter | Invokes the selected handler |
| HttpMessageConverter | Reads/writes HTTP message bodies |

## Key takeaways

- The Servlet API is the contract; a Servlet is an implementation of that contract.
- Tomcat is the container that manages and invokes Servlets.
- Not every Servlet is a DispatcherServlet. DispatcherServlet is Spring MVC's specific implementation.
- A Spring controller is not a Servlet.
- Tomcat's URL mapping selects a Servlet; Spring MVC's HandlerMapping selects a controller method.
- Spring Boot still uses DispatcherServlet; it automates much of the configuration around it.
