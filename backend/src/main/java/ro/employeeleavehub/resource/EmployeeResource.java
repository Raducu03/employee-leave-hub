package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ro.employeeleavehub.entity.Employee;

import java.util.List;

@Path("/employees")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class EmployeeResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;

    @GET
    public List<Employee> getEmployees() {
        return em.createQuery(
                "SELECT e FROM Employee e",
                Employee.class
        ).getResultList();
    }
}