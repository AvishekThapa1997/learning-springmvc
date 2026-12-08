package com.learning;

import java.util.function.Consumer;
import java.util.function.Function;

import org.apache.catalina.Context;
import org.apache.catalina.Lifecycle;
import org.apache.catalina.LifecycleEvent;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Server;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import com.learning.config.RootConfig;
import com.learning.config.WebConfig;

public class Main {

	private static AnnotationConfigApplicationContext setUpDispatcherServlet(Context context) {
		AnnotationConfigWebApplicationContext webApplicationContext = new AnnotationConfigWebApplicationContext();
		AnnotationConfigApplicationContext rootContext = new AnnotationConfigApplicationContext();
		rootContext.register(RootConfig.class);
		rootContext.refresh();
		webApplicationContext.setParent(rootContext);
		webApplicationContext.register(WebConfig.class);
		// webApplicationContext.refresh();
		DispatcherServlet dispatcherServlet = new DispatcherServlet(webApplicationContext);
		Tomcat.addServlet(context, "dispatcherServlet", dispatcherServlet);
		context.addServletMapping("/api/*", "dispatcherServlet");
		return rootContext;
	}

	public static void main(String[] args) throws LifecycleException {
		Tomcat tomcat = new Tomcat();
		Connector connector = new Connector();
		connector.setPort(8080);
		tomcat.setConnector(connector);
		Context context = tomcat.addContext("", null);
		var rootContext = setUpDispatcherServlet(context);
		Server server = tomcat.getServer();

		tomcat.start();
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			System.out.println("Shutting down application...");

			try {
				tomcat.stop();
				tomcat.destroy();

				System.out.println("Application shutdown completed.");
			}
			catch (Exception e) {
				e.printStackTrace();
			}
			finally {
				rootContext.close();
			}
		}));
		server.await();

	}

}