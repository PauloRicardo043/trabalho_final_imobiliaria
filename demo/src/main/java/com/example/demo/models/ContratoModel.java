
package com.example.demo.models;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "contratos",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"oferta_id"}
    )
)
@Getter
@Setter
public class ContratoModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Cada contrato pertence a uma oferta aceita.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oferta_id", nullable = false)
    private OfertaModel oferta;

    // Texto preparado pelo corretor.
    @Column(name = "conteudo", columnDefinition = "TEXT", nullable = false)
    private String conteudo;

    // AGUARDANDO_APROVACAO, APROVADO, REJEITADO, ASSINADO
    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_aprovacao")
    private LocalDateTime dataAprovacao;

    @Column(name = "data_assinatura")
    private LocalDateTime dataAssinatura;

    // Administrador responsável pela aprovação.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrador_id")
    private UserModel administrador;

    // Identificação da assinatura eletrônica simples.
    @Column(name = "assinatura_cliente", length = 255)
    private String assinaturaCliente;

    @PrePersist
    public void antesDeSalvar() {

        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }

        if (status == null) {
            status = "AGUARDANDO_APROVACAO";
        }
    }
}
