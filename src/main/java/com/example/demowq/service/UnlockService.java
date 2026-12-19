package com.example.demowq.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.example.demowq.model.UnlockRecord;
import com.example.demowq.repository.UnlockRecordRepository;

@Service
public class UnlockService {

    private final UnlockRecordRepository repo;
    private final int freeLimit;

    public UnlockService(UnlockRecordRepository repo,
                         @Value("${app.free-unlocks:2}") int freeLimit) {
        this.repo = repo;
        this.freeLimit = freeLimit;
    }

    public boolean isUnlocked(String username, String type, Long id) {
        return repo.existsByUsernameAndItemTypeAndItemId(username, type, id);
    }

    public long freeLeft(String username) {
        return Math.max(0, freeLimit - repo.countByUsernameAndPaidFalse(username));
    }

    public boolean unlockFree(String username, String type, Long id) {
        if (isUnlocked(username, type, id)) return true;
        if (freeLeft(username) <= 0) return false;
        save(username, type, id, false, null);
        return true;
    }

    public void unlockPaid(String username, String type, Long id, String paymentId) {
        if (repo.existsByPaymentId(paymentId)) return;
        if (isUnlocked(username, type, id)) return;
        save(username, type, id, true, paymentId);
    }

    private void save(String username, String type, Long id, boolean paid, String paymentId) {
        UnlockRecord r = new UnlockRecord();
        r.setUsername(username);
        r.setItemType(type);
        r.setItemId(id);
        r.setPaid(paid);
        r.setPaymentId(paymentId);
        try {
            repo.save(r);
        } catch (DataIntegrityViolationException e) {
            // दो बार क्लिक हो गया, पहले से अनलॉक है
        }
    }
}