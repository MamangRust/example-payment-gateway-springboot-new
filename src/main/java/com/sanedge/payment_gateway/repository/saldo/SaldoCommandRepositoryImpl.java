package com.sanedge.payment_gateway.repository.saldo;

import org.springframework.stereotype.Repository;

import com.sanedge.payment_gateway.models.saldo.Saldo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
public class SaldoCommandRepositoryImpl implements SaldoCommandRepositoryCustom {

        @PersistenceContext
        private EntityManager em;

        @Override
        @Transactional
        public Saldo trashed(Long saldoId) {
                return (Saldo) em.createNativeQuery(
                                "UPDATE saldos SET deleted_at = CURRENT_TIMESTAMP " +
                                                "WHERE saldo_id = :saldoId AND deleted_at IS NULL " +
                                                "RETURNING *",
                                Saldo.class)
                                .setParameter("saldoId", saldoId)
                                .getSingleResult();
        }

        @Override
        @Transactional
        public Saldo restore(Long saldoId) {
                return (Saldo) em.createNativeQuery(
                                "UPDATE saldos SET deleted_at = NULL " +
                                                "WHERE saldo_id = :saldoId AND deleted_at IS NOT NULL " +
                                                "RETURNING *",
                                Saldo.class)
                                .setParameter("saldoId", saldoId)
                                .getSingleResult();
        }

        @Override
        @Transactional
        public int updateBalanceByCardNumber(String cardNumber, Integer newBalance) {
                return em.createNativeQuery(
                                "UPDATE saldos SET total_balance = :newBalance, updated_at = CURRENT_TIMESTAMP " +
                                                "WHERE card_number = :cardNumber AND deleted_at IS NULL")
                                .setParameter("cardNumber", cardNumber)
                                .setParameter("newBalance", newBalance)
                                .executeUpdate();
        }

        @Override
        @Transactional
        public int updateWithdrawByCardNumber(String cardNumber, Integer withdrawAmount) {
                return em.createNativeQuery(
                                "UPDATE saldos SET withdraw_amount = :withdrawAmount, withdraw_time = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP "
                                                +
                                                "WHERE card_number = :cardNumber AND deleted_at IS NULL")
                                .setParameter("cardNumber", cardNumber)
                                .setParameter("withdrawAmount", withdrawAmount)
                                .executeUpdate();
        }

        @Override
        @Transactional
        public boolean deletePermanent(Long saldoId) {
                int deleted = em.createNativeQuery(
                                "DELETE FROM saldos WHERE saldo_id = :saldoId")
                                .setParameter("saldoId", saldoId)
                                .executeUpdate();
                return deleted > 0;
        }

        @Override
        @Transactional
        public boolean restoreAllDeleted() {
                int updated = em.createNativeQuery(
                                "UPDATE saldos SET deleted_at = NULL WHERE deleted_at IS NOT NULL")
                                .executeUpdate();
                return updated > 0;
        }

        @Override
        @Transactional
        public boolean deleteAllDeleted() {
                int deleted = em.createNativeQuery(
                                "DELETE FROM saldos WHERE deleted_at IS NOT NULL")
                                .executeUpdate();
                return deleted > 0;
        }
}
