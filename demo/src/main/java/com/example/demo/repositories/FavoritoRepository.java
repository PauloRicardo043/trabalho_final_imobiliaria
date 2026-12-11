
package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.FavoritoModel;

public interface FavoritoRepository
        extends JpaRepository<FavoritoModel, Integer> {

    List<FavoritoModel> findByClienteIdOrderByDataFavoritoDesc(
        Integer clienteId
    );

    Optional<FavoritoModel> findByClienteIdAndImovelId(
        Integer clienteId,
        Integer imovelId
    );

    boolean existsByClienteIdAndImovelId(
        Integer clienteId,
        Integer imovelId
    );

    void deleteByImovelId(Integer imovelId);
}
