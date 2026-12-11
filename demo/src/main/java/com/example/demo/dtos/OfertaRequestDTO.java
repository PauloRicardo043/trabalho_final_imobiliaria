
package com.example.demo.dtos;

import java.math.BigDecimal;

public record OfertaRequestDTO(
    Integer imovelId,
    BigDecimal valorOferta,
    String observacao,
    String tipoOferta
) {
}
