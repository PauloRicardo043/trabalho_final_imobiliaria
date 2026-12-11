package com.example.demo.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import com.example.demo.models.FotoImovelModel;

public interface FotoImovelRepository extends JpaRepository<FotoImovelModel, Integer> {
    List<FotoImovelModel> findByImovel_Id(Integer imovelId);

    void deleteByImovel_Id(Integer imovelId);
}
