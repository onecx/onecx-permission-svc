package org.tkit.onecx.permission.rs.external.v1;

import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.jboss.resteasy.reactive.RestResponse.Status.FORBIDDEN;

import org.junit.jupiter.api.Test;
import org.tkit.onecx.permission.rs.external.v1.controllers.ApplicationRestController;
import org.tkit.onecx.permission.test.AbstractTest;
import org.tkit.quarkus.security.test.GenerateKeycloakClient;

import gen.org.tkit.onecx.permission.rs.external.v1.model.ApplicationSearchCriteriaDTOV1;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@TestHTTPEndpoint(ApplicationRestController.class)
@GenerateKeycloakClient(clientName = "testClientNoRead", scopes = { "ocx-pm:write" })
class ApplicationRestControllerScopeTest extends AbstractTest {

    @Test
    void searchWithoutReadScopeTest() {
        given()
                .auth().oauth2(getKeycloakClientToken("testClientNoRead"))
                .contentType(APPLICATION_JSON)
                .body(new ApplicationSearchCriteriaDTOV1())
                .post()
                .then()
                .statusCode(FORBIDDEN.getStatusCode());
    }
}
