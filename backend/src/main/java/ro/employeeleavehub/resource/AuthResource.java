package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import ro.employeeleavehub.entity.Employee;
import ro.employeeleavehub.security.PasswordUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/auth")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;


    @POST
    @Path("/setup-passwords")
    @Transactional
    public Response setupPasswords() {

        setPassword(1, "andrei123");
        setPassword(2, "maria123");
        setPassword(3, "alex123");
        setPassword(4, "ioana123");

        return Response.ok(
                Map.of(
                        "message",
                        "Parolele au fost setate cu succes."
                )
        ).build();
    }


    @POST
    @Path("/login")
    public Response login(LoginRequest loginRequest) {

        if (loginRequest == null
                || loginRequest.email == null
                || loginRequest.password == null
                || loginRequest.email.isBlank()
                || loginRequest.password.isBlank()) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(
                            Map.of(
                                    "message",
                                    "Emailul si parola sunt obligatorii."
                            )
                    )
                    .build();
        }

        List<Employee> employees = em.createQuery(
                        """
                        SELECT e
                        FROM Employee e
                        WHERE LOWER(e.email) = LOWER(:email)
                        """,
                        Employee.class
                )
                .setParameter(
                        "email",
                        loginRequest.email.trim()
                )
                .getResultList();

        if (employees.isEmpty()) {

            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(
                            Map.of(
                                    "message",
                                    "Email sau parola incorecta."
                            )
                    )
                    .build();
        }

        Employee employee = employees.get(0);

        if (employee.getPasswordHash() == null
                || employee.getPasswordSalt() == null) {

            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(
                            Map.of(
                                    "message",
                                    "Parola utilizatorului nu este configurata."
                            )
                    )
                    .build();
        }

        boolean passwordCorrect =
                PasswordUtil.verifyPassword(
                        loginRequest.password,
                        employee.getPasswordSalt(),
                        employee.getPasswordHash()
                );

        if (!passwordCorrect) {

            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(
                            Map.of(
                                    "message",
                                    "Email sau parola incorecta."
                            )
                    )
                    .build();
        }

        Map<String, Object> result = new HashMap<>();

        result.put(
                "emplId",
                employee.getEmplId()
        );

        result.put(
                "name",
                employee.getName()
        );

        result.put(
                "email",
                employee.getEmail()
        );

        result.put(
                "role",
                employee.getRole()
        );

        result.put(
                "deptId",
                employee.getDeptId()
        );

        result.put(
                "annualLeaveDays",
                employee.getAnnualLeaveDays()
        );

        result.put(
                "availableLeaveDays",
                employee.getAvailableLeaveDays()
        );

        return Response.ok(result).build();
    }


    private void setPassword(
            Integer employeeId,
            String password
    ) {

        Employee employee =
                em.find(Employee.class, employeeId);

        if (employee == null) {
            return;
        }

        String salt =
                PasswordUtil.generateSalt();

        String hash =
                PasswordUtil.hashPassword(
                        password,
                        salt
                );

        employee.setPasswordSalt(salt);
        employee.setPasswordHash(hash);
    }


    public static class LoginRequest {

        public String email;
        public String password;

        public LoginRequest() {
        }
    }
}