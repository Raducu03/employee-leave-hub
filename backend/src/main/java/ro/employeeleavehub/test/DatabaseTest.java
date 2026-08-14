package ro.employeeleavehub.test;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import ro.employeeleavehub.entity.Department;

import java.util.List;

public class DatabaseTest {

    public static void main(String[] args) {

        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("leaveHubPU");

        EntityManager em = emf.createEntityManager();

        List<Department> departments =
                em.createQuery("SELECT d FROM Department d", Department.class)
                        .getResultList();

        for (Department department : departments) {
            System.out.println(
                    department.getDeptId() + " - " +
                            department.getDepartmentName()
            );
        }

        em.close();
        emf.close();
    }
}