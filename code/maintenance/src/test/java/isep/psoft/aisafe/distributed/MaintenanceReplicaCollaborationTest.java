package isep.psoft.aisafe.distributed;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import isep.psoft.aisafe.maintenance.bootstrap.ReferenceTemplatesBootstrap;
import isep.psoft.aisafe.maintenance.command.MaintenanceStateRepublisher;
import isep.psoft.aisafe.maintenance.domain.MaintenanceTemplate;
import isep.psoft.aisafe.maintenance.saga.MaintenanceWindowCommandHandler;
import isep.psoft.aisafe.maintenance.saga.SagaCommandLogRepository;
import isep.psoft.aisafe.maintenance.saga.VerifyMaintenanceWindowCommand;
import isep.psoft.aisafe.support.InProcessEventBus;
import isep.sidis.common.http.AisafeHeaders;
import isep.sidis.common.messaging.IntegrationEvent;
import isep.sidis.common.security.JwtTokenProvider;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MaintenanceReplicaCollaborationTest {

    private static final String SERVICE_KEY = "it-service-key";
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final String A_CHECK_ID = MaintenanceTemplate.referenceId(ReferenceTemplatesBootstrap.A_CHECK);

    private static final Map<String, String> AIRCRAFT_STATUS = new ConcurrentHashMap<>();
    private static final AtomicInteger AIRCRAFT_GETS = new AtomicInteger();

    private static final InProcessEventBus BUS = new InProcessEventBus();
    private static HttpServer aircraftManagement;
    private static String am;
    private static ConfigurableApplicationContext replicaA;
    private static ConfigurableApplicationContext replicaB;
    private static String urlA;
    private static String urlB;
    private static String tech;
    private static String supervisor;
    private static String atcc;

    private static String templateOnB;
    private static String recordOnA;
    private static String recordOnB;

    @BeforeAll
    static void startReplicas() throws IOException {
        AIRCRAFT_STATUS.put("CS-TUA", "AVAILABLE");
        AIRCRAFT_STATUS.put("CS-TUE", "AVAILABLE");
        AIRCRAFT_STATUS.put("CS-TUF", "IN_FLIGHT");
        aircraftManagement = startAircraftManagementStub();
        am = "http://localhost:" + aircraftManagement.getAddress().getPort();

        int portA = freePort();
        int portB = freePort();
        urlA = "http://localhost:" + portA;
        urlB = "http://localhost:" + portB;
        replicaA = startReplica("A", portA, urlB);
        replicaB = startReplica("B", portB, urlA);

        JwtTokenProvider jwt = replicaA.getBean(JwtTokenProvider.class);
        tech = jwt.generateToken("tech-it", List.of("ROLE_MAINTENANCE_TECHNICIAN"));
        supervisor = jwt.generateToken("sup-it", List.of("ROLE_MAINTENANCE_SUPERVISOR"));
        atcc = jwt.generateToken("atcc-it", List.of("ROLE_ATCC"));
    }

    @AfterAll
    static void stopAll() {
        if (replicaA != null) replicaA.close();
        if (replicaB != null && replicaB.isActive()) replicaB.close();
        if (aircraftManagement != null) aircraftManagement.stop(0);
    }

    @Test
    @Order(1)
    void aTemplateCreatedOnOneReplicaReachesTheReadModelOfTheOther() throws Exception {
        assertEquals(4, json(send("GET", urlA + "/api/maintenance-templates", null, tech)).size());

        HttpResponse<String> created = send("POST", urlB + "/api/maintenance-templates",
                "{\"name\":\"Avionics Software Update\",\"type\":\"modification\",\"applicableModels\":[\"A320\"],"
                        + "\"checklist\":[\"Load software\",\"Run self-test\"],\"calendarDaysInterval\":30}", tech);
        assertEquals(201, created.statusCode(), created.body());
        assertTrue(created.headers().firstValue("Location").isPresent());
        templateOnB = json(created).get("id").asString();

        HttpResponse<String> fromA = send("GET", urlA + "/api/maintenance-templates/" + templateOnB, null, tech);
        assertEquals(200, fromA.statusCode());
        assertEquals("MODIFICATION", json(fromA).get("type").asString());
        assertEquals(5, json(send("GET", urlA + "/api/maintenance-templates", null, tech)).size());
        assertTrue(BUS.published().stream().anyMatch(e -> e.eventType().equals("MaintenanceTemplateCreated")
                && e.aggregateId().equals(templateOnB) && e.sourceInstance().equals("it-maintenance-B")));

        assertEquals(400, send("POST", urlA + "/api/maintenance-templates",
                "{\"name\":\"avionics software update\",\"type\":\"INSPECTION\",\"applicableModels\":[\"A320\"],\"checklist\":[\"x\"]}",
                tech).statusCode());
        assertEquals(400, send("POST", urlA + "/api/maintenance-templates",
                "{\"name\":\"Other\",\"type\":\"INSPECTION\",\"applicableModels\":[\"X999\"],\"checklist\":[\"x\"]}",
                tech).statusCode());
    }

    @Test
    @Order(2)
    void recordsAreWrittenByTheReplicaThatReceivesThemAndTheAircraftGoesUnderMaintenance() throws Exception {
        HttpResponse<String> onA = send("POST", urlA + "/api/maintenance-records", record("CS-TUA", A_CHECK_ID, null), tech);
        assertEquals(201, onA.statusCode(), onA.body());
        recordOnA = json(onA).get("id").asString();
        assertEquals("IN_PROGRESS", json(onA).get("status").asString());
        assertEquals("it-maintenance-A", json(onA).get("ownerInstance").asString());
        assertEquals(4, json(onA).get("checklist").size());
        assertEquals("UNDER_MAINTENANCE", AIRCRAFT_STATUS.get("CS-TUA"));

        HttpResponse<String> secondOnA = send("POST", urlA + "/api/maintenance-records", record("cs-tua", templateOnB, "avionics"), tech);
        assertEquals(201, secondOnA.statusCode(), secondOnA.body());
        HttpResponse<String> onB = send("POST", urlB + "/api/maintenance-records", record("CS-TUA", templateOnB, null), tech);
        assertEquals(201, onB.statusCode(), onB.body());
        recordOnB = json(onB).get("id").asString();

        assertEquals(409, send("POST", urlA + "/api/maintenance-records", record("CS-TUF", A_CHECK_ID, null), tech).statusCode());
        assertEquals(404, send("POST", urlA + "/api/maintenance-records", record("CS-XXX", A_CHECK_ID, null), tech).statusCode());
        assertEquals(400, send("POST", urlA + "/api/maintenance-records", record("CS-TUE", templateOnB, null), tech).statusCode());
        assertEquals(400, send("POST", urlA + "/api/maintenance-records",
                "{\"aircraftRegistration\":\"CS-TUA\",\"templateId\":\"" + A_CHECK_ID + "\",\"description\":\"x\","
                        + "\"startDate\":\"" + LocalDate.now().plusDays(3) + "\",\"expectedDurationMinutes\":60}", tech).statusCode());
        assertEquals("IN_FLIGHT", AIRCRAFT_STATUS.get("CS-TUF"));
    }

    @Test
    @Order(3)
    void aircraftEventsKeepTheLocalCopySoAircraftManagementIsNotAskedAgain() throws Exception {
        BUS.deliverFromOtherService(aircraftEvent("AircraftStatusChanged", "CS-TUA", "A320", "UNDER_MAINTENANCE", 7));
        int before = AIRCRAFT_GETS.get();

        assertEquals(200, send("GET", urlA + "/api/maintenance-records/aircraft/CS-TUA", null, tech).statusCode());
        assertEquals(200, send("GET", urlB + "/api/maintenance-records/aircraft/CS-TUA", null, tech).statusCode());

        assertEquals(before, AIRCRAFT_GETS.get());
    }

    @Test
    @Order(4)
    void everyReplicaAnswersEveryQueryFromItsOwnReadModel() throws Exception {
        HttpResponse<String> fromA = send("GET", urlA + "/api/maintenance-records/" + recordOnB, null, tech);
        assertEquals(200, fromA.statusCode());
        assertEquals("it-maintenance-B", json(fromA).get("ownerInstance").asString());
        assertTrue(json(fromA).get("_links").get("self").get("href").asString().startsWith(urlA));
        assertTrue(fromA.headers().firstValue(AisafeHeaders.PARTIAL_RESPONSE).isEmpty());
        assertEquals(404, send("GET", urlA + "/api/maintenance-records/missing-id", null, tech).statusCode());

        List<String> ongoingA = ids(json(send("GET", urlA + "/api/maintenance-records/ongoing", null, supervisor)).get("content"));
        List<String> ongoingB = ids(json(send("GET", urlB + "/api/maintenance-records/ongoing", null, supervisor)).get("content"));
        assertEquals(3, ongoingA.size());
        assertEquals(ongoingA, ongoingB);

        JsonNode page = json(send("GET", urlB + "/api/maintenance-records/aircraft/CS-TUA?page=0&size=2", null, tech));
        assertEquals(3, page.get("totalElements").asInt());
        assertEquals(2, page.get("content").size());
        assertEquals(2, page.get("totalPages").asInt());
        assertEquals(404, send("GET", urlB + "/api/maintenance-records/aircraft/CS-XXX", null, tech).statusCode());

        assertEquals(1, json(send("GET", urlB + "/api/maintenance-records?component=AVIONICS", null, tech)).get("totalElements").asInt());
        assertEquals(0, json(send("GET", urlB + "/api/maintenance-records?to=" + LocalDate.now().minusDays(1), null, tech))
                .get("totalElements").asInt());
        assertEquals(400, send("GET", urlB + "/api/maintenance-records?from=2026-12-01&to=2026-01-01", null, tech).statusCode());
    }

    @Test
    @Order(5)
    void commandsAreExecutedByTheOwnerAndTheirEventsReachEveryReplica() throws Exception {
        HttpResponse<String> categorized = send("PATCH", urlA + "/api/maintenance-records/" + recordOnB + "/component",
                "{\"component\":\"engine\"}", tech);
        assertEquals(200, categorized.statusCode(), categorized.body());
        assertEquals("ENGINE", json(send("GET", urlA + "/api/maintenance-records/" + recordOnB, null, tech)).get("component").asString());
        assertTrue(BUS.published().stream().anyMatch(e -> e.eventType().equals("MaintenanceRecordCategorized")
                && e.sourceInstance().equals("it-maintenance-B")));

        HttpResponse<String> completed = send("PATCH", urlA + "/api/maintenance-records/" + recordOnB + "/complete",
                "{\"notes\":\"Software updated\",\"cost\":1200.50,\"actualDurationMinutes\":90,\"aircraftFlightHours\":1500}", tech);
        assertEquals(200, completed.statusCode(), completed.body());
        assertEquals("COMPLETED", json(completed).get("status").asString());
        assertEquals("false", completed.headers().firstValue("X-Aircraft-Released").orElse(null));
        assertEquals("UNDER_MAINTENANCE", AIRCRAFT_STATUS.get("CS-TUA"));
        assertEquals("COMPLETED", json(send("GET", urlA + "/api/maintenance-records/" + recordOnB, null, tech)).get("status").asString());

        assertEquals(409, send("PATCH", urlA + "/api/maintenance-records/" + recordOnB + "/complete",
                "{\"notes\":\"again\",\"cost\":1,\"actualDurationMinutes\":1}", tech).statusCode());
        assertEquals(409, send("PATCH", urlA + "/api/maintenance-records/" + recordOnB + "/component",
                "{\"component\":\"ENGINE\"}", tech).statusCode());
        assertEquals(400, send("PATCH", urlA + "/api/maintenance-records/" + recordOnA + "/complete",
                "{\"notes\":\"x\",\"cost\":-1,\"actualDurationMinutes\":10}", tech).statusCode());
    }

    @Test
    @Order(6)
    void theAircraftIsReleasedWhenItsLastOngoingRecordIsCompleted() throws Exception {
        List<String> ongoing = ids(json(send("GET", urlA + "/api/maintenance-records/ongoing", null, supervisor)).get("content"));
        assertEquals(2, ongoing.size());

        HttpResponse<String> r1 = send("PATCH", urlB + "/api/maintenance-records/" + ongoing.get(0) + "/complete",
                "{\"notes\":\"done\",\"cost\":5000,\"actualDurationMinutes\":600,\"aircraftFlightHours\":1500}", tech);
        assertEquals("false", r1.headers().firstValue("X-Aircraft-Released").orElse(null));
        HttpResponse<String> r2 = send("PATCH", urlB + "/api/maintenance-records/" + ongoing.get(1) + "/complete",
                "{\"notes\":\"done\",\"cost\":800,\"actualDurationMinutes\":300,\"aircraftFlightHours\":1500}", tech);
        assertEquals(200, r2.statusCode(), r2.body());
        assertEquals("true", r2.headers().firstValue("X-Aircraft-Released").orElse(null));
        assertEquals("AVAILABLE", AIRCRAFT_STATUS.get("CS-TUA"));
    }

    @Test
    @Order(7)
    void statisticsAreComputedOnAnyReplicaFromItsReadModel() throws Exception {
        JsonNode hours = json(send("GET", urlB + "/api/maintenance-records/statistics/hours", null, atcc));
        assertEquals(90 + 600 + 300, hours.get("totalMinutes").asLong());
        assertEquals(16.5, hours.get("totalHours").asDouble());

        JsonNode costs = json(send("GET", urlA + "/api/maintenance-records/reports/costs?groupBy=MODEL", null, atcc));
        assertEquals(7000.50, costs.get("totalCost").asDouble());
        assertEquals("A320", costs.get("items").get(0).get("key").asString());
        assertEquals(400, send("GET", urlA + "/api/maintenance-records/reports/costs?groupBy=COLOR", null, atcc).statusCode());

        JsonNode turnaround = json(send("GET", urlB + "/api/maintenance-records/reports/turnaround", null, supervisor));
        assertEquals(3, turnaround.get("items").get(0).get("completedRecords").asLong());
        assertEquals(330.0, turnaround.get("items").get(0).get("averageMinutes").asDouble());
    }

    @Test
    @Order(8)
    void alertsUseTheLocalCopiesOfTheFleetAndOfTheScheduledFlights() throws Exception {
        BUS.deliverFromOtherService(IntegrationEvent.create("ScheduledFlightCreated", Instant.now(), "flightroutes",
                "flightroutes-1", "f-1", Map.of("flightId", "f-1", "aircraftRegistration", "CS-TUE",
                        "estimatedFlightTime", 30000, "status", "SCHEDULED", "version", 0)));

        JsonNode alerts = json(send("GET", urlA + "/api/maintenance-alerts", null, atcc));
        List<String> keys = new ArrayList<>();
        alerts.forEach(a -> keys.add(a.get("aircraftRegistration").asString() + "|" + a.get("templateName").asString()
                + "|" + a.get("trigger").asString()));

        assertTrue(keys.contains("CS-TUA|C-Check Heavy Maintenance|CALENDAR_DAYS"), keys.toString());
        assertFalse(keys.stream().anyMatch(k -> k.startsWith("CS-TUA|A-Check")), keys.toString());
        assertTrue(keys.contains("CS-TUE|A-Check Inspection|CALENDAR_DAYS"), keys.toString());
        assertTrue(keys.contains("CS-TUE|A-Check Inspection|FLIGHT_HOURS"), keys.toString());
        assertFalse(keys.contains("CS-TUE|C-Check Heavy Maintenance|CALENDAR_DAYS"), keys.toString());
        assertFalse(keys.stream().anyMatch(k -> k.startsWith("CS-TUG")), keys.toString());
    }

    @Test
    @Order(9)
    void securityRulesAndPeerAuthentication() throws Exception {
        String uri = "/api/maintenance-records/ongoing";
        assertEquals(401, send("GET", urlB + uri, null, supervisor, Map.of(AisafeHeaders.PEER_HOPS, "1")).statusCode());
        assertEquals(401, send("GET", urlB + uri, null, supervisor,
                Map.of(AisafeHeaders.PEER_HOPS, "1", AisafeHeaders.SERVICE_KEY, "wrong")).statusCode());
        assertEquals(400, send("GET", urlB + uri, null, supervisor,
                Map.of(AisafeHeaders.PEER_HOPS, "2", AisafeHeaders.SERVICE_KEY, SERVICE_KEY)).statusCode());
        assertEquals(200, send("GET", urlB + uri, null, supervisor,
                Map.of(AisafeHeaders.PEER_HOPS, "1", AisafeHeaders.SERVICE_KEY, SERVICE_KEY)).statusCode());

        HttpResponse<String> noToken = HTTP.send(HttpRequest.newBuilder(URI.create(urlA + uri)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, noToken.statusCode());
        assertEquals(403, send("POST", urlA + "/api/maintenance-records", record("CS-TUA", A_CHECK_ID, null), atcc).statusCode());
        assertEquals(403, send("GET", urlA + "/api/maintenance-alerts", null, tech).statusCode());
        assertEquals(403, send("GET", urlA + uri, null, tech).statusCode());
    }

    @Test
    @Order(10)
    void aNewReplicaCatchesUpWhenTheOthersRepublishTheirState() throws Exception {
        int portC = freePort();
        String urlC = "http://localhost:" + portC;
        ConfigurableApplicationContext replicaC = startReplica("C", portC, urlA + "," + urlB);
        try {
            assertEquals(0, json(send("GET", urlC + "/api/maintenance-records/aircraft/CS-TUA", null, tech)).get("totalElements").asInt());

            replicaA.getBean(MaintenanceStateRepublisher.class).republishOwnedState("sync requested by it-maintenance-C");
            replicaB.getBean(MaintenanceStateRepublisher.class).republishOwnedState("sync requested by it-maintenance-C");

            assertEquals(3, json(send("GET", urlC + "/api/maintenance-records/aircraft/CS-TUA", null, tech)).get("totalElements").asInt());
            assertEquals(json(send("GET", urlA + "/api/maintenance-records/reports/turnaround", null, supervisor)),
                    json(send("GET", urlC + "/api/maintenance-records/reports/turnaround", null, supervisor)));
        } finally {
            replicaC.close();
        }
    }

    @Test
    @Order(11)
    void whenTheOwnerIsDownItsDataIsStillReadableButItsRecordsCannotBeChanged() throws Exception {
        replicaB.close();

        HttpResponse<String> read = send("GET", urlA + "/api/maintenance-records/" + recordOnB, null, tech);
        assertEquals(200, read.statusCode());
        assertTrue(read.headers().firstValue(AisafeHeaders.PARTIAL_RESPONSE).isEmpty());
        assertEquals(3, json(send("GET", urlA + "/api/maintenance-records/aircraft/CS-TUA", null, tech)).get("totalElements").asInt());

        assertEquals(503, send("PATCH", urlA + "/api/maintenance-records/" + recordOnB + "/component",
                "{\"component\":\"ENGINE\"}", tech).statusCode());

        String id = json(send("POST", urlA + "/api/maintenance-records", record("CS-TUE", A_CHECK_ID, null), tech)).get("id").asString();
        HttpResponse<String> completed = send("PATCH", urlA + "/api/maintenance-records/" + id + "/complete",
                "{\"notes\":\"done\",\"cost\":100,\"actualDurationMinutes\":60}", tech);
        assertEquals(200, completed.statusCode(), completed.body());
        assertEquals("true", completed.headers().firstValue("X-Aircraft-Released").orElse(null));
        assertEquals("AVAILABLE", AIRCRAFT_STATUS.get("CS-TUE"));
    }

    @Test
    @Order(12)
    void sagaStepT3aChecksTheMaintenanceWindowAndDuplicateCommandsAreNotProcessedAgain() throws Exception {
        JwtTokenProvider jwt = replicaA.getBean(JwtTokenProvider.class);
        String planner = jwt.generateToken("planner-it", List.of("ROLE_FLIGHT_PLANNER"));
        String auditor = jwt.generateToken("auditor-it", List.of("ROLE_AUDITOR"));
        Instant tomorrow = Instant.now().plus(Duration.ofDays(1));

        JsonNode free = json(send("GET", urlA + "/api/v3/maintenance-windows/CS-TUF?from=" + tomorrow + "&to="
                + tomorrow.plus(Duration.ofHours(2)), null, planner));
        assertTrue(free.get("available").asBoolean(), free.toString());

        Instant later = Instant.now().plus(Duration.ofDays(111));
        JsonNode due = json(send("GET", urlA + "/api/v3/maintenance-windows/CS-TUF?from=" + later + "&to="
                + later.plus(Duration.ofHours(2)), null, planner));
        assertFalse(due.get("available").asBoolean());
        assertEquals("MAINTENANCE_DUE", due.get("reason").asString());
        assertEquals("DUE_CALENDAR_DAYS", due.get("findings").get(0).get("type").asString());

        assertEquals(403, send("GET", urlA + "/api/v3/maintenance-windows/CS-TUF?from=" + tomorrow + "&to="
                + tomorrow.plus(Duration.ofHours(2)), null, tech).statusCode());
        assertEquals(400, send("GET", urlA + "/api/v3/maintenance-windows/CS-TUF?from=" + tomorrow + "&to="
                + tomorrow.minus(Duration.ofHours(2)), null, planner).statusCode());

        String recordId = json(send("POST", urlA + "/api/maintenance-records", record("CS-TUE", A_CHECK_ID, null), tech))
                .get("id").asString();
        MaintenanceWindowCommandHandler handler = replicaA.getBean(MaintenanceWindowCommandHandler.class);
        VerifyMaintenanceWindowCommand command = new VerifyMaintenanceWindowCommand(UUID.randomUUID().toString(),
                "VerifyMaintenanceWindow", 1, "saga-it-1", "SFO", "T3a", "CS-TUE", tomorrow,
                tomorrow.plus(Duration.ofHours(2)), null, Instant.now());

        MaintenanceWindowCommandHandler.Handled first = handler.handle(command);
        assertFalse(first.duplicate());
        assertEquals("FAILURE", first.reply().outcome());
        assertEquals("ONGOING_MAINTENANCE", first.reply().reason());

        MaintenanceWindowCommandHandler.Handled again = handler.handle(command);
        assertTrue(again.duplicate());
        assertEquals(first.reply(), again.reply(), "the duplicate gets exactly the stored reply");

        VerifyMaintenanceWindowCommand unknown = new VerifyMaintenanceWindowCommand(UUID.randomUUID().toString(),
                "VerifyMaintenanceWindow", 1, "saga-it-2", "SFO", "T3a", "CS-ZZZ", tomorrow,
                tomorrow.plus(Duration.ofHours(2)), null, Instant.now());
        assertEquals("UNKNOWN_AIRCRAFT", handler.handle(unknown).reply().reason());
        VerifyMaintenanceWindowCommand badWindow = new VerifyMaintenanceWindowCommand(UUID.randomUUID().toString(),
                "VerifyMaintenanceWindow", 1, "saga-it-3", "SFO", "T3a", "CS-TUF", tomorrow, tomorrow, null,
                Instant.now());
        assertEquals("INVALID_COMMAND", handler.handle(badWindow).reply().reason());
        assertTrue(replicaA.getBean(SagaCommandLogRepository.class)
                .existsById(unknown.commandId()), "the failure reply is stored too");

        JsonNode logged = json(send("GET", urlA + "/api/v3/saga-commands/" + command.commandId(), null, auditor));
        assertEquals(2, logged.get("deliveries").asInt());
        assertEquals("it-maintenance-A", logged.get("handledBy").asString());

        assertEquals(200, send("PATCH", urlA + "/api/maintenance-records/" + recordId + "/complete",
                "{\"notes\":\"done\",\"cost\":100,\"actualDurationMinutes\":60}", tech).statusCode());
    }

    private static IntegrationEvent<Map<String, Object>> aircraftEvent(String type, String reg, String model,
                                                                       String status, long version) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("registrationNumber", reg);
        payload.put("modelName", model);
        payload.put("status", status);
        payload.put("version", version);
        return IntegrationEvent.create(type, Instant.now(), "aircraftmanagement", "aircraftmanagement-1", reg, payload);
    }

    private static String record(String registration, String templateId, String component) {
        return "{\"aircraftRegistration\":\"" + registration + "\",\"templateId\":\"" + templateId + "\","
                + "\"description\":\"IT record\",\"startDate\":\"" + LocalDate.now() + "\",\"expectedDurationMinutes\":120"
                + (component == null ? "" : ",\"component\":\"" + component + "\"") + "}";
    }

    private static ConfigurableApplicationContext startReplica(String name, int port, String peerUrl) {
        return BUS.start(name,
                "--server.port=" + port,
                "--aisafe.instance-id=it-maintenance-" + name,
                "--spring.datasource.url=jdbc:h2:mem:it-maintenance-" + name + "-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1",
                "--aisafe.peers.urls=" + peerUrl,
                "--services.aircraft.urls=" + am,
                "--aisafe.security.service-key=" + SERVICE_KEY,
                "--aisafe.http.read-timeout=2s",
                "--aisafe.http.max-retries=0",
                "--maintenance.demo.enabled=false",
                "--logging.file.name=target/it-logs/maintenance-" + name + ".log");
    }

    private static HttpServer startAircraftManagementStub() throws IOException {
        LocalDate now = LocalDate.now();
        Map<String, String[]> aircraft = Map.of(
                "CS-TUA", new String[]{"A320", "2019-05-14", "1600"},
                "CS-TUE", new String[]{"E190", now.minusDays(200).toString(), "100"},
                "CS-TUF", new String[]{"E190", now.minusDays(10).toString(), "5"},
                "CS-TUG", new String[]{"E190", "2015-01-01", "9000"});
        AIRCRAFT_STATUS.put("CS-TUG", "INACTIVE");

        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if ("GET".equals(method) && path.startsWith("/api/aircrafts")) {
                AIRCRAFT_GETS.incrementAndGet();
            }
            if (path.equals("/api/aircrafts/operational-hours")) {
                List<String> rows = new ArrayList<>();
                aircraft.forEach((reg, a) -> rows.add("{\"registrationNumber\":\"" + reg + "\",\"modelName\":\"" + a[0]
                        + "\",\"totalMinutes\":0,\"totalHours\":" + a[2] + "}"));
                respond(exchange, 200, page(rows));
            } else if (path.equals("/api/aircrafts")) {
                List<String> rows = new ArrayList<>();
                aircraft.keySet().stream().sorted().forEach(reg -> rows.add(aircraftJson(reg, aircraft.get(reg))));
                respond(exchange, 200, page(rows));
            } else if (path.startsWith("/api/aircraft-models/")) {
                String model = path.substring("/api/aircraft-models/".length());
                boolean exists = List.of("A320", "E190").contains(model);
                respond(exchange, exists ? 200 : 404, exists ? "{\"modelName\":\"" + model + "\",\"maximumRange\":6100}" : "{\"error\":\"not found\"}");
            } else if (path.startsWith("/api/aircrafts/")) {
                String rest = path.substring("/api/aircrafts/".length());
                String reg = rest.endsWith("/status") ? rest.substring(0, rest.length() - "/status".length()) : rest;
                String[] a = aircraft.get(reg);
                if (a == null) {
                    respond(exchange, 404, "{\"error\":\"Aircraft not found: " + reg + "\"}");
                } else if ("PATCH".equals(method)) {
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String target = JSON.readTree(body).get("status").asString();
                    if ("IN_FLIGHT".equals(AIRCRAFT_STATUS.get(reg)) && "UNDER_MAINTENANCE".equals(target)) {
                        respond(exchange, 409, "{\"error\":\"Aircraft " + reg + " is in flight and cannot change to " + target + "\"}");
                    } else {
                        AIRCRAFT_STATUS.put(reg, target);
                        respond(exchange, 200, aircraftJson(reg, a));
                    }
                } else {
                    respond(exchange, 200, aircraftJson(reg, a));
                }
            } else {
                respond(exchange, 404, "{\"error\":\"not found\"}");
            }
        });
        server.start();
        return server;
    }

    private static String aircraftJson(String reg, String[] a) {
        return "{\"registrationNumber\":\"" + reg + "\",\"modelName\":\"" + a[0] + "\",\"seatingCapacity\":180,"
                + "\"manufacturingDate\":\"" + a[1] + "\",\"status\":\"" + AIRCRAFT_STATUS.get(reg) + "\"}";
    }

    private static String page(List<String> rows) {
        return "{\"content\":[" + String.join(",", rows) + "],\"page\":0,\"size\":100,\"totalElements\":"
                + rows.size() + ",\"totalPages\":1}";
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static HttpResponse<String> send(String method, String url, String body, String token) throws Exception {
        return send(method, url, body, token, Map.of());
    }

    private static HttpResponse<String> send(String method, String url, String body, String token,
                                             Map<String, String> headers) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        headers.forEach(b::header);
        return HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static JsonNode json(HttpResponse<String> response) {
        return JSON.readTree(response.body());
    }

    private static List<String> ids(JsonNode array) {
        List<String> ids = new ArrayList<>();
        array.forEach(n -> ids.add(n.get("id").asString()));
        return ids;
    }

    private static int freePort() throws IOException {
        try (ServerSocket s = new ServerSocket(0)) {
            return s.getLocalPort();
        }
    }
}
