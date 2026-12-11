
package com.example.demo.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.ImovelModel;
import com.example.demo.models.OfertaModel;
import com.example.demo.models.UserModel;
import com.example.demo.repositories.ImovelRepository;
import com.example.demo.repositories.OfertaRepository;
import com.example.demo.repositories.UserRepository;

@Service
public class OfertaService {

    private final OfertaRepository ofertaRepository;
    private final ImovelRepository imovelRepository;
    private final UserRepository userRepository;

    public OfertaService(
            OfertaRepository ofertaRepository,
            ImovelRepository imovelRepository,
            UserRepository userRepository) {

        this.ofertaRepository = ofertaRepository;
        this.imovelRepository = imovelRepository;
        this.userRepository = userRepository;
    }

    // Identifica o usuário autenticado pelo JWT.
    private UserModel usuarioAutenticado(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuário não autenticado."
            );
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não encontrado."
                ));
    }

    // Confere o perfil do usuário.
    private void verificarPerfil(UserModel usuario, String perfil) {

        if (!perfil.equalsIgnoreCase(usuario.getTipo())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Você não possui permissão para esta operação."
            );
        }
    }

    // Cliente envia uma nova oferta.
    @Transactional
    public OfertaModel enviarOferta(
            Integer imovelId,
            BigDecimal valor,
            String observacao,
            String tipoOferta,
            Authentication authentication) {

        UserModel cliente = usuarioAutenticado(authentication);

        verificarPerfil(cliente, "USER");

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O valor da oferta deve ser maior que zero."
            );
        }

        if (valor.scale() > 2 || valor.precision() > 15) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Valor da oferta fora do formato permitido."
            );
        }

        ImovelModel imovel = imovelRepository.findById(imovelId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Imóvel não encontrado."
                ));

        if (!"DISPONIVEL".equalsIgnoreCase(imovel.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este imóvel não está disponível para ofertas."
            );
        }

        if (ofertaRepository.existsByClienteIdAndImovelIdAndStatus(
                cliente.getId(), imovelId, "PENDENTE")) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Você já possui uma oferta pendente para este imóvel."
            );
        }

        String tipoNormalizado = tipoOferta == null
                ? null
                : tipoOferta.trim().toUpperCase(Locale.ROOT);
        if (tipoNormalizado != null && !List.of("VENDA", "ALUGUEL")
                .contains(tipoNormalizado)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Tipo da oferta inválido."
            );
        }

        if (tipoNormalizado == null) {
            tipoNormalizado = "ALUGUEL"
                    .equalsIgnoreCase(imovel.getFinalidade())
                    ? "ALUGUEL"
                    : "VENDA";
        }

        OfertaModel oferta = new OfertaModel();

        oferta.setImovel(imovel);
        oferta.setCliente(cliente);
        oferta.setValorOferta(valor);
        oferta.setObservacao(observacao);
        oferta.setTipoOferta(tipoNormalizado);
        oferta.setStatus("PENDENTE");

        return ofertaRepository.save(oferta);
    }

    // Cliente consulta suas próprias ofertas.
    @Transactional(readOnly = true)
    public List<OfertaModel> minhasOfertas(Authentication authentication) {

        UserModel cliente = usuarioAutenticado(authentication);

        verificarPerfil(cliente, "USER");

        return ofertaRepository.findByClienteIdOrderByDataOfertaDesc(
            cliente.getId()
        );
    }

    // Corretor consulta todas as ofertas pendentes.
    @Transactional(readOnly = true)
    public List<OfertaModel> ofertasPendentes(Authentication authentication) {

        UserModel corretor = usuarioAutenticado(authentication);

        verificarPerfil(corretor, "CORRETOR");

        return ofertaRepository.findByStatusOrderByDataOfertaDesc(
            "PENDENTE"
        );
    }

    // Corretor aceita uma oferta pendente.
    @Transactional
    public OfertaModel aceitarOferta(
            Integer ofertaId,
            Authentication authentication) {

        UserModel corretor = usuarioAutenticado(authentication);
        verificarPerfil(corretor, "CORRETOR");

        OfertaModel oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oferta não encontrada."
                ));

        if (!"PENDENTE".equals(oferta.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Somente ofertas pendentes podem ser aceitas."
            );
        }

        oferta.setStatus("ACEITA");
        oferta.setCorretor(corretor);

        ImovelModel imovel = oferta.getImovel();
        imovel.setStatus("RESERVADO");

        for (OfertaModel outra :
                ofertaRepository.findByImovelIdAndStatus(
                        imovel.getId(), "PENDENTE")) {
            if (!outra.getId().equals(oferta.getId())) {
                outra.setStatus("EM_ESPERA");
                ofertaRepository.save(outra);
            }
        }

        return ofertaRepository.save(oferta);
    }

    // Corretor recusa uma oferta pendente.
    @Transactional
    public OfertaModel recusarOferta(
            Integer ofertaId,
            Authentication authentication) {

        UserModel corretor = usuarioAutenticado(authentication);
        verificarPerfil(corretor, "CORRETOR");

        OfertaModel oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oferta não encontrada."
                ));

        if (!"PENDENTE".equals(oferta.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Somente ofertas pendentes podem ser recusadas."
            );
        }

        oferta.setStatus("RECUSADA");
        oferta.setCorretor(corretor);

        return ofertaRepository.save(oferta);
    }


    // Lista as ofertas aceitas pelo corretor autenticado.
    @Transactional(readOnly = true)
    public List<OfertaModel> ofertasAceitas(
            Authentication authentication) {

        UserModel corretor = usuarioAutenticado(authentication);

        verificarPerfil(corretor, "CORRETOR");

        return ofertaRepository
                .findByCorretorIdAndStatusOrderByDataOfertaDesc(
                    corretor.getId(),
                    "ACEITA"
                );
    }

    @Transactional(readOnly = true)
    public List<OfertaModel> ofertasAdmin(
            Authentication authentication,
            String status) {

        UserModel admin = usuarioAutenticado(authentication);
        verificarPerfil(admin, "ADMIN");

        List<OfertaModel> todas =
                ofertaRepository.findAllByOrderByDataOfertaDesc();

        if (status == null || status.isBlank()
                || "TODAS".equalsIgnoreCase(status)) {
            return todas;
        }

        String statusNormalizado = status.trim().toUpperCase(Locale.ROOT);
        if (!List.of("PENDENTE", "ACEITA", "RECUSADA", "EM_ESPERA")
                .contains(statusNormalizado)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Situação de oferta inválida."
            );
        }

        return todas.stream()
                .filter(oferta ->
                    statusNormalizado.equals(oferta.getStatus()))
                .toList();
    }

    @Transactional
    public OfertaModel aceitarOfertaAdmin(
            Integer ofertaId,
            Integer corretorId,
            Authentication authentication) {

        UserModel admin = usuarioAutenticado(authentication);
        verificarPerfil(admin, "ADMIN");

        if (corretorId == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Selecione o corretor responsável pela oferta."
            );
        }

        UserModel corretor = userRepository.findById(corretorId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Corretor não encontrado."
                ));
        verificarPerfil(corretor, "CORRETOR");

        OfertaModel oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oferta não encontrada."
                ));

        if (!"PENDENTE".equals(oferta.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Somente ofertas pendentes podem ser aceitas."
            );
        }

        oferta.setStatus("ACEITA");
        oferta.setCorretor(corretor);
        ImovelModel imovel = oferta.getImovel();
        imovel.setStatus("RESERVADO");

        for (OfertaModel outra :
                ofertaRepository.findByImovelIdAndStatus(
                        imovel.getId(), "PENDENTE")) {
            if (!outra.getId().equals(oferta.getId())) {
                outra.setStatus("EM_ESPERA");
                ofertaRepository.save(outra);
            }
        }
        return ofertaRepository.save(oferta);
    }

    @Transactional
    public OfertaModel recusarOfertaAdmin(
            Integer ofertaId,
            Authentication authentication) {

        UserModel admin = usuarioAutenticado(authentication);
        verificarPerfil(admin, "ADMIN");

        OfertaModel oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oferta não encontrada."
                ));

        if (!"PENDENTE".equals(oferta.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Somente ofertas pendentes podem ser recusadas."
            );
        }

        oferta.setStatus("RECUSADA");
        return ofertaRepository.save(oferta);
    }


}
