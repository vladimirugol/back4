package se.ifmo.resources;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import se.ifmo.dto.ErrorResponse;
import se.ifmo.dto.PointRequest;
import se.ifmo.dto.PointResponse;
import se.ifmo.entity.PointEntity;
import se.ifmo.service.PointService;

import java.util.List;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class PointResource {
    @Inject
    PointService pointService;

    @POST
    @Path("/points")
    public Response addPoint(PointRequest pointRequest, @Context SecurityContext securityContext) {
        if (securityContext.getUserPrincipal() == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ErrorResponse("Unauthorized access", 401))
                    .build();
        }

        String username = securityContext.getUserPrincipal().getName();
        PointEntity point = pointService.process(pointRequest, username);

        if (point == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Invalid point data", 400))
                    .build();
        }

        return Response.ok(pointService.toDto(point)).build();
    }

    @GET
    @Path("/points")
    public Response getAllPoints(@Context SecurityContext securityContext) {
        if (securityContext.getUserPrincipal() == null) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        String username = securityContext.getUserPrincipal().getName();
        List<PointEntity> points = pointService.getAll(username);
        List<PointResponse> dto = points.stream()
                .map(pointService::toDto)
                .toList();

        return Response.ok(dto).build();
    }
}