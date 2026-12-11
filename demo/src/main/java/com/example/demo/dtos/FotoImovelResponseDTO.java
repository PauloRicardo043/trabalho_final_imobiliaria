package com.example.demo.dtos;

import com.example.demo.models.FotoImovelModel;

public record FotoImovelResponseDTO(
    Integer id,
    String nomeArquivo,
    Boolean capa,
    Integer ordem
) {
    public static FotoImovelResponseDTO fromModel(FotoImovelModel foto) {
        return new FotoImovelResponseDTO(
            foto.getId(),
            foto.getNomeArquivo(),
            foto.getCapa(),
            foto.getOrdem()
        );
    }
}
