package com.example.demo.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.ContratoModel;
import com.example.demo.models.ImovelModel;
import com.example.demo.models.OfertaModel;
import com.example.demo.models.UserModel;
import com.example.demo.repositories.ContratoRepository;
import com.example.demo.repositories.OfertaRepository;
import com.example.demo.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class ContratoServiceTest {

    @Mock
    private ContratoRepository contratos;

    @Mock
    private OfertaRepository ofertas;

    @Mock
    private UserRepository usuarios;

    @Mock
    private EmailService emailService;

    @Test
    void preparaMinutaComDadosDoClienteImovelEOferta() {
        UserModel corretor = new UserModel(
            3, "Corretor", "corretor@example.com", "senha", "CORRETOR");
        UserModel cliente = new UserModel(
            2, "Cliente Teste", "cliente@example.com", "senha", "USER");
        ImovelModel imovel = new ImovelModel();
        imovel.setTitulo("Casa de teste");
        imovel.setEndereco("Rua Central");
        imovel.setNumero("123");
        OfertaModel oferta = new OfertaModel();
        oferta.setId(8);
        oferta.setImovel(imovel);
        oferta.setCliente(cliente);
        oferta.setCorretor(corretor);
        oferta.setValorOferta(new BigDecimal("250000.00"));
        oferta.setStatus("ACEITA");

        when(usuarios.findByEmail(corretor.getEmail()))
            .thenReturn(Optional.of(corretor));
        when(ofertas.findById(8)).thenReturn(Optional.of(oferta));
        when(contratos.existsByOfertaId(8)).thenReturn(false);
        when(contratos.save(any(ContratoModel.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

        ContratoService service = new ContratoService(
            contratos, ofertas, usuarios, emailService);
        var authentication = new UsernamePasswordAuthenticationToken(
            corretor.getEmail(),
            "token",
            List.of(new SimpleGrantedAuthority("ROLE_CORRETOR"))
        );

        service.preparar(8, authentication);

        ArgumentCaptor<ContratoModel> contratoCapturado =
            ArgumentCaptor.forClass(ContratoModel.class);
        verify(contratos).save(contratoCapturado.capture());
        String conteudo = contratoCapturado.getValue().getConteudo();
        assertTrue(conteudo.contains("Cliente Teste"));
        assertTrue(conteudo.contains("cliente@example.com"));
        assertTrue(conteudo.contains("Casa de teste"));
        assertTrue(conteudo.contains("Rua Central, 123"));
        assertTrue(conteudo.contains("R$ 250.000,00")
            || conteudo.contains("R$ 250.000,00"));
    }

    @Test
    void geraPdfComCabecalhoValido() {
        UserModel admin = new UserModel(
            1, "Admin", "admin@example.com", "senha", "ADMIN");
        UserModel cliente = new UserModel(
            2, "Cliente", "cliente@example.com", "senha", "USER");
        UserModel corretor = new UserModel(
            3, "Corretor", "corretor@example.com", "senha", "CORRETOR");
        ImovelModel imovel = new ImovelModel();
        imovel.setTitulo("Casa de teste");
        OfertaModel oferta = new OfertaModel();
        oferta.setImovel(imovel);
        oferta.setCliente(cliente);
        oferta.setCorretor(corretor);
        oferta.setValorOferta(new BigDecimal("250000.00"));
        ContratoModel contrato = new ContratoModel();
        contrato.setId(42);
        contrato.setOferta(oferta);
        contrato.setStatus("APROVADO");
        contrato.setConteudo("Contrato imobiliário de teste.");

        when(usuarios.findByEmail(admin.getEmail()))
            .thenReturn(Optional.of(admin));
        when(contratos.findById(42)).thenReturn(Optional.of(contrato));

        ContratoService service = new ContratoService(
            contratos,
            ofertas,
            usuarios,
            emailService
        );
        var authentication = new UsernamePasswordAuthenticationToken(
            admin.getEmail(),
            "token",
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        byte[] pdf = service.gerarPdf(42, authentication);

        assertTrue(
            new String(pdf, StandardCharsets.ISO_8859_1).startsWith("%PDF-")
        );
    }

    @Test
    void clientePodeBaixarPdfSomenteDepoisDeAssinar() {
        UserModel cliente = new UserModel(
            2, "Cliente", "cliente@example.com", "senha", "USER");
        ImovelModel imovel = new ImovelModel();
        imovel.setTitulo("Casa de teste");
        OfertaModel oferta = new OfertaModel();
        oferta.setImovel(imovel);
        oferta.setCliente(cliente);
        ContratoModel contrato = new ContratoModel();
        contrato.setId(42);
        contrato.setOferta(oferta);
        contrato.setStatus("ASSINADO");
        contrato.setConteudo("Minuta preenchida.");

        when(usuarios.findByEmail(cliente.getEmail()))
            .thenReturn(Optional.of(cliente));
        when(contratos.findById(42)).thenReturn(Optional.of(contrato));

        ContratoService service = new ContratoService(
            contratos, ofertas, usuarios, emailService);
        var authentication = new UsernamePasswordAuthenticationToken(
            cliente.getEmail(),
            "token",
            List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        byte[] pdf = service.gerarPdf(42, authentication);

        assertTrue(
            new String(pdf, StandardCharsets.ISO_8859_1).startsWith("%PDF-")
        );

        contrato.setStatus("APROVADO");
        assertEquals(409, assertThrows(
            ResponseStatusException.class,
            () -> service.gerarPdf(42, authentication)
        ).getStatusCode().value());
    }

    @Test
    void aposAssinaturaEnviaPdfComoAnexoDoEmail() throws Exception {
        UserModel cliente = new UserModel(
            2, "Cliente", "cliente@example.com", "senha", "USER");
        ImovelModel imovel = new ImovelModel();
        imovel.setTitulo("Casa de teste");
        OfertaModel oferta = new OfertaModel();
        oferta.setImovel(imovel);
        oferta.setCliente(cliente);
        oferta.setValorOferta(new BigDecimal("250000.00"));
        ContratoModel contrato = new ContratoModel();
        contrato.setId(42);
        contrato.setOferta(oferta);
        contrato.setStatus("APROVADO");
        contrato.setConteudo("Minuta preenchida.");

        when(usuarios.findByEmail(cliente.getEmail()))
            .thenReturn(Optional.of(cliente));
        when(contratos.findById(42)).thenReturn(Optional.of(contrato));
        when(contratos.save(contrato)).thenReturn(contrato);

        ContratoService service = new ContratoService(
            contratos, ofertas, usuarios, emailService);
        var authentication = new UsernamePasswordAuthenticationToken(
            cliente.getEmail(),
            "token",
            List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        TransactionSynchronizationManager.initSynchronization();

        try {
            service.assinar(42, "Cliente", authentication);
            TransactionSynchronizationManager.getSynchronizations()
                .forEach(sincronizacao -> sincronizacao.afterCommit());

            ArgumentCaptor<byte[]> anexo = ArgumentCaptor.forClass(byte[].class);
            verify(emailService).enviarEmailComAnexo(
                org.mockito.ArgumentMatchers.eq(cliente.getEmail()),
                org.mockito.ArgumentMatchers.eq(
                    "Confirmação de assinatura do contrato #42"),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.eq(
                    "contrato-42-assinado.pdf"),
                anexo.capture()
            );
            assertTrue(
                new String(anexo.getValue(), StandardCharsets.ISO_8859_1)
                    .startsWith("%PDF-")
            );
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
