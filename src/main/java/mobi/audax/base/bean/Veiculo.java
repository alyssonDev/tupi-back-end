/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bean;

import java.io.Serializable;
import javax.persistence.Column;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import lombok.Data;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

/**
 *
 * @author links
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
public class Veiculo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Documento fileFotoVeiculo;

    private String modelo;
    // int(4)
    private int ano;
    // int(3)
    private int numeroAssentos;
    private String placa;
    private String marca;
    private boolean aceitaPet;
    private boolean carroVip;
    private boolean malaGrande;
    private boolean viagem;

    @Column(columnDefinition = "text")
    private String adicionais;

}
