package org.tkit.onecx.permission.rs.external.v1.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.tkit.onecx.permission.domain.criteria.ApplicationSearchCriteria;
import org.tkit.onecx.permission.domain.models.Application;
import org.tkit.quarkus.jpa.daos.PageResult;

import gen.org.tkit.onecx.permission.rs.external.v1.model.ApplicationDTOV1;
import gen.org.tkit.onecx.permission.rs.external.v1.model.ApplicationPageResultDTOV1;
import gen.org.tkit.onecx.permission.rs.external.v1.model.ApplicationSearchCriteriaDTOV1;

@Mapper
public interface ApplicationMapper {

    ApplicationSearchCriteria map(ApplicationSearchCriteriaDTOV1 dto);

    @Mapping(target = "removeStreamItem", ignore = true)
    ApplicationPageResultDTOV1 map(PageResult<Application> page);

    ApplicationDTOV1 map(Application data);
}
