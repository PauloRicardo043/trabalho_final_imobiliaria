
package com.example.demo.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ofertas")
@Getter
@Setter
public class OfertaModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Imóvel que recebeu a oferta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "imovel_id", nullable = false)
    @JsonIgnoreProperties({
        "hibernateLazyInitializer",
        "handler"
    })
    private ImovelModel imovel;

    // Cliente que enviou a oferta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    @JsonIgnoreProperties({
        "hibernateLazyInitializer",
        "handler",
        "senha"
    })
    private UserModel cliente;

    // Corretor responsável pela análise
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corretor_id")
    @JsonIgnoreProperties({
        "hibernateLazyInitializer",
        "handler",
        "senha"
    })
    private UserModel corretor;

    // Valor proposto pelo cliente
    @Column(name = "valor_oferta", precision = 15, scale = 2, nullable = false)
    private BigDecimal valorOferta;

    @Column(name = "tipo_oferta", length = 20)
    private String tipoOferta;

    // Situação da oferta
    @Column(nullable = false, length = 20)
    private String status;

    // Data de envio da oferta
    @Column(name = "data_oferta", nullable = false)
    private LocalDateTime dataOferta;

    // Observações opcionais
    @Column(columnDefinition = "TEXT")
    private String observacao;

    @PrePersist
    public void antesDeSalvar() {
        if (dataOferta == null) {
            dataOferta = LocalDateTime.now();
        }

        if (status == null) {
            status = "PENDENTE";
        }
    }
}
