package tn.esprit.nomprenomclasse3.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.nomprenomclasse3.Domain.Agence;
import tn.esprit.nomprenomclasse3.Repository.IAgenceRepository;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SwaggerDtoIntegrationTest {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private IAgenceRepository agenceRepository;

    @Value("${local.server.port}")
    private int port;

    @Test
    void openApiDocumentContainsNestedAgencyAndVehicleDtos() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/v3/api-docs")
        ).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        JsonNode body = new ObjectMapper().readTree(response.body());
        assertNotNull(body);

        JsonNode schemas = body.path("components").path("schemas");
        assertTrue(schemas.has("VehiculeDTO"));
        assertTrue(schemas.has("AgenceDTO"));
        assertTrue(schemas.path("VehiculeDTO").path("properties").has("agence"));
        assertTrue(schemas.path("VehiculeDTO").path("properties").has("equipements"));

        JsonNode createOperation = null;
        Iterator<Map.Entry<String, JsonNode>> paths = body.path("paths").fields();
        while (paths.hasNext()) {
            Map.Entry<String, JsonNode> path = paths.next();
            if (path.getKey().endsWith("/vehicule/add")) {
                createOperation = path.getValue().path("post");
                break;
            }
        }
        assertNotNull(createOperation);
        JsonNode responses = createOperation.path("responses");
        assertTrue(responses.toString().contains("VehiculeDTO"), responses.toPrettyString());
    }

    @Test
    void postCreatesVehicleAndReturnsDto() throws Exception {
        String immatriculation = "TEST-" + UUID.randomUUID().toString().substring(0, 8);
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "immatriculation", immatriculation,
                "marque", "Toyota",
                "modele", "Yaris",
                "categorie", "ECONOMIQUE",
                "tarifJournalier", 50.00,
                "statut", "DISPONIBLE",
                "equipements", List.of()
        ));

        try {
            HttpRequest request = HttpRequest.newBuilder(
                    URI.create("http://localhost:" + port + "/api/vehicule/add")
            ).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode(), response.body());
            JsonNode vehicleDto = objectMapper.readTree(response.body());
            assertEquals(immatriculation, vehicleDto.path("immatriculation").asText());
            assertTrue(vehicleDto.path("idVehicule").isNumber());
        } finally {
            cleanupVehicle(immatriculation);
        }
    }

    @Test
    void postCreatesAgency() throws Exception {
        String nom = "Agence-test-" + UUID.randomUUID().toString().substring(0, 8);
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "nom", nom,
                "ville", "Tunis",
                "adresse", "Centre-ville",
                "telephone", "71000000"
        ));

        try {
            HttpRequest request = HttpRequest.newBuilder(
                    URI.create("http://localhost:" + port + "/api/agence/add")
            ).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode(), response.body());
            JsonNode agence = objectMapper.readTree(response.body());
            assertEquals(nom, agence.path("nom").asText());
            assertTrue(agence.path("idAgence").isNumber());
        } finally {
            agenceRepository.findAll().stream()
                    .filter(agence -> nom.equals(agence.getNom()))
                    .forEach(agenceRepository::delete);
        }
    }

    private void cleanupVehicle(String immatriculation) throws Exception {
        HttpRequest listRequest = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/vehicule")
        ).GET().build();
        HttpResponse<String> listResponse = httpClient.send(listRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, listResponse.statusCode(), listResponse.body());

        for (JsonNode vehicle : objectMapper.readTree(listResponse.body())) {
            if (immatriculation.equals(vehicle.path("immatriculation").asText())) {
                HttpRequest deleteRequest = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + port + "/api/vehicule/delete/"
                                + vehicle.path("idVehicule").asLong())
                ).DELETE().build();
                HttpResponse<String> deleteResponse = httpClient.send(
                        deleteRequest,
                        HttpResponse.BodyHandlers.ofString()
                );
                assertEquals(200, deleteResponse.statusCode(), deleteResponse.body());
            }
        }
    }
}
