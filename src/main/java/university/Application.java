package university;

import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import university.metrics.AppMetrics;
import university.metrics.MetricsHttpServer;
import university.model.Course;
import university.model.Enrollment;
import university.model.Student;
import university.repository.CourseRepository;
import university.repository.InMemoryCourseRepository;
import university.service.EnrollmentService;

public class Application {
    private static final int METRICS_PORT = 8081;

    public static void main(String[] args) throws Exception {
        PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        AppMetrics metrics = new AppMetrics(registry);
        MetricsHttpServer.start(METRICS_PORT, registry);

        CourseRepository repository = new InMemoryCourseRepository();
        EnrollmentService enrollmentService = new EnrollmentService(repository, metrics);

        repository.save(new Course(1, "Algebra"));
        repository.save(new Course(2, "Geometry"));
        Student student = new Student(1, "Ivan Ivanov");

        Enrollment enrollment = enrollmentService.enroll(student, 1);
        System.out.println("Enrolled: student " + enrollment.getStudentId()
                + " -> course " + enrollment.getCourseId());

        Enrollment second = enrollmentService.enroll(student, 2);
        System.out.println("Enrolled: student " + second.getStudentId()
                + " -> course " + second.getCourseId());

        try {
            enrollmentService.enroll(student, 1);
        } catch (IllegalStateException e) {
            System.out.println("Duplicate enrollment forbidden: " + e.getMessage());
        }

        try {
            enrollmentService.enroll(student, 99);
        } catch (IllegalArgumentException e) {
            System.out.println("Missing course handled: " + e.getMessage());
        }

        System.out.println("Metrics endpoint: http://localhost:" + METRICS_PORT + "/metrics");
        System.out.println("Application is running. Press Ctrl+C to stop.");
        Thread.currentThread().join();
    }
}
