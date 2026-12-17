package com.example.Contact.Management.System.Backend.dto;

import com.example.Contact.Management.System.Backend.entity.ContactLabel;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validContactWithEmailAndPhone() {
        var request = new ContactRequest("John", "Smith", "Engineer",
                List.of(new EmailRequest("john@work.com", ContactLabel.WORK)),
                List.of(new PhoneRequest("+923001234567", ContactLabel.HOME)));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void nullListsBecomeEmpty() {
        var request = new ContactRequest("John", "Smith", null, null, null);

        assertTrue(request.emails().isEmpty());
        assertTrue(request.phones().isEmpty());
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void blankNamesAreRejected() {
        var request = new ContactRequest(" ", "", null, null, null);

        assertEquals(2, validator.validate(request).size());
    }

    @Test
    void nestedEmailAndPhoneAreValidated() {
        var request = new ContactRequest("John", "Smith", null,
                List.of(new EmailRequest("not-an-email", ContactLabel.WORK)),
                List.of(new PhoneRequest("abc", ContactLabel.HOME)));

        assertEquals(2, validator.validate(request).size());
    }

    @Test
    void nullEmailElementIsRejected() {
        var request = new ContactRequest("John", "Smith", null, Collections.singletonList(null), null);

        assertEquals(1, validator.validate(request).size());
    }

    @Test
    void nullPhoneElementIsRejected() {
        var request = new ContactRequest("John", "Smith", null, null, Collections.singletonList(null));

        assertEquals(1, validator.validate(request).size());
    }
}