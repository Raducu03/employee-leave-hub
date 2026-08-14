package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ro.employeeleavehub.entity.LeaveType;

import java.util.List;

@Path("/leave-types")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class LeaveTypeResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;

    @GET
    public List<LeaveType> getLeaveTypes() {
        return em.createQuery(
                "SELECT l FROM LeaveType l",
                LeaveType.class
        ).getResultList();
    }
}