
package com.example.demo.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.models.OfertaModel;

public record OfertaResponseDTO(
    Integer id,
    Integer imovelId,
    String tituloImovel,
    Integer clienteId,
    String nomeCliente,
    Integer corretorId,
    String nomeCorretor,
    BigDecimal valorOferta,
    String tipoOferta,
    String status,
    LocalDateTime dataOferta,
    String observacao
) {

    public static OfertaResponseDTO fromModel(OfertaModel oferta) {

        return new OfertaResponseDTO(
            oferta.getId(),
            oferta.getImovel().getId(),
            oferta.getImovel().getTitulo(),
            oferta.getCliente().getId(),
            oferta.getCliente().getNome(),
            oferta.getCorretor() != null
                ? oferta.getCorretor().getId()
                : null,
            oferta.getCorretor() != null
                ? oferta.getCorretor().getNome()
                : null,
            oferta.getValorOferta(),
            oferta.getTipoOferta(),
            oferta.getStatus(),
            oferta.getDataOferta(),
            oferta.getObservacao()
        );
    }
}
