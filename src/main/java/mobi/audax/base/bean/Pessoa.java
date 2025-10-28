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
import mobi.audax.base.util.Util;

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
public class Pessoa implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    private Documento fotoPerfil;
    @Column(length = 100)
    private String nome;
    private long cpf;
    @Column(length = 20)
    private String rg;
    @Column(length = 14) // (81)99954-3546
    private String celular;
    private int cep;

    public String getCpfFormat() {
        return Util.format("###.###.###-##", Util.zeroFill(cpf, 11));
    }

    public void setCpfFormat(String text) {
        this.cpf = Util.toLong(text);
    }

    public String getCepFormat() {
        return Util.format("#####-###", Util.zeroFill(cep, 8));
    }

    public void setCepFormat(String text) {
        this.cep = Util.toInteger(text);
    }

}
