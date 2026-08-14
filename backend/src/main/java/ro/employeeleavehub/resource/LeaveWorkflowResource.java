package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import ro.employeeleavehub.entity.LeaveWorkflow;

import java.util.List;

@Path("/leave-workflows")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LeaveWorkflowResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;

    // Tot istoricul
    @GET
    public List<LeaveWorkflow> getAllWorkflows() {

        return em.createQuery(
                """
                SELECT w
                FROM LeaveWorkflow w
                ORDER BY w.workflowId DESC
                """,
                LeaveWorkflow.class
        ).getResultList();
    }

    // Istoricul unei anumite cereri
    @GET
    @Path("/request/{leaveRequestId}")
    public List<LeaveWorkflow> getWorkflowByRequest(
            @PathParam("leaveRequestId") Integer leaveRequestId
    ) {

        return em.createQuery(
                        """
                        SELECT w
                        FROM LeaveWorkflow w
                        WHERE w.leaveRequestId = :leaveRequestId
                        ORDER BY w.changedAt DESC
                        """,
                        LeaveWorkflow.class
                )
                .setParameter(
                        "leaveRequestId",
                        leaveRequestId
                )
                .getResultList();
    }
}