
package com.example.demo.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.models.ContratoModel;
import com.example.demo.models.ImovelModel;
import com.example.demo.models.OfertaModel;
import com.example.demo.models.UserModel;
import com.example.demo.repositories.ContratoRepository;
import com.example.demo.repositories.OfertaRepository;
import com.example.demo.repositories.UserRepository;

@Service
public class ContratoService {

    private final ContratoRepository contratos;
    private final OfertaRepository ofertas;
    private final UserRepository usuarios;
    private final EmailService emailService;

    public ContratoService(
            ContratoRepository contratos,
            OfertaRepository ofertas,
            UserRepository usuarios,
            EmailService emailService) {

        this.contratos = contratos;
        this.ofertas = ofertas;
        this.usuarios = usuarios;
        this.emailService = emailService;
    }

    private UserModel usuarioAutenticado(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Login necessário.");
        }

        return usuarios.findByEmail(auth.getName())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuário não encontrado."));
    }

    private UserModel usuario(Authentication auth, String perfil) {
        UserModel u = usuarioAutenticado(auth);

        if (!perfil.equalsIgnoreCase(u.getTipo())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Acesso negado.");
        }

        return u;
    }

    private ContratoModel buscar(Integer id) {
        return contratos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Contrato não encontrado."));
    }

    // CORRETOR: prepara contrato de uma oferta aceita.
    @Transactional
    public ContratoModel preparar(
            Integer ofertaId,
            Authentication auth) {

        UserModel corretor = usuario(auth, "CORRETOR");

        OfertaModel oferta = ofertas.findById(ofertaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Oferta não encontrada."));

        if (!"ACEITA".equals(oferta.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A oferta precisa estar aceita.");
        }

        if (oferta.getCorretor() == null ||
            !corretor.getId().equals(oferta.getCorretor().getId())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Esta oferta pertence a outro corretor.");
        }

        if (contratos.existsByOfertaId(ofertaId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Já existe contrato para esta oferta.");
        }

        ContratoModel contrato = new ContratoModel();
        contrato.setOferta(oferta);
        contrato.setConteudo(montarConteudoPadrao(oferta));
        contrato.setStatus("AGUARDANDO_APROVACAO");

        return contratos.save(contrato);
    }

    private String montarConteudoPadrao(OfertaModel oferta) {
        ImovelModel imovel = oferta.getImovel();
        UserModel cliente = oferta.getCliente();
        Locale localidade = Locale.forLanguageTag("pt-BR");
        NumberFormat moeda = NumberFormat.getCurrencyInstance(localidade);
        DateTimeFormatter data = DateTimeFormatter.ofPattern(
            "dd/MM/yyyy 'às' HH:mm", localidade);

        String endereco = String.join(", ",
            List.of(
                valorOuNaoInformado(imovel.getEndereco()),
                imovel.getNumero() == null ? "" : imovel.getNumero().trim(),
                imovel.getComplemento() == null
                    ? "" : imovel.getComplemento().trim(),
                imovel.getBairro() == null
                    ? "" : valorOuNaoInformado(imovel.getBairro().getNome()),
                imovel.getBairro() == null
                    ? "" : valorOuNaoInformado(imovel.getBairro().getCidade()),
                imovel.getBairro() == null
                    ? "" : valorOuNaoInformado(imovel.getBairro().getEstado()),
                imovel.getCep() == null ? "" : "CEP " + imovel.getCep().trim()
            ).stream().filter(parte -> !parte.isBlank()).toList());
        String tipoImovel = imovel.getTipoImovel() == null
            ? "Imóvel" : valorOuNaoInformado(imovel.getTipoImovel().getNome());
        String finalidade = valorOuNaoInformado(imovel.getFinalidade());
        String nomeCliente = valorOuNaoInformado(cliente.getNome());
        String emailCliente = valorOuNaoInformado(cliente.getEmail());

        return """
            MINUTA DE CONTRATO DE NEGOCIAÇÃO IMOBILIÁRIA

            1. PARTES
            CLIENTE/PROPONENTE: %s, e-mail %s.
            CORRETOR RESPONSÁVEL: %s.

            2. IMÓVEL
            %s: %s.
            Endereço: %s.
            Finalidade cadastrada: %s.

            3. VALOR E CONDIÇÕES
            Valor negociado na oferta aceita #%d: %s.
            A forma de pagamento e demais condições comerciais deverão
            corresponder ao que foi acordado entre as partes e formalizado
            no instrumento definitivo.

            4. DECLARAÇÕES
            As partes declaram que os dados acima identificam a negociação
            e o imóvel objeto desta minuta. A conclusão da operação depende
            da conferência dos documentos, da definição das condições
            complementares aplicáveis e da assinatura das partes.

            5. ASSINATURAS
            Esta minuta será submetida à aprovação da imobiliária e,
            após aprovada, poderá ser assinada eletronicamente pelo cliente.
            A confirmação eletrônica de assinatura e sua data serão
            registradas neste documento.

            Local e data da preparação: %s.
            """.formatted(
                nomeCliente,
                emailCliente,
                oferta.getCorretor() == null
                    ? "Não informado"
                    : valorOuNaoInformado(oferta.getCorretor().getNome()),
                tipoImovel,
                valorOuNaoInformado(imovel.getTitulo()),
                endereco.isBlank() ? "Não informado" : endereco,
                finalidade,
                oferta.getId(),
                moeda.format(oferta.getValorOferta()),
                LocalDateTime.now().format(data)
            );
    }

    private String valorOuNaoInformado(String valor) {
        return valor == null || valor.isBlank()
            ? "Não informado" : valor.trim();
    }

    // ADMIN: aprova contrato preparado.
    @Transactional
    public ContratoModel aprovar(Integer id, Authentication auth) {
        UserModel admin = usuario(auth, "ADMIN");
        ContratoModel contrato = buscar(id);

        if (!"AGUARDANDO_APROVACAO".equals(contrato.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Contrato não está aguardando aprovação.");
        }

        contrato.setStatus("APROVADO");
        contrato.setAdministrador(admin);
        contrato.setDataAprovacao(LocalDateTime.now());

        ContratoModel salvo = contratos.save(contrato);
        agendarNotificacaoCliente(salvo, true);
        return salvo;
    }

    // ADMIN: rejeita contrato.
    @Transactional
    public ContratoModel rejeitar(Integer id, Authentication auth) {
        UserModel admin = usuario(auth, "ADMIN");
        ContratoModel contrato = buscar(id);

        if (!"AGUARDANDO_APROVACAO".equals(contrato.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Contrato não está aguardando aprovação.");
        }

        contrato.setStatus("REJEITADO");
        contrato.setAdministrador(admin);

        ContratoModel salvo = contratos.save(contrato);
        agendarNotificacaoCliente(salvo, false);
        return salvo;
    }

    // ADMIN: cancela contrato desistido e libera o imóvel.
    @Transactional
    public ContratoModel cancelar(Integer id, Authentication auth) {
        usuario(auth, "ADMIN");
        ContratoModel contrato = buscar(id);

        if (List.of("ASSINADO", "CANCELADO", "REJEITADO")
                .contains(contrato.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este contrato não pode ser cancelado.");
        }

        contrato.setStatus("CANCELADO");
        ContratoModel contratoSalvo = contratos.save(contrato);

        OfertaModel ofertaAceita = contratoSalvo.getOferta();
        ImovelModel imovel = ofertaAceita.getImovel();
        imovel.setStatus("DISPONIVEL");

        if ("ACEITA".equals(ofertaAceita.getStatus())) {
            ofertaAceita.setStatus("RECUSADA");
            ofertas.save(ofertaAceita);
        }

        for (OfertaModel outra :
                ofertas.findByImovelIdOrderByDataOfertaDesc(imovel.getId())) {
            if ("EM_ESPERA".equals(outra.getStatus())) {
                outra.setStatus("PENDENTE");
                ofertas.save(outra);
            }
        }

        return contratoSalvo;
    }

    @Transactional(readOnly = true)
    public byte[] gerarPdf(Integer id, Authentication auth) {
        ContratoModel contrato = buscar(id);
        UserModel solicitante = usuarioAutenticado(auth);

        if ("USER".equalsIgnoreCase(solicitante.getTipo())) {
            if (!solicitante.getId().equals(
                    contrato.getOferta().getCliente().getId())) {
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este contrato não pertence a você.");
            }

            if (!"ASSINADO".equals(contrato.getStatus())) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O PDF fica disponível após a assinatura.");
            }
        } else if (!"ADMIN".equalsIgnoreCase(solicitante.getTipo())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Acesso negado.");
        }

        return gerarPdfDocumento(contrato);
    }

    private byte[] gerarPdfDocumento(ContratoModel contrato) {
        List<String> linhas = new ArrayList<>();
        linhas.add("Contrato imobiliário #" + contrato.getId());
        linhas.add("Imóvel: " + contrato.getOferta().getImovel().getTitulo());
        linhas.add("Cliente: " + contrato.getOferta().getCliente().getNome());
        linhas.add("Corretor: "
                + (contrato.getOferta().getCorretor() == null
                    ? "Não informado"
                    : contrato.getOferta().getCorretor().getNome()));
        linhas.add("Valor: " + contrato.getOferta().getValorOferta());
        linhas.add("Situação: " + contrato.getStatus());
        linhas.add("Criado em: " + contrato.getDataCriacao());
        if (contrato.getDataAprovacao() != null) {
            linhas.add("Aprovado em: " + contrato.getDataAprovacao());
        }
        if (contrato.getDataAssinatura() != null) {
            linhas.add("Assinado em: " + contrato.getDataAssinatura());
            linhas.add("Assinatura do cliente: "
                    + contrato.getAssinaturaCliente());
        }
        linhas.add("");
        linhas.add("Conteúdo do contrato:");
        linhas.addAll(quebrarLinhas(contrato.getConteudo(), 88));

        try (PDDocument documento = new PDDocument();
                ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            PDType1Font fonte = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA);
            PDType1Font fonteNegrito = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD);
            PDPage pagina = new PDPage(PDRectangle.A4);
            documento.addPage(pagina);

            PDPageContentStream conteudo =
                    new PDPageContentStream(documento, pagina);
            float posicaoY = pagina.getMediaBox().getHeight() - 50;

            try {
                for (int indice = 0; indice < linhas.size(); indice++) {
                    if (posicaoY < 50) {
                        conteudo.close();
                        pagina = new PDPage(PDRectangle.A4);
                        documento.addPage(pagina);
                        conteudo = new PDPageContentStream(documento, pagina);
                        posicaoY = pagina.getMediaBox().getHeight() - 50;
                    }

                    conteudo.beginText();
                    conteudo.setFont(
                            indice == 0 ? fonteNegrito : fonte,
                            indice == 0 ? 16 : 11);
                    conteudo.newLineAtOffset(50, posicaoY);
                    conteudo.showText(
                            linhas.get(indice).replaceAll("[^\\x20-\\xFF]", "?"));
                    conteudo.endText();
                    posicaoY -= indice == 0 ? 26 : 17;
                }
            } finally {
                conteudo.close();
            }

            documento.save(saida);
            return saida.toByteArray();
        } catch (IOException e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Não foi possível gerar o PDF do contrato.",
                e
            );
        }
    }

    private List<String> quebrarLinhas(String texto, int limite) {
        List<String> linhas = new ArrayList<>();

        for (String paragrafo : texto.split("\\R", -1)) {
            if (paragrafo.isBlank()) {
                linhas.add("");
                continue;
            }

            StringBuilder linha = new StringBuilder();
            for (String palavra : paragrafo.trim().split("\\s+")) {
                if (linha.length() > 0
                        && linha.length() + palavra.length() + 1 > limite) {
                    linhas.add(linha.toString());
                    linha.setLength(0);
                }

                if (palavra.length() > limite) {
                    if (linha.length() > 0) {
                        linhas.add(linha.toString());
                        linha.setLength(0);
                    }
                    for (int inicio = 0; inicio < palavra.length();
                            inicio += limite) {
                        linhas.add(palavra.substring(
                            inicio,
                            Math.min(inicio + limite, palavra.length())
                        ));
                    }
                } else {
                    if (linha.length() > 0) {
                        linha.append(' ');
                    }
                    linha.append(palavra);
                }
            }

            if (linha.length() > 0) {
                linhas.add(linha.toString());
            }
        }

        return linhas;
    }

    private void agendarNotificacaoCliente(
            ContratoModel contrato,
            boolean aprovado) {

        String email = contrato.getOferta().getCliente().getEmail();
        String nome = contrato.getOferta().getCliente().getNome();
        Integer contratoId = contrato.getId();
        String tituloImovel = contrato.getOferta().getImovel().getTitulo();
        String assunto = aprovado
                ? "Contrato aprovado para assinatura #" + contratoId
                : "Atualização do contrato #" + contratoId;
        String mensagem = aprovado
                ? "Olá, " + nome + "! O contrato do imóvel \""
                    + tituloImovel
                    + "\" foi aprovado. Acesse a Área do Cliente para "
                    + "consultá-lo e realizar a assinatura."
                : "Olá, " + nome + ". O contrato do imóvel \""
                    + tituloImovel
                    + "\" não foi aprovado. Entre em contato com a "
                    + "imobiliária para mais informações.";

        Runnable enviar = () -> {
            if (email == null || email.isBlank()) {
                System.err.println(
                    "Contrato #" + contratoId
                    + ": cliente sem e-mail cadastrado."
                );
                return;
            }

            try {
                emailService.enviarEmailTexto(email, assunto, mensagem);
            } catch (RuntimeException e) {
                System.err.println(
                    "Contrato #" + contratoId
                    + ": falha ao notificar o cliente: " + e.getMessage()
                );
            }
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        enviar.run();
                    }
                }
            );
        } else {
            enviar.run();
        }
    }

    // CLIENTE: assina seu próprio contrato aprovado.
    @Transactional
    public ContratoModel assinar(
            Integer id,
            String assinatura,
            Authentication auth) {

        UserModel cliente = usuario(auth, "USER");
        ContratoModel contrato = buscar(id);

        if (!cliente.getId().equals(
                contrato.getOferta().getCliente().getId())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Este contrato não pertence a você.");
        }

        if (!"APROVADO".equals(contrato.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O contrato precisa estar aprovado.");
        }

        if (assinatura == null || assinatura.isBlank()
                || assinatura.length() > 255) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Informe uma assinatura válida (até 255 caracteres).");
        }

        contrato.setAssinaturaCliente(assinatura.trim());
        contrato.setDataAssinatura(LocalDateTime.now());
        contrato.setStatus("ASSINADO");

        OfertaModel oferta = contrato.getOferta();
        ImovelModel imovel = oferta.getImovel();
        String tipoOferta = oferta.getTipoOferta();
        if (tipoOferta == null) {
            tipoOferta = "ALUGUEL".equalsIgnoreCase(imovel.getFinalidade())
                    ? "ALUGUEL"
                    : "VENDA";
        }
        imovel.setStatus(
                "ALUGUEL".equalsIgnoreCase(tipoOferta)
                        ? "ALUGADO"
                        : "VENDIDO");

        for (OfertaModel outra : ofertas
                .findByImovelIdOrderByDataOfertaDesc(imovel.getId())) {
            if (!outra.getId().equals(oferta.getId())
                    && List.of("PENDENTE", "EM_ESPERA")
                            .contains(outra.getStatus())) {
                outra.setStatus("RECUSADA");
                ofertas.save(outra);
            }
        }

        ContratoModel contratoSalvo = contratos.save(contrato);

        // Captura os dados necessários antes de encerrar a transação.
        final Integer contratoId = contratoSalvo.getId();
        final String emailCliente = cliente.getEmail();
        final String nomeCliente = cliente.getNome();
        final String nomeImovel =
                contratoSalvo.getOferta().getImovel().getTitulo();
        final String assinaturaCliente =
                contratoSalvo.getAssinaturaCliente();
        final LocalDateTime dataAssinatura =
                contratoSalvo.getDataAssinatura();
        final byte[] pdfAssinado = gerarPdfDocumento(contratoSalvo);

        // Envia a notificação somente depois do commit no banco.
        if (TransactionSynchronizationManager
                .isSynchronizationActive()) {

            TransactionSynchronizationManager
                .registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {
                            enviarConfirmacaoAssinatura(
                                contratoId,
                                emailCliente,
                                nomeCliente,
                                nomeImovel,
                                assinaturaCliente,
                                dataAssinatura,
                                pdfAssinado
                            );
                        }
                    }
                );
        } else {
            enviarConfirmacaoAssinatura(
                contratoId,
                emailCliente,
                nomeCliente,
                nomeImovel,
                assinaturaCliente,
                dataAssinatura,
                pdfAssinado
            );
        }

        return contratoSalvo;
    }

    // NOTIFICAÇÃO AUTOMÁTICA APÓS A ASSINATURA.
    private void enviarConfirmacaoAssinatura(
            Integer contratoId,
            String emailCliente,
            String nomeCliente,
            String nomeImovel,
            String assinaturaCliente,
            LocalDateTime dataAssinatura,
            byte[] pdfAssinado) {

        if (emailCliente == null || emailCliente.isBlank()) {
            System.err.println(
                "Contrato #" + contratoId +
                ": cliente sem e-mail cadastrado."
            );
            return;
        }

        DateTimeFormatter formato = DateTimeFormatter.ofPattern(
            "dd/MM/yyyy 'às' HH:mm",
            Locale.forLanguageTag("pt-BR")
        );

        String dataFormatada = dataAssinatura.format(formato);

        String assunto =
            "Confirmação de assinatura do contrato #" + contratoId;

        String corpo =
            "Olá, " + nomeCliente + "!\n\n" +
            "Confirmamos que seu contrato imobiliário foi " +
            "assinado com sucesso.\n\n" +
            "DADOS DO CONTRATO\n" +
            "Contrato: #" + contratoId + "\n" +
            "Imóvel: " + nomeImovel + "\n" +
            "Assinatura: " + assinaturaCliente + "\n" +
            "Data: " + dataFormatada + "\n" +
            "Situação: ASSINADO\n\n" +
            "O PDF do contrato assinado está anexado a este e-mail. " +
            "Você também pode consultá-lo na Área do Cliente.\n\n" +
            "Atenciosamente,\n" +
            "Equipe da Imobiliária";

        try {
            emailService.enviarEmailComAnexo(
                emailCliente,
                assunto,
                corpo,
                "contrato-" + contratoId + "-assinado.pdf",
                pdfAssinado
            );

            System.out.println(
                "E-mail de confirmação enviado para " +
                emailCliente + " - Contrato #" + contratoId
            );

        } catch (Exception e) {
            // A assinatura já foi confirmada no banco.
            // Uma falha de SMTP não desfaz o contrato.
            System.err.println(
                "Contrato #" + contratoId +
                " assinado, mas não foi possível enviar " +
                "o e-mail de confirmação: " + e.getMessage()
            );
        }
    }

    @Transactional(readOnly = true)
    public List<ContratoModel> meusContratos(Authentication auth) {
        UserModel cliente = usuario(auth, "USER");
        return contratos.findByOfertaClienteIdOrderByDataCriacaoDesc(
            cliente.getId());
    }

    @Transactional(readOnly = true)
    public List<ContratoModel> contratosCorretor(Authentication auth) {
        UserModel corretor = usuario(auth, "CORRETOR");
        return contratos.findByOfertaCorretorIdOrderByDataCriacaoDesc(
            corretor.getId());
    }

    @Transactional(readOnly = true)
    public List<ContratoModel> contratosAdmin(Authentication auth) {
        usuario(auth, "ADMIN");
        return contratos.findAllByOrderByDataCriacaoDesc();
    }
}
