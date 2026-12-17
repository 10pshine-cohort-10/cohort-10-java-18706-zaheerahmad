package com.example.Contact.Management.System.Backend.controller;

import com.example.Contact.Management.System.Backend.dto.ContactRequest;
import com.example.Contact.Management.System.Backend.dto.ContactResponse;
import com.example.Contact.Management.System.Backend.dto.PageResponse;
import com.example.Contact.Management.System.Backend.exceptions.BadRequestException;
import com.example.Contact.Management.System.Backend.services.ContactService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactControllerTest {

    @Mock
    private ContactService contactService;

    @InjectMocks
    private ContactController controller;

    private final Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject("1").build();

    private final ContactResponse sample =
            new ContactResponse(10L, "John", "Smith", null, List.of(), List.of());

    @Test
    void listCapsPageSizeAndSortsByName() {
        when(contactService.list(eq(1L), eq("john"), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(sample), 0, 100, 1, 1));

        controller.list(jwt, "john", -5, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(contactService).list(eq(1L), eq("john"), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(100, captor.getValue().getPageSize());
        assertEquals("lastName: ASC,firstName: ASC", captor.getValue().getSort().toString());
    }

    @Test
    void listRaisesTooSmallPageSizeToOne() {
        when(contactService.list(eq(1L), eq(null), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(sample), 0, 1, 1, 1));

        controller.list(jwt, null, 2, 0);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(contactService).list(eq(1L), eq(null), captor.capture());
        assertEquals(2, captor.getValue().getPageNumber());
        assertEquals(1, captor.getValue().getPageSize());
    }

    @Test
    void listRejectsOffsetBeyondIntegerRange() {
        assertThrows(BadRequestException.class, () -> controller.list(jwt, null, 21474837, 100));
        verifyNoInteractions(contactService);
    }

    @Test
    void createReturns201() {
        var request = new ContactRequest("John", "Smith", null, null, null);
        when(contactService.create(1L, request)).thenReturn(sample);

        ResponseEntity<ContactResponse> response = controller.create(jwt, request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(10L, response.getBody().id());
    }

    @Test
    void getUsesUserIdFromToken() {
        when(contactService.get(1L, 10L)).thenReturn(sample);

        assertEquals("John", controller.get(jwt, 10L).firstName());
    }

    @Test
    void updateDelegatesToService() {
        var request = new ContactRequest("John", "Smith", null, null, null);
        when(contactService.update(1L, 10L, request)).thenReturn(sample);

        assertEquals(10L, controller.update(jwt, 10L, request).id());
    }

    @Test
    void deleteReturns204() {
        ResponseEntity<Void> response = controller.delete(jwt, 10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(contactService).delete(1L, 10L);
    }
}