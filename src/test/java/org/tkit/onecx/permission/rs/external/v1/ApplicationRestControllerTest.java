package org.tkit.onecx.permission.rs.external.v1;

import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.jboss.resteasy.reactive.RestResponse.Status.*;

import org.junit.jupiter.api.Test;
import org.tkit.onecx.permission.rs.external.v1.controllers.ApplicationRestController;
import org.tkit.onecx.permission.rs.external.v1.mappers.ExceptionMapper;
import org.tkit.onecx.permission.test.AbstractTest;
import org.tkit.quarkus.security.test.GenerateKeycloakClient;
import org.tkit.quarkus.test.WithDBData;

import gen.org.tkit.onecx.permission.rs.external.v1.model.*;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@TestHTTPEndpoint(ApplicationRestController.class)
@WithDBData(value = "data/test-v1.xml", deleteBeforeInsert = true, rinseAndRepeat = true)
@GenerateKeycloakClient(clientName = "testClient", scopes = { "ocx-pm:read" })
class ApplicationRestControllerTest extends AbstractTest {

    @Test
    void searchTest() {
        var criteria = new ApplicationSearchCriteriaDTOV1();

        var data = search(criteria);

        assertThat(data).isNotNull();
        assertThat(data.getTotalElements()).isEqualTo(2);
        assertThat(data.getStream()).isNotNull().hasSize(2);
        assertThat(data.getStream()).extracting(ApplicationDTOV1::getAppId).containsExactlyInAnyOrder("app1", "app2");
        assertThat(data.getStream()).extracting(ApplicationDTOV1::getProductName).containsOnly("test1");
        assertThat(data.getStream()).extracting(ApplicationDTOV1::getName).containsExactlyInAnyOrder("app1", "app2");
        assertThat(data.getStream()).extracting(ApplicationDTOV1::getDescription)
                .containsExactlyInAnyOrder("app1", "app2");

        criteria.setAppId(" ");

        data = search(criteria);

        assertThat(data).isNotNull();
        assertThat(data.getTotalElements()).isEqualTo(2);
        assertThat(data.getStream()).isNotNull().hasSize(2);
    }

    @Test
    void searchCriteriaTest() {
        var criteria = new ApplicationSearchCriteriaDTOV1();
        criteria.setProductName("test1");
        criteria.setAppId("app1");
        criteria.setName("app1*");

        var data = search(criteria);

        assertThat(data).isNotNull();
        assertThat(data.getTotalElements()).isEqualTo(1);
        assertThat(data.getStream()).isNotNull().hasSize(1);
        assertThat(data.getStream().get(0).getAppId()).isEqualTo("app1");
        assertThat(data.getStream().get(0).getProductName()).isEqualTo("test1");
    }

    @Test
    void searchNoResultTest() {
        var criteria = new ApplicationSearchCriteriaDTOV1();
        criteria.setProductName("does-not-exist");

        var data = search(criteria);

        assertThat(data).isNotNull();
        assertThat(data.getTotalElements()).isZero();
        assertThat(data.getStream()).isNotNull().isEmpty();
    }

    @Test
    void searchPagingTest() {
        var criteria = new ApplicationSearchCriteriaDTOV1();
        criteria.setPageNumber(0);
        criteria.setPageSize(1);

        var first = search(criteria);

        assertThat(first).isNotNull();
        assertThat(first.getTotalElements()).isEqualTo(2);
        assertThat(first.getTotalPages()).isEqualTo(2);
        assertThat(first.getNumber()).isZero();
        assertThat(first.getSize()).isEqualTo(1);
        assertThat(first.getStream()).isNotNull().hasSize(1);

        criteria.setPageNumber(1);

        var second = search(criteria);

        assertThat(second).isNotNull();
        assertThat(second.getTotalElements()).isEqualTo(2);
        assertThat(second.getNumber()).isEqualTo(1);
        assertThat(second.getStream()).isNotNull().hasSize(1);
        assertThat(second.getStream().get(0).getAppId()).isNotEqualTo(first.getStream().get(0).getAppId());
    }

    @Test
    void searchPageSizeTooBigTest() {
        var criteria = new ApplicationSearchCriteriaDTOV1();
        criteria.setPageSize(1001);

        var exception = given()
                .auth().oauth2(getKeycloakClientToken("testClient"))
                .contentType(APPLICATION_JSON)
                .body(criteria)
                .post()
                .then()
                .statusCode(BAD_REQUEST.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract()
                .as(ProblemDetailResponseDTOV1.class);

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ExceptionMapper.ErrorKeys.CONSTRAINT_VIOLATIONS.name());
        assertThat(exception.getInvalidParams()).isNotNull().hasSize(1);
    }

    @Test
    void searchNoBodyTest() {
        var exception = given()
                .auth().oauth2(getKeycloakClientToken("testClient"))
                .contentType(APPLICATION_JSON)
                .post()
                .then()
                .statusCode(BAD_REQUEST.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract()
                .as(ProblemDetailResponseDTOV1.class);

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ExceptionMapper.ErrorKeys.CONSTRAINT_VIOLATIONS.name());
        assertThat(exception.getDetail())
                .isEqualTo("searchApplications.applicationSearchCriteriaDTOV1: must not be null");
    }

    @Test
    void searchUnauthorizedTest() {
        given()
                .contentType(APPLICATION_JSON)
                .body(new ApplicationSearchCriteriaDTOV1())
                .post()
                .then()
                .statusCode(UNAUTHORIZED.getStatusCode());
    }

    private ApplicationPageResultDTOV1 search(ApplicationSearchCriteriaDTOV1 criteria) {
        return given()
                .auth().oauth2(getKeycloakClientToken("testClient"))
                .contentType(APPLICATION_JSON)
                .body(criteria)
                .post()
                .then()
                .statusCode(OK.getStatusCode())
                .contentType(APPLICATION_JSON)
                .extract()
                .as(ApplicationPageResultDTOV1.class);
    }
}
