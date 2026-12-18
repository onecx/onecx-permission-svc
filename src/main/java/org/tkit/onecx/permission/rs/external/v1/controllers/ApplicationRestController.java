package org.tkit.onecx.permission.rs.external.v1.controllers;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;

import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.tkit.onecx.permission.domain.daos.ApplicationDAO;
import org.tkit.onecx.permission.rs.external.v1.mappers.ApplicationMapper;
import org.tkit.onecx.permission.rs.external.v1.mappers.ExceptionMapper;
import org.tkit.quarkus.log.cdi.LogService;

import gen.org.tkit.onecx.permission.rs.external.v1.ApplicationApiV1;
import gen.org.tkit.onecx.permission.rs.external.v1.model.ApplicationSearchCriteriaDTOV1;
import gen.org.tkit.onecx.permission.rs.external.v1.model.ProblemDetailResponseDTOV1;

@LogService
@ApplicationScoped
public class ApplicationRestController implements ApplicationApiV1 {

    @Inject
    ExceptionMapper exceptionMapper;

    @Inject
    ApplicationMapper mapper;

    @Inject
    ApplicationDAO dao;

    @Override
    public Response searchApplications(ApplicationSearchCriteriaDTOV1 applicationSearchCriteriaDTOV1) {
        var criteria = mapper.map(applicationSearchCriteriaDTOV1);
        var result = dao.findByCriteria(criteria);
        return Response.ok(mapper.map(result)).build();
    }

    @ServerExceptionMapper
    public RestResponse<ProblemDetailResponseDTOV1> constraint(ConstraintViolationException ex) {
        return exceptionMapper.constraint(ex);
    }
}
