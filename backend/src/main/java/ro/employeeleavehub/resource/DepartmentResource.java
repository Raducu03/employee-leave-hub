package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ro.employeeleavehub.entity.Department;

import java.util.List;

@Path("/departments")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class DepartmentResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;

    @GET
    public List<Department> getDepartments() {
        return em.createQuery(
                "SELECT d FROM Department d",
                Department.class
        ).getResultList();
    }
}