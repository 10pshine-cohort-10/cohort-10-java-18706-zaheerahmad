package com.example.Contact.Management.System.Backend;

import com.example.Contact.Management.System.Backend.Repository.ContactRepository;
import com.example.Contact.Management.System.Backend.Repository.UserRepository;
import com.example.Contact.Management.System.Backend.entity.Contact;
import com.example.Contact.Management.System.Backend.entity.ContactEmail;
import com.example.Contact.Management.System.Backend.entity.ContactLabel;
import com.example.Contact.Management.System.Backend.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.datasource.username=test",
        "spring.datasource.password=test"
})
class ContactManagementSystemBackendApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactRepository contactRepository;

    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        alice = userRepository.save(newUser("Alice", "alice@example.com"));
        bob = userRepository.save(newUser("Bob", "bob@example.com"));
    }

    @Test
    void findByUserIdReturnsOnlyOwnContacts() {
        contactRepository.save(newContact("John", "Smith", alice));
        contactRepository.save(newContact("Jane", "Doe", bob));

        Page<Contact> result = contactRepository.findByUserId(alice.getId(), PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("John", result.getContent().get(0).getFirstName());
    }

    @Test
    void findByIdAndUserIdHidesOtherUsersContacts() {
        Contact saved = contactRepository.save(newContact("John", "Smith", alice));

        assertTrue(contactRepository.findByIdAndUserId(saved.getId(), alice.getId()).isPresent());
        assertTrue(contactRepository.findByIdAndUserId(saved.getId(), bob.getId()).isEmpty());
    }

    @Test
    void searchMatchesFirstOrLastNameIgnoringCase() {
        contactRepository.save(newContact("John", "Smith", alice));
        contactRepository.save(newContact("Jane", "Doe", alice));

        assertEquals(1, contactRepository.search(alice.getId(), "joh", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, contactRepository.search(alice.getId(), "DOE", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, contactRepository.search(alice.getId(), "xyz", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void searchDoesNotReturnOtherUsersContacts() {
        contactRepository.save(newContact("John", "Smith", bob));

        assertEquals(0, contactRepository.search(alice.getId(), "john", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void savingContactCascadesToEmails() {
        Contact contact = newContact("John", "Smith", alice);
        ContactEmail email = new ContactEmail();
        email.setEmail("john@work.com");
        email.setLabel(ContactLabel.WORK);
        contact.addEmail(email);

        Contact saved = contactRepository.saveAndFlush(contact);

        assertEquals(1, saved.getEmails().size());
        assertTrue(saved.getEmails().get(0).getId() != null);
    }

    private User newUser(String firstName, String email) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName("Tester");
        user.setEmail(email);
        user.setPassword("hashed-password");
        return user;
    }

    private Contact newContact(String firstName, String lastName, User owner) {
        Contact contact = new Contact();
        contact.setFirstName(firstName);
        contact.setLastName(lastName);
        contact.setUser(owner);
        return contact;
    }
}
