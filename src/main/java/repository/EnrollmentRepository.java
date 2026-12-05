package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import model.Enrollment;
import util.JPAUtil;

import java.util.List;

public class EnrollmentRepository {

    public void save(Enrollment enrollment) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(enrollment);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Enrollment> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Enrollment e ORDER BY e.enrollmentDate DESC, e.id DESC",
                            Enrollment.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    
    public List<Enrollment> findByCourse(Long courseId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Enrollment e WHERE e.course.id = :courseId",
                            Enrollment.class)
                    .setParameter("courseId", courseId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean exists(Long studentId, Long courseId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(e) FROM Enrollment e "
                                    + "WHERE e.student.id = :studentId AND e.course.id = :courseId",
                            Long.class)
                    .setParameter("studentId", studentId)
                    .setParameter("courseId", courseId)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }
}