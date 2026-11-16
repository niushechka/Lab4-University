package university.service;

import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import university.metrics.AppMetrics;
import university.model.Course;
import university.model.Enrollment;
import university.model.Student;
import university.repository.CourseRepository;

public class EnrollmentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EnrollmentService.class);

    private final CourseRepository courseRepository;
    private final AppMetrics metrics;

    public EnrollmentService(CourseRepository courseRepository, AppMetrics metrics) {
        this.courseRepository = courseRepository;
        this.metrics = metrics;
    }

    public Enrollment enroll(Student student, int courseId) {
        Timer.Sample sample = Timer.start();
        metrics.getOperationsTotal().increment();
        try {
            if (student == null) {
                LOGGER.error("Enrollment failed: student must not be null, courseId={}", courseId);
                metrics.getOperationsErrorTotal().increment();
                throw new IllegalArgumentException("Student must not be null");
            }

            LOGGER.info("Enrollment request: student {} (id={}) to course id={}",
                    student.getName(), student.getId(), courseId);

            Course course = courseRepository.findById(courseId);
            if (course == null) {
                LOGGER.error("Enrollment failed: course id={} not found for student id={}",
                        courseId, student.getId());
                metrics.getOperationsErrorTotal().increment();
                throw new IllegalArgumentException("Course not found: " + courseId);
            }
            if (courseRepository.existsEnrollment(student.getId(), courseId)) {
                LOGGER.warn("Student {} is already enrolled in course {}",
                        student.getName(), course.getTitle());
                metrics.getEnrollmentsDuplicateTotal().increment();
                throw new IllegalStateException(
                        "Student " + student.getId() + " is already enrolled in course " + courseId);
            }
            Enrollment enrollment = new Enrollment(student.getId(), courseId);
            courseRepository.saveEnrollment(enrollment);
            LOGGER.info("Student {} enrolled in course {}",
                    student.getName(), course.getTitle());
            metrics.getOperationsSuccessTotal().increment();
            metrics.getEnrollmentsSuccessTotal().increment();
            return enrollment;
        } finally {
            sample.stop(metrics.getOperationDuration());
        }
    }
}
