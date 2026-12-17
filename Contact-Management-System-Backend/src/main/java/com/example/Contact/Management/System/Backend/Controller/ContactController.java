package com.example.Contact.Management.System.Backend.controller;

import com.example.Contact.Management.System.Backend.dto.ContactRequest;
import com.example.Contact.Management.System.Backend.dto.ContactResponse;
import com.example.Contact.Management.System.Backend.dto.PageResponse;
import com.example.Contact.Management.System.Backend.exceptions.BadRequestException;
import com.example.Contact.Management.System.Backend.services.ContactService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private static final int MAX_PAGE_SIZE = 100;

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public PageResponse<ContactResponse> list(@AuthenticationPrincipal Jwt jwt,
                                              @RequestParam(required = false) String search,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        if ((long) safePage * safeSize > Integer.MAX_VALUE) {
            throw new BadRequestException("Requested page is out of range");
        }
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("lastName", "firstName"));
        return contactService.list(userId(jwt), search, pageable);
    }

    @GetMapping("/{id}")
    public ContactResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return contactService.get(userId(jwt), id);
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(@AuthenticationPrincipal Jwt jwt,
                                                  @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contactService.create(userId(jwt), request));
    }

    @PutMapping("/{id}")
    public ContactResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                  @Valid @RequestBody ContactRequest request) {
        return contactService.update(userId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        contactService.delete(userId(jwt), id);
        return ResponseEntity.noContent().build();
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}