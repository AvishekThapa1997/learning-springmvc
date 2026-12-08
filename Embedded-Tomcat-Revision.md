# Embedded Tomcat — Revision Notes

## 1. Overview

Tomcat is a Servlet container. In our Spring MVC learning project, we embedded Tomcat and started it programmatically without Spring Boot.

The main components we worked with were:

- **Server:** Top-level Tomcat lifecycle component. It coordinates services and the overall server lifecycle.
- **Connector:** Handles network communication. It listens on a configured port, accepts connections, and processes the HTTP protocol.
- **Context:** Represents a deployed web application. It manages application-level components such as servlets, servlet mappings, filters, listeners, and web application resources.

## 2. Tomcat component hierarchy

A simplified Tomcat hierarchy is:

```text
Tomcat Server
    |
    └── Service
          |
          ├── Connector
          |
          └── Engine
                |
                └── Host
                      |
                      ├── Context (/books)
                      └── Context (/orders)
```

Multiple web applications can run inside the same Tomcat instance. For example, `/books` and `/orders` can be separate Contexts while sharing one Tomcat Server and one Connector.

Two Contexts do not imply two Tomcat instances or two JVMs.

## 3. Connector

The Connector is responsible for network communication between clients and Tomcat.

Its responsibilities include:

- Listening on a configured port.
- Accepting incoming network connections.
- Processing the configured protocol, such as HTTP.
- Passing requests into Tomcat's request-processing pipeline.

### Explicitly configuring the Connector

In our project, we configured the actual Connector directly:

```java
Connector connector = tomcat.getConnector();
connector.setPort(8080);
```

`tomcat.getConnector()` retrieves the default Connector, creating it if necessary. We then set the port on that Connector.

We previously encountered a connector initialization error:

```text
IllegalArgumentException: port out of range:-1
```

The Connector had an unset port (`-1`). Configuring the actual Connector explicitly resolved the issue.

Distinction:

- `tomcat.setPort(8080)` sets Tomcat's default port configuration.
- `connector.setPort(8080)` sets the port on the actual Connector instance.

For our bootstrap code, explicitly configuring the Connector made the intended port unambiguous.

## 4. Context

A Tomcat `Context` represents a web application.

We created the root application Context with:

```java
Context context = tomcat.addContext("", null);
```

The empty context path means the application is hosted at the root context path.

We registered the Spring `DispatcherServlet` and its URL mapping inside this Context:

```java
Tomcat.addServlet(context, "dispatcherServlet", dispatcherServlet);

context.addServletMappingDecoded(
    "/api/*",
    "dispatcherServlet"
);
```

The Context is the web-application boundary in which servlet registrations and mappings are configured.

## 5. Starting Tomcat

Our standalone Java application uses:

```java
tomcat.start();
tomcat.getServer().await();
```

### `start()`

Starts Tomcat's lifecycle components. This is the operation that starts the server.

### `await()`

Blocks the calling thread while the server waits for shutdown. In our standalone application, it keeps the `main()` thread waiting while Tomcat serves requests.

The two operations have different responsibilities:

- `start()` starts Tomcat.
- `await()` keeps the calling thread waiting for the server's shutdown.

## 6. Stopping and destroying Tomcat

We discussed two lifecycle operations:

```java
tomcat.stop();
tomcat.destroy();
```

### `stop()`

Stops Tomcat's running components and stops the application from serving requests. The servlet destruction lifecycle is also triggered as the web application is stopped.

### `destroy()`

Performs final cleanup of Tomcat's lifecycle components and releases associated resources.

Remember:

- `stop()` — stop operating.
- `destroy()` — perform final lifecycle cleanup.

Calling `stop()` means Tomcat has stopped serving requests, but it does not by itself mean the full destruction lifecycle has completed. Calling `destroy()` completes the explicit stop-and-destroy sequence.

## 7. Lifecycle listener

We registered a Tomcat lifecycle listener to observe the server's startup event:

```java
tomcat.getServer().addLifecycleListener(event -> {
    if (Lifecycle.AFTER_START_EVENT.equals(event.getType())) {
        System.out.println("Tomcat server started successfully!");
    }
});
```

The listener observes the Tomcat Server lifecycle. It does not, by itself, prove that the Spring MVC application or `DispatcherServlet` has initialized successfully.

Register the listener before calling `tomcat.start()` so the startup event is not missed.

## 8. Key distinctions

| Component or operation | Responsibility |
|---|---|
| Server | Overall Tomcat lifecycle and coordination |
| Connector | Network communication and protocol handling |
| Context | Represents and manages a web application |
| `start()` | Starts Tomcat |
| `await()` | Blocks the calling thread while waiting for shutdown |
| `stop()` | Stops Tomcat's running components |
| `destroy()` | Performs final lifecycle cleanup |

## 9. Revision questions

1. What are the responsibilities of Connector, Context, and Tomcat Server?
2. If two applications run under `/books/*` and `/orders/*` in the same Tomcat instance, how many Contexts are needed?
3. Why did we explicitly configure the Connector, and what did the port `-1` error mean?
4. What is the difference between `tomcat.start()` and `tomcat.getServer().await()`?
5. What is the difference between `stop()` and `destroy()`?
6. If Tomcat has been stopped but not destroyed, has it stopped serving requests? Is its lifecycle fully completed?

## 10. Important correction to retain

A successful Tomcat startup message only confirms the lifecycle event being observed. It does not guarantee that the Spring MVC application is correctly configured, that `DispatcherServlet` is initialized, or that a controller endpoint is available. Those require separate verification.
