
package com.example.demo.services;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dtos.UserDTO;
import com.example.demo.models.UserModel;
import com.example.demo.repositories.UserRepository;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserModel> getAllUsers() {
        return repository.findAll();
    }

    public List<UserModel> getAllUsers(String busca) {
        if (!StringUtils.hasText(busca)) {
            return getAllUsers();
        }

        String termo = busca.trim();
        return repository
            .findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(
                termo,
                termo
            );
    }

    public UserModel find(Integer id) {
        Optional<UserModel> user = repository.findById(id);
        return user.orElse(null);
    }

    private String validarTipo(String tipo) {
        if (!StringUtils.hasText(tipo)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Tipo de usuário inválido."
            );
        }

        String tipoNormalizado = tipo.trim().toUpperCase();

        if (!tipoNormalizado.equals("ADMIN")
                && !tipoNormalizado.equals("USER")
                && !tipoNormalizado.equals("CORRETOR")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Tipo de usuário inválido."
            );
        }

        return tipoNormalizado;
    }

    public UserModel insert(UserModel user) {
        if (user == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Dados do usuário são obrigatórios."
            );
        }

        if (user.getId() != null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Não informe ID para cadastrar usuário."
            );
        }

        UserDTO dto = new UserDTO();
        dto.setNome(user.getNome());
        dto.setEmail(user.getEmail());
        dto.setSenha(user.getSenha());
        dto.setTipo(user.getTipo());

        return insert(dto);
    }

    public UserModel update(UserModel user) {
        if (user == null || user.getId() == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setNome(user.getNome());
        dto.setEmail(user.getEmail());
        dto.setSenha(user.getSenha());
        dto.setTipo(user.getTipo());

        return update(dto);
    }

    public void delete(Integer id, String emailAutenticado) {
        UserModel usuario = find(id);

        if (usuario == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuário não encontrado."
            );
        }

        if (usuario.getEmail() != null
                && usuario.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Você não pode excluir seu próprio usuário."
            );
        }

        repository.delete(usuario);
    }

    public UserModel insert(UserDTO dto) {
        if (dto == null
                || !StringUtils.hasText(dto.getNome())
                || !StringUtils.hasText(dto.getEmail())
                || !StringUtils.hasText(dto.getSenha())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe nome, e-mail e senha."
            );
        }

        if (repository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "E-mail já cadastrado."
            );
        }

        String tipo = StringUtils.hasText(dto.getTipo())
                ? validarTipo(dto.getTipo())
                : "USER";

        UserModel model = new UserModel();
        model.setNome(dto.getNome());
        model.setEmail(dto.getEmail());
        model.setSenha(passwordEncoder.encode(dto.getSenha()));
        model.setTipo(tipo);

        return repository.save(model);
    }

    public UserModel registerPublic(UserDTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Dados do usuário são obrigatórios."
            );
        }

        if (!StringUtils.hasText(dto.getEmail())
                || !dto.getEmail().matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe um endereço de e-mail válido."
            );
        }

        if (!StringUtils.hasText(dto.getSenha())
                || dto.getSenha().length() < 6) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A senha deve ter pelo menos 6 caracteres."
            );
        }

        // Cadastro público sempre cria um cliente.
        dto.setTipo("USER");

        return insert(dto);
    }

    public UserModel update(UserDTO dto) {
        if (dto == null || dto.getId() == null) {
            return null;
        }

        UserModel model = find(dto.getId());

        if (model == null) {
            return null;
        }

        if (dto.getNome() != null) {
            model.setNome(dto.getNome());
        }

        if (dto.getEmail() != null
                && !dto.getEmail().equals(model.getEmail())) {

            if (repository.findByEmail(dto.getEmail()).isPresent()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "E-mail já cadastrado."
                );
            }

            model.setEmail(dto.getEmail());
        }

        if (StringUtils.hasText(dto.getSenha())) {
            model.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        if (dto.getTipo() != null) {
            model.setTipo(validarTipo(dto.getTipo()));
        }

        return repository.save(model);
    }
}
