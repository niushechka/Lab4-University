package university;

import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import university.metrics.AppMetrics;
import university.metrics.MetricsHttpServer;
import university.model.Student;
import university.repository.CourseRepository;
import university.repository.InMemoryCourseRepository;
import university.service.EnrollmentService;

public class Application {
    private static final int METRICS_PORT = 8081;

    public static void main(String[] args) throws Exception {
        PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        AppMetrics metrics = new AppMetrics(registry);

        CourseRepository repository = new InMemoryCourseRepository();
        EnrollmentService enrollmentService = new EnrollmentService(repository, metrics);
        Student student = new Student(1, "Ivan Ivanov");

        MetricsHttpServer.start(
                METRICS_PORT, registry, enrollmentService, repository, student);

        System.out.println("Metrics:   http://localhost:" + METRICS_PORT + "/metrics");
        System.out.println("SUCCESS:   http://localhost:" + METRICS_PORT + "/demo/success");
        System.out.println("ERROR:     http://localhost:" + METRICS_PORT + "/demo/error");
        System.out.println("DUPLICATE: http://localhost:" + METRICS_PORT + "/demo/duplicate");
        System.out.println("Application is running. Press Ctrl+C to stop.");
        Thread.currentThread().join();
    }
}
