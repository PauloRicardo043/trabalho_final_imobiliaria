package com.example.demo.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.UserModel;
import com.example.demo.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    @Test
    void naoPermiteExcluirOUsuarioAutenticado() {
        UserModel usuario = new UserModel(
            7, "Admin", "admin@example.com", "senha", "ADMIN");
        when(repository.findById(7)).thenReturn(Optional.of(usuario));

        ResponseStatusException erro = assertThrows(
            ResponseStatusException.class,
            () -> service.delete(7, "ADMIN@example.com")
        );

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(repository, never()).delete(usuario);
    }

    @Test
    void permiteExcluirOutroUsuario() {
        UserModel usuario = new UserModel(
            8, "Corretor", "corretor@example.com", "senha", "CORRETOR");
        when(repository.findById(8)).thenReturn(Optional.of(usuario));

        service.delete(8, "admin@example.com");

        verify(repository).delete(usuario);
    }
}
