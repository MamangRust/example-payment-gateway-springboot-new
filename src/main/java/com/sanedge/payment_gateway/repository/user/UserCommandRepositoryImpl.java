package com.sanedge.payment_gateway.repository.user;

import org.springframework.stereotype.Repository;

import com.sanedge.payment_gateway.models.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
public class UserCommandRepositoryImpl implements UserCommandRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public User trashed(Long userId) {
        return (User) em.createNativeQuery(
                "UPDATE users SET deleted_at = CURRENT_TIMESTAMP " +
                        "WHERE id = :userId AND deleted_at IS NULL " +
                        "RETURNING *",
                User.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }

    @Override
    @Transactional
    public User restore(Long userId) {
        return (User) em.createNativeQuery(
                "UPDATE users SET deleted_at = NULL " +
                        "WHERE id = :userId AND deleted_at IS NOT NULL " +
                        "RETURNING *",
                User.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }

    @Override
    @Transactional
    public User deletePermanent(Long userId) {
        return (User) em.createNativeQuery(
                "DELETE FROM users " +
                        "WHERE id = :userId AND deleted_at IS NOT NULL " +
                        "RETURNING *",
                User.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }

    @Override
    @Transactional
    public boolean restoreAllDeleted() {
        int updated = em.createNativeQuery(
                "UPDATE users SET deleted_at = NULL WHERE deleted_at IS NOT NULL")
                .executeUpdate();
        return updated > 0;
    }

    @Override
    @Transactional
    public boolean deleteAllDeleted() {
        int deleted = em.createNativeQuery(
                "DELETE FROM users WHERE deleted_at IS NOT NULL")
                .executeUpdate();
        return deleted > 0;
    }
}
