package com.sanedge.payment_gateway.repository.withdraw;

import org.springframework.stereotype.Repository;

import com.sanedge.payment_gateway.models.withdraw.Withdraw;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
public class WithdrawCommandRepositoryImpl implements WithdrawCommandRepositoryCustom {

        @PersistenceContext
        private EntityManager em;

        @Override
        @Transactional
        public Withdraw updateStatus(Long withdrawId, String status) {
                return (Withdraw) em.createNativeQuery(
                                "UPDATE withdraws SET status = :status, updated_at = CURRENT_TIMESTAMP " +
                                                "WHERE withdraw_id = :withdrawId AND deleted_at IS NULL RETURNING *",
                                Withdraw.class)
                                .setParameter("withdrawId", withdrawId)
                                .setParameter("status", status)
                                .getSingleResult();
        }

        @Override
        @Transactional
        public Withdraw trashed(Long withdrawId) {
                return (Withdraw) em.createNativeQuery(
                                "UPDATE withdraws SET deleted_at = CURRENT_TIMESTAMP " +
                                                "WHERE withdraw_id = :withdrawId AND deleted_at IS NULL RETURNING *",
                                Withdraw.class)
                                .setParameter("withdrawId", withdrawId)
                                .getSingleResult();
        }

        @Override
        @Transactional
        public Withdraw restore(Long withdrawId) {
                return (Withdraw) em.createNativeQuery(
                                "UPDATE withdraws SET deleted_at = NULL " +
                                                "WHERE withdraw_id = :withdrawId AND deleted_at IS NOT NULL RETURNING *",
                                Withdraw.class)
                                .setParameter("withdrawId", withdrawId)
                                .getSingleResult();
        }

        @Override
        @Transactional
        public boolean deletePermanent(Long withdrawId) {
                int deleted = em.createNativeQuery(
                                "DELETE FROM withdraws WHERE withdraw_id = :withdrawId AND deleted_at IS NOT NULL")
                                .setParameter("withdrawId", withdrawId)
                                .executeUpdate();
                return deleted > 0;
        }

        @Override
        @Transactional
        public boolean restoreAllDeleted() {
                int updated = em.createNativeQuery(
                                "UPDATE withdraws SET deleted_at = NULL WHERE deleted_at IS NOT NULL")
                                .executeUpdate();
                return updated > 0;
        }

        @Override
        @Transactional
        public boolean deleteAllDeleted() {
                int deleted = em.createNativeQuery(
                                "DELETE FROM withdraws WHERE deleted_at IS NOT NULL")
                                .executeUpdate();
                return deleted > 0;
        }
}
