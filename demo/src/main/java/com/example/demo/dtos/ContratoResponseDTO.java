
package com.example.demo.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.models.ContratoModel;

public record ContratoResponseDTO(
    Integer id,
    Integer ofertaId,
    Integer imovelId,
    String tituloImovel,
    String nomeCliente,
    String nomeCorretor,
    BigDecimal valorOferta,
    String conteudo,
    String status,
    LocalDateTime dataCriacao,
    LocalDateTime dataAprovacao,
    LocalDateTime dataAssinatura,
    String assinaturaCliente
) {
    public static ContratoResponseDTO fromModel(ContratoModel c) {
        var oferta = c.getOferta();

        return new ContratoResponseDTO(
            c.getId(),
            oferta.getId(),
            oferta.getImovel().getId(),
            oferta.getImovel().getTitulo(),
            oferta.getCliente().getNome(),
            oferta.getCorretor() != null
                ? oferta.getCorretor().getNome() : null,
            oferta.getValorOferta(),
            c.getConteudo(),
            c.getStatus(),
            c.getDataCriacao(),
            c.getDataAprovacao(),
            c.getDataAssinatura(),
            c.getAssinaturaCliente()
        );
    }
}
