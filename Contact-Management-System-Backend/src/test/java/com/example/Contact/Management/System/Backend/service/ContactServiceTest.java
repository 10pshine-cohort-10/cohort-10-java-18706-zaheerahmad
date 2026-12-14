package com.example.Contact.Management.System.Backend.service;

import com.example.Contact.Management.System.Backend.Repository.ContactRepository;
import com.example.Contact.Management.System.Backend.Repository.UserRepository;
import com.example.Contact.Management.System.Backend.dto.ContactRequest;
import com.example.Contact.Management.System.Backend.dto.ContactResponse;
import com.example.Contact.Management.System.Backend.dto.EmailRequest;
import com.example.Contact.Management.System.Backend.dto.PageResponse;
import com.example.Contact.Management.System.Backend.dto.PhoneRequest;
import com.example.Contact.Management.System.Backend.entity.Contact;
import com.example.Contact.Management.System.Backend.entity.ContactEmail;
import com.example.Contact.Management.System.Backend.entity.ContactLabel;
import com.example.Contact.Management.System.Backend.entity.User;
import com.example.Contact.Management.System.Backend.exceptions.ResourceNotFoundException;
import com.example.Contact.Management.System.Backend.services.ContactService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    private static final Long USER_ID = 1L;
    private static final Long CONTACT_ID = 10L;
    private static final Pageable PAGE = PageRequest.of(0, 10);

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ContactService contactService;

    @Test
    void createBuildsContactWithNormalizedEmailsAndPhones() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(new User()));
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));
        var request = new ContactRequest(" John ", "Smith", " ",
                List.of(new EmailRequest("John@Work.com", ContactLabel.WORK)),
                List.of(new PhoneRequest("+923001234567", ContactLabel.HOME)));

        ContactResponse response = contactService.create(USER_ID, request);

        assertEquals("John", response.firstName());
        assertNull(response.title());
        assertEquals("john@work.com", response.emails().get(0).email());
        assertEquals(ContactLabel.HOME, response.phones().get(0).label());
    }

    @Test
    void createLowercasesEmailIgnoringDefaultLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(new User()));
            when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));
            var request = new ContactRequest("John", "Smith", null,
                    List.of(new EmailRequest("INFO@Example.com", ContactLabel.WORK)), null);

            ContactResponse response = contactService.create(USER_ID, request);

            assertEquals("info@example.com", response.emails().get(0).email());
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void createFailsWhenUserIsMissing() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());
        var request = new ContactRequest("John", "Smith", null, null, null);

        assertThrows(ResourceNotFoundException.class, () -> contactService.create(USER_ID, request));
        verify(contactRepository, never()).save(any());
    }

    @Test
    void getReturnsOwnedContact() {
        when(contactRepository.findByIdAndUserId(CONTACT_ID, USER_ID))
                .thenReturn(Optional.of(contact("John", "Smith")));

        assertEquals("John", contactService.get(USER_ID, CONTACT_ID).firstName());
    }

    @Test
    void getFailsForContactNotOwnedByUser() {
        when(contactRepository.findByIdAndUserId(CONTACT_ID, USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contactService.get(USER_ID, CONTACT_ID));
    }

    @Test
    void listWithoutQueryUsesPlainFind() {
        when(contactRepository.findByUserId(USER_ID, PAGE))
                .thenReturn(new PageImpl<>(List.of(contact("John", "Smith")), PAGE, 1));

        PageResponse<ContactResponse> result = contactService.list(USER_ID, "  ", PAGE);

        assertEquals(1, result.totalElements());
        verify(contactRepository, never()).search(any(), any(), any());
    }

    @Test
    void listWithQueryUsesSearch() {
        when(contactRepository.search(USER_ID, "joh", PAGE))
                .thenReturn(new PageImpl<>(List.of(contact("John", "Smith")), PAGE, 1));

        PageResponse<ContactResponse> result = contactService.list(USER_ID, " joh ", PAGE);

        assertEquals("John", result.content().get(0).firstName());
        verify(contactRepository, never()).findByUserId(any(), any());
    }

    @Test
    void updateReplacesFieldsAndChildren() {
        Contact existing = contact("John", "Smith");
        ContactEmail oldEmail = new ContactEmail();
        oldEmail.setEmail("old@example.com");
        oldEmail.setLabel(ContactLabel.OTHER);
        existing.addEmail(oldEmail);
        when(contactRepository.findByIdAndUserId(CONTACT_ID, USER_ID)).thenReturn(Optional.of(existing));
        var request = new ContactRequest("Jane", "Doe", "Manager",
                List.of(new EmailRequest("jane@work.com", ContactLabel.WORK)), null);

        ContactResponse response = contactService.update(USER_ID, CONTACT_ID, request);

        assertEquals("Jane", response.firstName());
        assertEquals("Manager", response.title());
        assertEquals(1, response.emails().size());
        assertEquals("jane@work.com", response.emails().get(0).email());
    }

    @Test
    void updateFailsForContactNotOwnedByUser() {
        when(contactRepository.findByIdAndUserId(CONTACT_ID, USER_ID)).thenReturn(Optional.empty());
        var request = new ContactRequest("Jane", "Doe", null, null, null);

        assertThrows(ResourceNotFoundException.class,
                () -> contactService.update(USER_ID, CONTACT_ID, request));
    }

    @Test
    void deleteRemovesOwnedContact() {
        Contact existing = contact("John", "Smith");
        when(contactRepository.findByIdAndUserId(CONTACT_ID, USER_ID)).thenReturn(Optional.of(existing));

        contactService.delete(USER_ID, CONTACT_ID);

        verify(contactRepository).delete(existing);
    }

    @Test
    void deleteFailsForContactNotOwnedByUser() {
        when(contactRepository.findByIdAndUserId(CONTACT_ID, USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> contactService.delete(USER_ID, CONTACT_ID));
        verify(contactRepository, never()).delete(any());
    }

    private Contact contact(String firstName, String lastName) {
        Contact contact = new Contact();
        contact.setFirstName(firstName);
        contact.setLastName(lastName);
        return contact;
    }
}