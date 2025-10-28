/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bean;

import java.io.Serializable;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import lombok.Data;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import mobi.audax.base.enumeration.EstadoUfEnum;

/**
 *
 * @author links
 */
@Data
@Entity
@DynamicInsert
@DynamicUpdate
public class Endereco implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cep;
    private String rua;
    private Long numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private EstadoUfEnum estadoUfEnum;

}
