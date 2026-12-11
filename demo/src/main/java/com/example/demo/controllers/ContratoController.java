
package com.example.demo.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dtos.AssinaturaRequestDTO;
import com.example.demo.dtos.ContratoRequestDTO;
import com.example.demo.dtos.ContratoResponseDTO;
import com.example.demo.services.ContratoService;

@RestController
@RequestMapping("/contratos")
public class ContratoController {

    private final ContratoService service;

    public ContratoController(ContratoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ContratoResponseDTO> preparar(
            @RequestBody ContratoRequestDTO dto,
            Authentication auth) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ContratoResponseDTO.fromModel(
                service.preparar(dto.ofertaId(), auth)
            )
        );
    }

    @PatchMapping("/{id}/aprovar")
    public ContratoResponseDTO aprovar(
            @PathVariable Integer id,
            Authentication auth) {

        return ContratoResponseDTO.fromModel(
            service.aprovar(id, auth));
    }

    @PatchMapping("/{id}/rejeitar")
    public ContratoResponseDTO rejeitar(
            @PathVariable Integer id,
            Authentication auth) {

        return ContratoResponseDTO.fromModel(
            service.rejeitar(id, auth));
    }

    @PatchMapping("/{id}/cancelar")
    public ContratoResponseDTO cancelar(
            @PathVariable Integer id,
            Authentication auth) {
        return ContratoResponseDTO.fromModel(
            service.cancelar(id, auth));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(
            @PathVariable Integer id,
            Authentication auth) {

        return ResponseEntity.ok()
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"contrato-" + id + ".pdf\""
            )
            .contentType(MediaType.APPLICATION_PDF)
            .body(service.gerarPdf(id, auth));
    }

    @PatchMapping("/{id}/assinar")
    public ContratoResponseDTO assinar(
            @PathVariable Integer id,
            @RequestBody AssinaturaRequestDTO dto,
            Authentication auth) {

        return ContratoResponseDTO.fromModel(
            service.assinar(id, dto.assinatura(), auth));
    }

    @GetMapping("/meus")
    public List<ContratoResponseDTO> meus(Authentication auth) {
        return service.meusContratos(auth).stream()
            .map(ContratoResponseDTO::fromModel).toList();
    }

    @GetMapping("/corretor")
    public List<ContratoResponseDTO> corretor(Authentication auth) {
        return service.contratosCorretor(auth).stream()
            .map(ContratoResponseDTO::fromModel).toList();
    }

    @GetMapping("/admin")
    public List<ContratoResponseDTO> admin(Authentication auth) {
        return service.contratosAdmin(auth).stream()
            .map(ContratoResponseDTO::fromModel).toList();
    }
}
