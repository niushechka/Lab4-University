package university.metrics;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import university.model.Course;
import university.model.Enrollment;
import university.model.Student;
import university.repository.CourseRepository;
import university.service.EnrollmentService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

public final class MetricsHttpServer {
    private MetricsHttpServer() {
    }

    public static HttpServer start(
            int port,
            PrometheusMeterRegistry registry,
            EnrollmentService enrollmentService,
            CourseRepository repository,
            Student student) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        AtomicInteger nextCourseId = new AtomicInteger(100);

        server.createContext("/metrics", exchange -> {
            byte[] body = registry.scrape().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add(
                    "Content-Type", "text/plain; version=0.0.4; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            OutputStream os = exchange.getResponseBody();
            os.write(body);
            os.close();
        });

        server.createContext("/demo/success", exchange -> {
            int courseId = nextCourseId.getAndIncrement();
            repository.save(new Course(courseId, "Course-" + courseId));
            Enrollment enrollment = enrollmentService.enroll(student, courseId);
            writeText(exchange, 200,
                    "SUCCESS student=" + enrollment.getStudentId()
                            + " course=" + enrollment.getCourseId() + "\n");
        });

        server.createContext("/demo/error", exchange -> {
            try {
                enrollmentService.enroll(student, 9999);
                writeText(exchange, 200, "UNEXPECTED SUCCESS\n");
            } catch (IllegalArgumentException e) {
                writeText(exchange, 200, "ERROR " + e.getMessage() + "\n");
            }
        });

        server.createContext("/demo/duplicate", exchange -> {
            repository.save(new Course(1, "Algebra"));
            try {
                if (!repository.existsEnrollment(student.getId(), 1)) {
                    enrollmentService.enroll(student, 1);
                }
                enrollmentService.enroll(student, 1);
                writeText(exchange, 200, "UNEXPECTED SUCCESS\n");
            } catch (IllegalStateException e) {
                writeText(exchange, 200, "DUPLICATE " + e.getMessage() + "\n");
            }
        });

        server.start();
        return server;
    }

    private static void writeText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        OutputStream os = exchange.getResponseBody();
        os.write(body);
        os.close();
    }
}
