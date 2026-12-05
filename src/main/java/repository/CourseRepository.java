package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import model.Course;
import util.JPAUtil;

import java.util.List;
import java.util.Optional;

public class CourseRepository {

    public void save(Course course) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(course);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Course> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Course c ORDER BY c.name", Course.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    
    public List<Course> findByName(String text) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Course c WHERE LOWER(c.name) LIKE LOWER(:text) ORDER BY c.name",
                            Course.class)
                    .setParameter("text", "%" + text.trim() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<Course> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Course.class, id));
        } finally {
            em.close();
        }
    }
}