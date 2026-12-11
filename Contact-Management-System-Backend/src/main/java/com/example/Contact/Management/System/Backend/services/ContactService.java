package com.example.Contact.Management.System.Backend.services;

import com.example.Contact.Management.System.Backend.Repository.ContactRepository;
import com.example.Contact.Management.System.Backend.Repository.UserRepository;
import com.example.Contact.Management.System.Backend.dto.ContactRequest;
import com.example.Contact.Management.System.Backend.dto.ContactResponse;
import com.example.Contact.Management.System.Backend.dto.PageResponse;
import com.example.Contact.Management.System.Backend.entity.Contact;
import com.example.Contact.Management.System.Backend.entity.ContactEmail;
import com.example.Contact.Management.System.Backend.entity.ContactPhone;
import com.example.Contact.Management.System.Backend.entity.User;
import com.example.Contact.Management.System.Backend.exceptions.ResourceNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public ContactService(ContactRepository contactRepository, UserRepository userRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ContactResponse create(Long userId, ContactRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Contact contact = new Contact();
        contact.setUser(user);
        apply(contact, request);

        Contact saved = contactRepository.save(contact);
        log.info("Contact created: id={}, userId={}", saved.getId(), userId);
        return ContactResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ContactResponse get(Long userId, Long contactId) {
        return ContactResponse.from(findOwned(userId, contactId));
    }

    @Transactional(readOnly = true)
    public PageResponse<ContactResponse> list(Long userId, String query, Pageable pageable) {
        Page<Contact> page = (query == null || query.isBlank())
                ? contactRepository.findByUserId(userId, pageable)
                : contactRepository.search(userId, query.trim(), pageable);
        return PageResponse.from(page.map(ContactResponse::from));
    }

    @Transactional
    public ContactResponse update(Long userId, Long contactId, ContactRequest request) {
        Contact contact = findOwned(userId, contactId);
        apply(contact, request);
        contactRepository.flush();
        log.info("Contact updated: id={}, userId={}", contactId, userId);
        return ContactResponse.from(contact);
    }

    @Transactional
    public void delete(Long userId, Long contactId) {
        Contact contact = findOwned(userId, contactId);
        contactRepository.delete(contact);
        log.info("Contact deleted: id={}, userId={}", contactId, userId);
    }

    private Contact findOwned(Long userId, Long contactId) {
        return contactRepository.findByIdAndUserId(contactId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
    }

    private void apply(Contact contact, ContactRequest request) {
        contact.setFirstName(request.firstName().trim());
        contact.setLastName(request.lastName().trim());
        contact.setTitle(blankToNull(request.title()));

        contact.getEmails().clear();
        request.emails().forEach(e -> {
            ContactEmail email = new ContactEmail();
            email.setEmail(e.email().trim().toLowerCase(Locale.ROOT));
            email.setLabel(e.label());
            contact.addEmail(email);
        });

        contact.getPhones().clear();
        request.phones().forEach(p -> {
            ContactPhone phone = new ContactPhone();
            phone.setPhoneNumber(p.phoneNumber().trim());
            phone.setLabel(p.label());
            contact.addPhone(phone);
        });
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
