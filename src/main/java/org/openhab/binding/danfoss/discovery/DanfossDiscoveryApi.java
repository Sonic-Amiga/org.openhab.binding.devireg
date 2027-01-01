package org.openhab.binding.danfoss.discovery;

import org.openhab.binding.danfoss.internal.DanfossBindingConstants;
import org.openhab.core.io.rest.JSONResponse;
import org.openhab.core.io.rest.RESTConstants;
import org.openhab.core.io.rest.RESTResource;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.jakartars.whiteboard.JakartarsWhiteboardConstants;
import org.osgi.service.jakartars.whiteboard.propertytypes.JakartarsApplicationSelect;
import org.osgi.service.jakartars.whiteboard.propertytypes.JakartarsResource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Component(service = RESTResource.class)
@JakartarsResource
@JakartarsApplicationSelect("(" + JakartarsWhiteboardConstants.JAKARTA_RS_NAME + "=" + RESTConstants.JAX_RS_NAME + ")")
@Path("/" + DanfossBindingConstants.BINDING_ID)
@Tag(name = DanfossBindingConstants.BINDING_ID)
@Produces(MediaType.APPLICATION_JSON)
public class DanfossDiscoveryApi implements RESTResource {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/receive/{otp: [0-9]+}")
    @Operation(summary = "Receive Danfoss configuration", responses = {
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Invalid OTP supplied"),
            @ApiResponse(responseCode = "404", description = "Connection refused, likely wrong OTP"),
            @ApiResponse(responseCode = "500", description = "Communication error"),
            @ApiResponse(responseCode = "503", description = "Discovery service shut down") })
    public Response receiveConfig(@PathParam("otp") @Parameter(description = "One-time password") String otp) {
        DanfossDiscoveryService discovery = DanfossDiscoveryService.get();

        if (discovery != null) {
            return discovery.receiveConfig(otp);
        } else {
            return JSONResponse.createErrorResponse(Status.SERVICE_UNAVAILABLE,
                    "Danfoss discovery service is not running");
        }
    }
}
