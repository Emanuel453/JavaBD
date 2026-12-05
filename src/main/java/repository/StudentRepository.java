package repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import model.Student;
import util.JPAUtil;

import java.util.List;
import java.util.Optional;

public class StudentRepository {

    public void save(Student student) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(student);
            tx.commit();
        } catch (RuntimeException e) {
            // Desfaz a transação se algo der errado
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Student> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT s FROM Student s ORDER BY s.name", Student.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<Student> findByEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT s FROM Student s WHERE LOWER(s.email) = LOWER(:email)", Student.class)
                    .setParameter("email", email.trim())
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }

    public Optional<Student> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Student.class, id));
        } finally {
            em.close();
        }
    }
}