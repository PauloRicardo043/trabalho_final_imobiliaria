
package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.ContratoModel;

@Repository
public interface ContratoRepository
        extends JpaRepository<ContratoModel, Integer> {

    // Impede criar mais de um contrato para a mesma oferta.
    boolean existsByOfertaId(Integer ofertaId);

    // Consulta o contrato vinculado a uma oferta.
    Optional<ContratoModel> findByOfertaId(Integer ofertaId);

    // Contratos conforme o status.
    List<ContratoModel> findByStatusOrderByDataCriacaoDesc(
        String status
    );

    // Contratos pertencentes a determinado cliente.
    List<ContratoModel> findByOfertaClienteIdOrderByDataCriacaoDesc(
        Integer clienteId
    );

    // Contratos preparados por determinado corretor.
    List<ContratoModel> findByOfertaCorretorIdOrderByDataCriacaoDesc(
        Integer corretorId
    );

    // Todos os contratos, dos mais recentes aos mais antigos.
    List<ContratoModel> findAllByOrderByDataCriacaoDesc();

    void deleteByOfertaImovelId(Integer imovelId);
}
