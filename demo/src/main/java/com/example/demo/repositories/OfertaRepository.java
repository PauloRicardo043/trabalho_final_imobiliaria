
package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.OfertaModel;

@Repository
public interface OfertaRepository extends JpaRepository<OfertaModel, Integer> {

    // Ofertas enviadas por determinado cliente
    List<OfertaModel> findByClienteIdOrderByDataOfertaDesc(Integer clienteId);

    // Ofertas de determinado imóvel
    List<OfertaModel> findByImovelIdOrderByDataOfertaDesc(Integer imovelId);

    // Ofertas conforme a situação
    List<OfertaModel> findByStatusOrderByDataOfertaDesc(String status);

    // Ofertas atribuídas a determinado corretor
    List<OfertaModel> findByCorretorIdOrderByDataOfertaDesc(Integer corretorId);

    // Todas as ofertas, começando pelas mais recentes
    List<OfertaModel> findAllByOrderByDataOfertaDesc();
    List<OfertaModel> findByCorretorIdAndStatusOrderByDataOfertaDesc(
    Integer corretorId,
    String status
);

    boolean existsByClienteIdAndImovelIdAndStatus(
            Integer clienteId, Integer imovelId, String status);

    List<OfertaModel> findByImovelIdAndStatus(
            Integer imovelId, String status);

    void deleteByImovelId(Integer imovelId);
}
