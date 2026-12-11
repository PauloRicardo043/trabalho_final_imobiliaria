
package com.example.demo.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.FavoritoModel;
import com.example.demo.models.ImovelModel;
import com.example.demo.models.UserModel;
import com.example.demo.repositories.FavoritoRepository;
import com.example.demo.repositories.ImovelRepository;
import com.example.demo.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/favoritos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class FavoritoController {

    private final FavoritoRepository favoritoRepository;
    private final ImovelRepository imovelRepository;
    private final UserRepository userRepository;

    private UserModel clienteAutenticado(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuário não autenticado."
            );
        }

        UserModel usuario = userRepository
            .findByEmail(authentication.getName())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não encontrado."
                )
            );

        if (!"USER".equalsIgnoreCase(usuario.getTipo())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Apenas clientes podem gerenciar favoritos."
            );
        }

        return usuario;
    }

    @GetMapping
    public List<Map<String, Object>> listar(
            Authentication authentication) {

        UserModel cliente = clienteAutenticado(authentication);

        return favoritoRepository
            .findByClienteIdOrderByDataFavoritoDesc(cliente.getId())
            .stream()
            .map(favorito -> {
                ImovelModel imovel = favorito.getImovel();

                return Map.<String, Object>of(
                    "id", favorito.getId(),
                    "imovelId", imovel.getId(),
                    "titulo", imovel.getTitulo() == null
                        ? "" : imovel.getTitulo(),
                    "status", imovel.getStatus() == null
                        ? "" : imovel.getStatus(),
                    "dataFavorito",
                    favorito.getDataFavorito().toString()
                );
            })
            .toList();
    }

    @PostMapping("/{imovelId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> adicionar(
            @PathVariable Integer imovelId,
            Authentication authentication) {

        UserModel cliente = clienteAutenticado(authentication);

        ImovelModel imovel = imovelRepository
            .findById(imovelId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Imóvel não encontrado."
                )
            );

        boolean jaExiste = favoritoRepository
            .existsByClienteIdAndImovelId(
                cliente.getId(),
                imovelId
            );

        if (jaExiste) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este imóvel já está nos seus favoritos."
            );
        }

        FavoritoModel favorito = new FavoritoModel();
        favorito.setCliente(cliente);
        favorito.setImovel(imovel);

        favoritoRepository.save(favorito);

        return Map.of(
            "mensagem", "Imóvel adicionado aos favoritos.",
            "imovelId", imovelId
        );
    }

    @DeleteMapping("/{imovelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(
            @PathVariable Integer imovelId,
            Authentication authentication) {

        UserModel cliente = clienteAutenticado(authentication);

        FavoritoModel favorito = favoritoRepository
            .findByClienteIdAndImovelId(
                cliente.getId(),
                imovelId
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Favorito não encontrado."
                )
            );

        favoritoRepository.delete(favorito);
    }
}
