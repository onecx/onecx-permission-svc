package org.tkit.onecx.permission.rs.external.v1.mappers;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.tkit.onecx.permission.domain.models.Application;
import org.tkit.onecx.permission.test.AbstractTest;
import org.tkit.quarkus.jpa.daos.PageResult;

import gen.org.tkit.onecx.permission.rs.external.v1.model.ApplicationSearchCriteriaDTOV1;
import io.quarkus.test.junit.QuarkusTest;

/**
 * Covers the null branches of the generated mapper that can not be reached through the REST endpoint,
 * because the endpoint rejects a missing request body before the mapper is called.
 */
@QuarkusTest
class ApplicationMapperTest extends AbstractTest {

    @Inject
    ApplicationMapper mapper;

    @Test
    void mapNullTest() {
        assertThat(mapper.map((ApplicationSearchCriteriaDTOV1) null)).isNull();
        assertThat(mapper.map((PageResult<Application>) null)).isNull();
        assertThat(mapper.map((Application) null)).isNull();
    }

    @Test
    void mapPageWithoutStreamTest() {
        var result = mapper.map(new PageResult<Application>(0, null, 0, 1));
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getStream()).isNullOrEmpty();
    }
}
