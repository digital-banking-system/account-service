package com.bank.account.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

@Repository
public class AccountNumberSequenceRepository {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public long getNextVal() {
        String key = "ACCOUNT_NO";

        AccountNumberSequence seq = em.find(AccountNumberSequence.class, key);
        if (seq == null) {
            seq = new AccountNumberSequence(key, 1000000001L);
            em.persist(seq);
            em.flush();
        }

        long current = seq.getNextVal();
        seq.setNextVal(current + 1);
        em.merge(seq);
        em.flush();

        return current;
    }
}
