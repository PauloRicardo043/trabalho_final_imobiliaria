package com.example.demo.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dtos.FotoImovelResponseDTO;
import com.example.demo.models.FotoImovelModel;
import com.example.demo.services.FotoImovelService;

@RestController
@RequestMapping("/fotos")
public class FotoImovelController {
    @Autowired
    private FotoImovelService service;

    @GetMapping("/imovel/{imovelId}")
    public ResponseEntity<List<FotoImovelResponseDTO>> listarPorImovel(
            @PathVariable Integer imovelId) {
        try {
            return ResponseEntity.ok(
                service.listarPorImovel(imovelId).stream()
                    .map(FotoImovelResponseDTO::fromModel)
                    .toList()
            );
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/arquivo")
    public ResponseEntity<Resource> arquivo(@PathVariable Integer id) {
        try {
            Path caminho = service.obterCaminho(id);
            if (!Files.isRegularFile(caminho)) {
                return ResponseEntity.notFound().build();
            }

            String contentType = detectarContentType(caminho);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(
                        contentType == null
                            ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                            : contentType))
                    .body(new FileSystemResource(caminho));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private String detectarContentType(Path caminho) throws IOException {
        byte[] assinatura = Files.readAllBytes(caminho);
        if (assinatura.length >= 12
                && assinatura[0] == 'R'
                && assinatura[1] == 'I'
                && assinatura[2] == 'F'
                && assinatura[3] == 'F'
                && assinatura[8] == 'W'
                && assinatura[9] == 'E'
                && assinatura[10] == 'B'
                && assinatura[11] == 'P') {
            return "image/webp";
        }
        if (assinatura.length >= 3
                && (assinatura[0] & 0xff) == 0xff
                && (assinatura[1] & 0xff) == 0xd8
                && (assinatura[2] & 0xff) == 0xff) {
            return "image/jpeg";
        }
        if (assinatura.length >= 8
                && (assinatura[0] & 0xff) == 0x89
                && assinatura[1] == 'P'
                && assinatura[2] == 'N'
                && assinatura[3] == 'G') {
            return "image/png";
        }
        return Files.probeContentType(caminho);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FotoImovelModel> salvar(
            @RequestParam("arquivo") MultipartFile arquivo,
            @RequestParam("imovelId") Integer imovelId) {
        try {
            if (arquivo.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            FotoImovelModel fotoImovelModel = service.salvar(arquivo, imovelId);
            return ResponseEntity.status(HttpStatus.CREATED).body(fotoImovelModel);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FotoImovelModel> editar(
            @PathVariable Integer id,
            @RequestParam("arquivo") MultipartFile arquivo) {
        if (arquivo.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            return ResponseEntity.ok(service.editar(id, arquivo));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        try {
            service.excluir(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}/destaque")
    public ResponseEntity<FotoImovelModel> tornarDestaque(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(service.tornarDestaque(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
