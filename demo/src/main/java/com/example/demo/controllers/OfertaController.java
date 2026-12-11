
package com.example.demo.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dtos.AtribuirOfertaDTO;
import com.example.demo.dtos.OfertaRequestDTO;
import com.example.demo.dtos.OfertaResponseDTO;
import com.example.demo.models.OfertaModel;
import com.example.demo.services.OfertaService;

@RestController
@RequestMapping("/ofertas")
public class OfertaController {

    private final OfertaService ofertaService;

    public OfertaController(OfertaService ofertaService) {
        this.ofertaService = ofertaService;
    }

    // Cliente envia uma oferta.
    @PostMapping
    public ResponseEntity<OfertaResponseDTO> enviarOferta(
            @RequestBody OfertaRequestDTO dto,
            Authentication authentication) {

        OfertaModel oferta = ofertaService.enviarOferta(
            dto.imovelId(),
            dto.valorOferta(),
            dto.observacao(),
            dto.tipoOferta(),
            authentication
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(OfertaResponseDTO.fromModel(oferta));
    }

    // Cliente consulta suas próprias ofertas.
    @GetMapping("/minhas")
    public ResponseEntity<List<OfertaResponseDTO>> minhasOfertas(
            Authentication authentication) {

        List<OfertaResponseDTO> ofertas = ofertaService
                .minhasOfertas(authentication)
                .stream()
                .map(OfertaResponseDTO::fromModel)
                .toList();

        return ResponseEntity.ok(ofertas);
    }

    // Corretor consulta ofertas pendentes.
    @GetMapping("/pendentes")
    public ResponseEntity<List<OfertaResponseDTO>> ofertasPendentes(
            Authentication authentication) {

        List<OfertaResponseDTO> ofertas = ofertaService
                .ofertasPendentes(authentication)
                .stream()
                .map(OfertaResponseDTO::fromModel)
                .toList();

        return ResponseEntity.ok(ofertas);
    }

    // Corretor aceita uma oferta.
    @PatchMapping("/{id}/aceitar")
    public ResponseEntity<OfertaResponseDTO> aceitarOferta(
            @PathVariable Integer id,
            Authentication authentication) {

        OfertaModel oferta = ofertaService.aceitarOferta(
            id,
            authentication
        );

        return ResponseEntity.ok(
            OfertaResponseDTO.fromModel(oferta)
        );
    }

    // Corretor recusa uma oferta.
    @PatchMapping("/{id}/recusar")
    public ResponseEntity<OfertaResponseDTO> recusarOferta(
            @PathVariable Integer id,
            Authentication authentication) {

        OfertaModel oferta = ofertaService.recusarOferta(
            id,
            authentication
        );

        return ResponseEntity.ok(
            OfertaResponseDTO.fromModel(oferta)
        );
    }


    // Corretor consulta suas ofertas aceitas.
    @GetMapping("/aceitas")
    public ResponseEntity<List<OfertaResponseDTO>> ofertasAceitas(
            Authentication authentication) {

        List<OfertaResponseDTO> ofertas = ofertaService
                .ofertasAceitas(authentication)
                .stream()
                .map(OfertaResponseDTO::fromModel)
                .toList();

        return ResponseEntity.ok(ofertas);
    }

    @GetMapping("/admin")
    public ResponseEntity<List<OfertaResponseDTO>> ofertasAdmin(
            @RequestParam(required = false) String status,
            Authentication authentication) {

        List<OfertaResponseDTO> ofertas = ofertaService
                .ofertasAdmin(authentication, status)
                .stream()
                .map(OfertaResponseDTO::fromModel)
                .toList();

        return ResponseEntity.ok(ofertas);
    }

    @PatchMapping("/admin/{id}/aceitar")
    public ResponseEntity<OfertaResponseDTO> aceitarOfertaAdmin(
            @PathVariable Integer id,
            @RequestBody AtribuirOfertaDTO dto,
            Authentication authentication) {

        OfertaModel oferta = ofertaService.aceitarOfertaAdmin(
            id,
            dto == null ? null : dto.corretorId(),
            authentication
        );

        return ResponseEntity.ok(OfertaResponseDTO.fromModel(oferta));
    }

    @PatchMapping("/admin/{id}/recusar")
    public ResponseEntity<OfertaResponseDTO> recusarOfertaAdmin(
            @PathVariable Integer id,
            Authentication authentication) {

        OfertaModel oferta =
                ofertaService.recusarOfertaAdmin(id, authentication);

        return ResponseEntity.ok(OfertaResponseDTO.fromModel(oferta));
    }


}
