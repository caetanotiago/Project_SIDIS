package isep.psoft.aisafe.maintenance.saga;

public final class SagaMessages {

    public static final String COMMANDS_EXCHANGE = "aisafe.saga.commands";
    public static final String VERIFY_WINDOW_ROUTING_KEY = "maintenance.verify-maintenance-window";
    public static final String COMMANDS_QUEUE = "maintenance.saga-commands";
    public static final String COMMANDS_DLQ = COMMANDS_QUEUE + ".dlq";

    public static final String SAGA_ID_HEADER = "x-saga-id";
    public static final String SAGA_STEP_HEADER = "x-saga-step";
    public static final String TRACEPARENT_HEADER = "traceparent";

    public static final String VERIFY_WINDOW = "VerifyMaintenanceWindow";
    public static final String WINDOW_VERIFIED = "MaintenanceWindowVerified";
    public static final String WINDOW_REJECTED = "MaintenanceWindowRejected";

    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String UNKNOWN_AIRCRAFT = "UNKNOWN_AIRCRAFT";
    public static final String INVALID_COMMAND = "INVALID_COMMAND";

    public static final int SCHEMA_VERSION = 1;

    private SagaMessages() {
    }
}
