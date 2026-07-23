package com.targetbonus.service;

import com.targetbonus.model.Inquiry;
import com.targetbonus.repository.InquiryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InquiryService {

    @Autowired
    private InquiryRepository inquiryRepository;

    public Inquiry create(String title, String message, String username,
                          String fullName, String userId) {
        Inquiry inq = new Inquiry();
        inq.setTitle(title);
        inq.setMessage(message);
        inq.setCreatedByUsername(username);
        inq.setCreatedByName(fullName);
        inq.setCreatedByUserId(userId);
        return inquiryRepository.save(inq);
    }

    public List<Inquiry> getAll() {
        return inquiryRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Inquiry> getByUser(String username) {
        return inquiryRepository.findByCreatedByUsernameOrderByCreatedAtDesc(username);
    }

    public Inquiry resolve(Long id, String resolverNote, String resolvedBy) {
        Inquiry inq = inquiryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Inquiry not found: " + id));
        inq.setStatus("RESOLVED");
        inq.setResolverNote(resolverNote);
        inq.setResolvedBy(resolvedBy);
        inq.setResolvedAt(java.time.LocalDateTime.now());
        return inquiryRepository.save(inq);
    }

    public Inquiry update(Long id, String title, String message, String username) {
        Inquiry inq = inquiryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Inquiry not found: " + id));
        if (!inq.getCreatedByUsername().equals(username))
            throw new IllegalArgumentException("Not authorized to edit this inquiry");
        if ("RESOLVED".equals(inq.getStatus()))
            throw new IllegalArgumentException("Cannot edit a resolved inquiry");
        inq.setTitle(title);
        inq.setMessage(message);
        return inquiryRepository.save(inq);
    }

    public void delete(Long id, String username) {
        Inquiry inq = inquiryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Inquiry not found: " + id));
        if (!inq.getCreatedByUsername().equals(username))
            throw new IllegalArgumentException("Not authorized to delete this inquiry");
        inquiryRepository.deleteById(id);
    }
}
