package university.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

public class AppMetrics {
    private final Counter operationsTotal;
    private final Counter operationsSuccessTotal;
    private final Counter operationsErrorTotal;
    private final Counter enrollmentsSuccessTotal;
    private final Counter enrollmentsDuplicateTotal;
    private final Timer operationDuration;

    public AppMetrics(MeterRegistry registry) {
        this.operationsTotal = Counter.builder("application_operations_total")
                .description("Total enrollment operations")
                .register(registry);
        this.operationsSuccessTotal = Counter.builder("application_operations_success_total")
                .description("Successful enrollment operations")
                .register(registry);
        this.operationsErrorTotal = Counter.builder("application_operations_error_total")
                .description("Failed enrollment operations")
                .register(registry);
        this.enrollmentsSuccessTotal = Counter.builder("university_enrollments_success_total")
                .description("Successful student course enrollments")
                .register(registry);
        this.enrollmentsDuplicateTotal = Counter.builder("university_enrollments_duplicate_total")
                .description("Duplicate enrollment attempts")
                .register(registry);
        this.operationDuration = Timer.builder("application_operation_duration_seconds")
                .description("Enrollment operation duration")
                .register(registry);
    }

    public Counter getOperationsTotal() {
        return operationsTotal;
    }

    public Counter getOperationsSuccessTotal() {
        return operationsSuccessTotal;
    }

    public Counter getOperationsErrorTotal() {
        return operationsErrorTotal;
    }

    public Counter getEnrollmentsSuccessTotal() {
        return enrollmentsSuccessTotal;
    }

    public Counter getEnrollmentsDuplicateTotal() {
        return enrollmentsDuplicateTotal;
    }

    public Timer getOperationDuration() {
        return operationDuration;
    }
}
