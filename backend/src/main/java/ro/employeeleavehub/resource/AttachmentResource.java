package ro.employeeleavehub.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import ro.employeeleavehub.entity.Attachment;
import ro.employeeleavehub.entity.LeaveRequest;
import ro.employeeleavehub.entity.LeaveType;

import java.time.LocalDateTime;
import java.util.List;

@Path("/attachments")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AttachmentResource {

    @PersistenceContext(unitName = "leaveHubPU")
    private EntityManager em;

    @GET
    public List<Attachment> getAttachments() {
        return em.createQuery(
                "SELECT a FROM Attachment a",
                Attachment.class
        ).getResultList();
    }

    @POST
    @Transactional
    public Response createAttachment(Attachment attachment) {

        LeaveRequest request = em.find(
                LeaveRequest.class,
                attachment.getLeaveRequestId()
        );

        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Cererea de concediu nu exista.")
                    .build();
        }

        LeaveType leaveType = em.find(
                LeaveType.class,
                request.getLeaveTypeId()
        );

        if (leaveType == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Tipul de concediu nu exista.")
                    .build();
        }

        if (!Boolean.TRUE.equals(leaveType.getRequiresAttachment())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Acest tip de concediu nu necesita atasament.")
                    .build();
        }

        if (attachment.getFileName() == null
                || attachment.getFileName().isBlank()) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Numele fisierului este obligatoriu.")
                    .build();
        }

        if (attachment.getFilePath() == null
                || attachment.getFilePath().isBlank()) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Calea fisierului este obligatorie.")
                    .build();
        }

        attachment.setUploadedAt(LocalDateTime.now());

        em.persist(attachment);

        return Response.status(Response.Status.CREATED)
                .entity(attachment)
                .build();
    }
}