package ru.sorokin.tutorservice.ui.web;

import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import ru.sorokin.tutorservice.ApplicationServices;

import java.nio.file.Files;
import java.nio.file.Path;

public final class WebMain {
    private WebMain() {
    }

    public static void main(String[] args) throws Exception {
        var services = ApplicationServices.fromEnvironment();
        int port = Integer.parseInt(System.getenv().getOrDefault("TUTOR_WEB_PORT", "8080"));
        Path baseDirectory = Files.createDirectories(Path.of("build", "tomcat").toAbsolutePath());

        var tomcat = new Tomcat();
        tomcat.setBaseDir(baseDirectory.toString());
        tomcat.setPort(port);
        tomcat.getConnector().setProperty("address", "127.0.0.1");

        var context = tomcat.addContext("", baseDirectory.toString());
        Tomcat.addServlet(context, "catalog", new CatalogServlet(services));
        context.addServletMappingDecoded("/", "catalog", false);
        Tomcat.addServlet(context, "schedule", new ScheduleServlet(services));
        context.addServletMappingDecoded("/schedule", "schedule", false);
        Tomcat.addServlet(context, "booking", new BookingServlet(services));
        context.addServletMappingDecoded("/book", "booking", false);
        Tomcat.addServlet(context, "lessons", new LessonsServlet(services));
        context.addServletMappingDecoded("/lessons", "lessons", false);
        Tomcat.addServlet(context, "manage", new CatalogManagementServlet(services));
        context.addServletMappingDecoded("/manage", "manage", false);

        tomcat.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(tomcat)));
        System.out.println("Tutor Service: http://127.0.0.1:" + tomcat.getConnector().getLocalPort() + "/");
        tomcat.getServer().await();
    }

    private static void stop(Tomcat tomcat) {
        try {
            tomcat.stop();
            tomcat.destroy();
        } catch (LifecycleException e) {
            System.err.println("Could not stop Tomcat: " + e.getMessage());
        }
    }
}
