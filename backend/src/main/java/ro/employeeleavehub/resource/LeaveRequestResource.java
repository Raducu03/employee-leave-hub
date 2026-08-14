package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import ro.employeeleavehub.entity.Attachment;
import ro.employeeleavehub.entity.Department;
import ro.employeeleavehub.entity.Employee;
import ro.employeeleavehub.entity.LeaveRequest;
import ro.employeeleavehub.entity.LeaveType;
import ro.employeeleavehub.entity.LeaveWorkflow;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Path("/leave-requests")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LeaveRequestResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;


    // =========================================================
    // TOATE CERERILE
    // =========================================================

    @GET
    public List<LeaveRequest> getLeaveRequests() {

        return em.createQuery(
                "SELECT l FROM LeaveRequest l ORDER BY l.leaveRequestId DESC",
                LeaveRequest.class
        ).getResultList();
    }


    // =========================================================
    // CERERILE UNUI ANGAJAT
    // =========================================================

    @GET
    @Path("/employee/{emplId}")
    public List<LeaveRequest> getRequestsByEmployee(
            @PathParam("emplId") Integer emplId
    ) {

        return em.createQuery(
                        """
                        SELECT l
                        FROM LeaveRequest l
                        WHERE l.emplId = :emplId
                        ORDER BY l.leaveRequestId DESC
                        """,
                        LeaveRequest.class
                )
                .setParameter("emplId", emplId)
                .getResultList();
    }


    // =========================================================
    // TOATE CERERILE PENDING
    // =========================================================

    @GET
    @Path("/pending")
    public List<LeaveRequest> getPendingRequests() {

        return em.createQuery(
                        """
                        SELECT l
                        FROM LeaveRequest l
                        WHERE l.status = 'PENDING'
                        ORDER BY l.leaveRequestId DESC
                        """,
                        LeaveRequest.class
                )
                .getResultList();
    }


    // =========================================================
    // CERERILE PENDING DIN DEPARTAMENTUL MANAGERULUI
    // =========================================================

    @GET
    @Path("/pending/manager/{managerId}")
    public Response getPendingRequestsForManager(
            @PathParam("managerId") Integer managerId
    ) {

        Employee manager =
                em.find(Employee.class, managerId);

        if (manager == null) {

            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Managerul nu exista.")
                    .build();
        }

        if (!"DEPT_RESP".equals(manager.getRole())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Angajatul nu este responsabil de departament.")
                    .build();
        }

        List<LeaveRequest> requests =
                em.createQuery(
                                """
                                SELECT l
                                FROM LeaveRequest l, Employee e
                                WHERE l.emplId = e.emplId
                                AND e.deptId = :deptId
                                AND l.status = 'PENDING'
                                AND e.emplId <> :managerId
                                ORDER BY l.leaveRequestId DESC
                                """,
                                LeaveRequest.class
                        )
                        .setParameter(
                                "deptId",
                                manager.getDeptId()
                        )
                        .setParameter(
                                "managerId",
                                managerId
                        )
                        .getResultList();

        return Response.ok(requests).build();
    }


    // =========================================================
    // CREARE CERERE
    // =========================================================

    @POST
    @Transactional
    public Response createLeaveRequest(
            LeaveRequest request
    ) {

        if (request.getStartDate() == null
                || request.getEndDate() == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Perioada concediului este obligatorie.")
                    .build();
        }


        if (request.getEndDate()
                .isBefore(request.getStartDate())) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Data de final nu poate fi inaintea datei de inceput.")
                    .build();
        }


        Employee employee =
                em.find(
                        Employee.class,
                        request.getEmplId()
                );

        if (employee == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Angajatul nu exista.")
                    .build();
        }


        LeaveType leaveType =
                em.find(
                        LeaveType.class,
                        request.getLeaveTypeId()
                );

        if (leaveType == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Tipul de concediu nu exista.")
                    .build();
        }


        if (hasOverlappingLeave(
                request.getEmplId(),
                request.getStartDate(),
                request.getEndDate())) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Angajatul are deja o cerere de concediu in aceasta perioada.")
                    .build();
        }


        int workingDays =
                calculateWorkingDays(
                        request.getStartDate(),
                        request.getEndDate()
                );


        if (workingDays == 0) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Perioada selectata nu contine zile lucratoare.")
                    .build();
        }


        if ("CO".equals(leaveType.getCode())
                && employee.getAvailableLeaveDays() < workingDays) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Angajatul nu are suficiente zile de concediu disponibile.")
                    .build();
        }


        request.setWorkingDays(workingDays);
        request.setStatus("PENDING");
        request.setCreatedAt(LocalDateTime.now());

        em.persist(request);


        return Response.status(Response.Status.CREATED)
                .entity(request)
                .build();
    }


    // =========================================================
    // APROBARE CERERE
    // =========================================================

    @PUT
    @Path("/{id}/approve")
    @Transactional
    public Response approveLeaveRequest(
            @PathParam("id") Integer id,
            @QueryParam("managerId") Integer managerId
    ) {

        // Manager ID obligatoriu
        if (managerId == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Managerul este obligatoriu pentru aprobare.")
                    .build();
        }


        // Cautam managerul
        Employee manager =
                em.find(
                        Employee.class,
                        managerId
                );

        if (manager == null) {

            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Managerul nu exista.")
                    .build();
        }


        // Verificam rolul
        if (!"DEPT_RESP".equals(manager.getRole())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Utilizatorul nu are dreptul sa aprobe cereri.")
                    .build();
        }


        // Cautam cererea
        LeaveRequest request =
                em.find(
                        LeaveRequest.class,
                        id
                );

        if (request == null) {

            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Cererea nu exista.")
                    .build();
        }


        // Doar PENDING poate fi aprobata
        if (!"PENDING".equals(request.getStatus())) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Doar cererile PENDING pot fi aprobate.")
                    .build();
        }


        // Cautam angajatul cererii
        Employee employee =
                em.find(
                        Employee.class,
                        request.getEmplId()
                );

        if (employee == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Angajatul asociat cererii nu exista.")
                    .build();
        }


        // Managerul nu isi poate aproba propria cerere
        if (manager.getEmplId()
                .equals(employee.getEmplId())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Managerul nu isi poate aproba propria cerere.")
                    .build();
        }


        // Managerul poate aproba doar din departamentul lui
        if (manager.getDeptId() == null
                || employee.getDeptId() == null
                || !manager.getDeptId()
                .equals(employee.getDeptId())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Managerul poate aproba doar cereri din propriul departament.")
                    .build();
        }


        // Tip concediu
        LeaveType leaveType =
                em.find(
                        LeaveType.class,
                        request.getLeaveTypeId()
                );

        if (leaveType == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Tipul de concediu nu exista.")
                    .build();
        }


        // Daca necesita attachment, verificam existenta
        if (Boolean.TRUE.equals(
                leaveType.getRequiresAttachment())) {

            Long attachmentCount =
                    em.createQuery(
                                    """
                                    SELECT COUNT(a)
                                    FROM Attachment a
                                    WHERE a.leaveRequestId = :requestId
                                    """,
                                    Long.class
                            )
                            .setParameter(
                                    "requestId",
                                    request.getLeaveRequestId()
                            )
                            .getSingleResult();


            if (attachmentCount == 0) {

                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Cererea necesita un atasament inainte de aprobare.")
                        .build();
            }
        }


        // Departament
        Department department =
                em.find(
                        Department.class,
                        employee.getDeptId()
                );

        if (department == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Departamentul angajatului nu exista.")
                    .build();
        }


        // Limita de absenti
        long approvedAbsentEmployees =
                countApprovedAbsentEmployees(
                        employee.getDeptId(),
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getLeaveRequestId()
                );


        if (approvedAbsentEmployees
                >= department.getMaxAbsentEmployees()) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Limita maxima de angajati absenti pentru acest departament a fost atinsa.")
                    .build();
        }


        // Pentru CO scadem zilele disponibile
        if ("CO".equals(leaveType.getCode())) {

            if (employee.getAvailableLeaveDays()
                    < request.getWorkingDays()) {

                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Angajatul nu mai are suficiente zile disponibile.")
                        .build();
            }


            employee.setAvailableLeaveDays(
                    employee.getAvailableLeaveDays()
                            - request.getWorkingDays()
            );
        }


        String oldStatus =
                request.getStatus();

        request.setStatus("APPROVED");


        // Salvam workflow-ul cu managerul REAL
        LeaveWorkflow workflow =
                new LeaveWorkflow();

        workflow.setLeaveRequestId(
                request.getLeaveRequestId()
        );

        workflow.setEmplId(
                managerId
        );

        workflow.setOldStatus(
                oldStatus
        );

        workflow.setCurrentStatus(
                "APPROVED"
        );

        workflow.setChangedAt(
                LocalDateTime.now()
        );

        workflow.setComment(
                "Cerere aprobata de " + manager.getName() + "."
        );

        em.persist(workflow);


        return Response.ok(request).build();
    }


    // =========================================================
    // RESPINGERE CERERE
    // =========================================================

    @PUT
    @Path("/{id}/reject")
    @Transactional
    public Response rejectLeaveRequest(
            @PathParam("id") Integer id,
            @QueryParam("managerId") Integer managerId
    ) {

        if (managerId == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Managerul este obligatoriu pentru respingere.")
                    .build();
        }


        Employee manager =
                em.find(
                        Employee.class,
                        managerId
                );

        if (manager == null) {

            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Managerul nu exista.")
                    .build();
        }


        if (!"DEPT_RESP".equals(manager.getRole())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Utilizatorul nu are dreptul sa respinga cereri.")
                    .build();
        }


        LeaveRequest request =
                em.find(
                        LeaveRequest.class,
                        id
                );

        if (request == null) {

            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Cererea nu exista.")
                    .build();
        }


        if (!"PENDING".equals(request.getStatus())) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Doar cererile PENDING pot fi respinse.")
                    .build();
        }


        Employee employee =
                em.find(
                        Employee.class,
                        request.getEmplId()
                );

        if (employee == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Angajatul asociat cererii nu exista.")
                    .build();
        }


        // Nu isi poate respinge propria cerere
        if (manager.getEmplId()
                .equals(employee.getEmplId())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Managerul nu isi poate respinge propria cerere.")
                    .build();
        }


        // Doar acelasi departament
        if (manager.getDeptId() == null
                || employee.getDeptId() == null
                || !manager.getDeptId()
                .equals(employee.getDeptId())) {

            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Managerul poate respinge doar cereri din propriul departament.")
                    .build();
        }


        String oldStatus =
                request.getStatus();

        request.setStatus("REJECTED");


        LeaveWorkflow workflow =
                new LeaveWorkflow();

        workflow.setLeaveRequestId(
                request.getLeaveRequestId()
        );

        // Managerul real
        workflow.setEmplId(
                managerId
        );

        workflow.setOldStatus(
                oldStatus
        );

        workflow.setCurrentStatus(
                "REJECTED"
        );

        workflow.setChangedAt(
                LocalDateTime.now()
        );

        workflow.setComment(
                "Cerere respinsa de " + manager.getName() + "."
        );

        em.persist(workflow);


        return Response.ok(request).build();
    }


    // =========================================================
    // ANULARE CERERE
    // =========================================================

    @PUT
    @Path("/{id}/cancel")
    @Transactional
    public Response cancelLeaveRequest(
            @PathParam("id") Integer id
    ) {

        LeaveRequest request =
                em.find(
                        LeaveRequest.class,
                        id
                );

        if (request == null) {

            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Cererea nu exista.")
                    .build();
        }


        if ("REJECTED".equals(request.getStatus())
                || "CANCELLED".equals(request.getStatus())) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Cererea nu poate fi anulata.")
                    .build();
        }


        String oldStatus =
                request.getStatus();


        if ("APPROVED".equals(oldStatus)) {

            Employee employee =
                    em.find(
                            Employee.class,
                            request.getEmplId()
                    );


            LeaveType leaveType =
                    em.find(
                            LeaveType.class,
                            request.getLeaveTypeId()
                    );


            if (employee == null
                    || leaveType == null) {

                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Datele asociate cererii nu sunt valide.")
                        .build();
            }


            if ("CO".equals(leaveType.getCode())) {

                employee.setAvailableLeaveDays(
                        employee.getAvailableLeaveDays()
                                + request.getWorkingDays()
                );
            }
        }


        request.setStatus("CANCELLED");


        LeaveWorkflow workflow =
                new LeaveWorkflow();

        workflow.setLeaveRequestId(
                request.getLeaveRequestId()
        );

        // La anulare salvam angajatul care detine cererea
        workflow.setEmplId(
                request.getEmplId()
        );

        workflow.setOldStatus(
                oldStatus
        );

        workflow.setCurrentStatus(
                "CANCELLED"
        );

        workflow.setChangedAt(
                LocalDateTime.now()
        );

        workflow.setComment(
                "Cerere anulata de angajat."
        );

        em.persist(workflow);


        return Response.ok(request).build();
    }


    // =========================================================
    // VERIFICARE CERERI SUPRAPUSE
    // =========================================================

    private boolean hasOverlappingLeave(
            Integer emplId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        Long count =
                em.createQuery(
                                """
                                SELECT COUNT(l)
                                FROM LeaveRequest l
                                WHERE l.emplId = :emplId
                                AND l.status IN ('PENDING', 'APPROVED')
                                AND l.startDate <= :endDate
                                AND l.endDate >= :startDate
                                """,
                                Long.class
                        )
                        .setParameter(
                                "emplId",
                                emplId
                        )
                        .setParameter(
                                "startDate",
                                startDate
                        )
                        .setParameter(
                                "endDate",
                                endDate
                        )
                        .getSingleResult();


        return count > 0;
    }


    // =========================================================
    // NUMAR ANGAJATI ABSENTI
    // =========================================================

    private long countApprovedAbsentEmployees(
            Integer deptId,
            LocalDate startDate,
            LocalDate endDate,
            Integer currentRequestId
    ) {

        Long count =
                em.createQuery(
                                """
                                SELECT COUNT(DISTINCT e.emplId)
                                FROM LeaveRequest l, Employee e
                                WHERE l.emplId = e.emplId
                                AND e.deptId = :deptId
                                AND l.status = 'APPROVED'
                                AND l.leaveRequestId <> :currentRequestId
                                AND l.startDate <= :endDate
                                AND l.endDate >= :startDate
                                """,
                                Long.class
                        )
                        .setParameter(
                                "deptId",
                                deptId
                        )
                        .setParameter(
                                "currentRequestId",
                                currentRequestId
                        )
                        .setParameter(
                                "startDate",
                                startDate
                        )
                        .setParameter(
                                "endDate",
                                endDate
                        )
                        .getSingleResult();


        return count;
    }


    // =========================================================
    // CALCUL ZILE LUCRATOARE
    // =========================================================

    private int calculateWorkingDays(
            LocalDate startDate,
            LocalDate endDate
    ) {

        int days = 0;

        LocalDate currentDate =
                startDate;


        while (!currentDate.isAfter(endDate)) {

            DayOfWeek day =
                    currentDate.getDayOfWeek();


            if (day != DayOfWeek.SATURDAY
                    && day != DayOfWeek.SUNDAY) {

                days++;
            }


            currentDate =
                    currentDate.plusDays(1);
        }


        return days;
    }
}