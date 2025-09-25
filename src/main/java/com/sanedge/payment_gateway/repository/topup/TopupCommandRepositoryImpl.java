package com.sanedge.payment_gateway.repository.topup;

import org.springframework.stereotype.Repository;

import com.sanedge.payment_gateway.models.topup.Topup;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
public class TopupCommandRepositoryImpl implements TopupCommandRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public Topup updateTopupAmount(Long topupId, Long amount) {
        return (Topup) em.createNativeQuery(
                "UPDATE topups SET topup_amount = :amount, updated_at = CURRENT_TIMESTAMP " +
                        "WHERE topup_id = :topupId AND deleted_at IS NULL RETURNING *",
                Topup.class)
                .setParameter("topupId", topupId)
                .setParameter("amount", amount)
                .getSingleResult();
    }

    @Override
    @Transactional
    public Topup updateTopupStatus(Long topupId, String status) {
        return (Topup) em.createNativeQuery(
                "UPDATE topups SET status = :status, updated_at = CURRENT_TIMESTAMP " +
                        "WHERE topup_id = :topupId AND deleted_at IS NULL RETURNING *",
                Topup.class)
                .setParameter("topupId", topupId)
                .setParameter("status", status)
                .getSingleResult();
    }

    @Override
    @Transactional
    public Topup trashed(Long topupId) {
        return (Topup) em.createNativeQuery(
                "UPDATE topups SET deleted_at = CURRENT_TIMESTAMP " +
                        "WHERE topup_id = :topupId AND deleted_at IS NULL RETURNING *",
                Topup.class)
                .setParameter("topupId", topupId)
                .getSingleResult();
    }

    @Override
    @Transactional
    public Topup restore(Long topupId) {
        return (Topup) em.createNativeQuery(
                "UPDATE topups SET deleted_at = NULL " +
                        "WHERE topup_id = :topupId AND deleted_at IS NOT NULL RETURNING *",
                Topup.class)
                .setParameter("topupId", topupId)
                .getSingleResult();
    }

    @Override
    @Transactional
    public boolean deletePermanent(Long topupId) {
        int deleted = em.createNativeQuery(
                "DELETE FROM topups WHERE topup_id = :topupId AND deleted_at IS NOT NULL")
                .setParameter("topupId", topupId)
                .executeUpdate();
        return deleted > 0;
    }

    @Override
    @Transactional
    public boolean restoreAllDeleted() {
        int updated = em.createNativeQuery(
                "UPDATE topups SET deleted_at = NULL WHERE deleted_at IS NOT NULL")
                .executeUpdate();
        return updated > 0;
    }

    @Override
    @Transactional
    public boolean deleteAllDeleted() {
        int deleted = em.createNativeQuery(
                "DELETE FROM topups WHERE deleted_at IS NOT NULL")
                .executeUpdate();
        return deleted > 0;
    }
}
