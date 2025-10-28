/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.bean;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import lombok.Data;
import mobi.audax.base.enumeration.TipoContaEnum;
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
public class ContaBancaria implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Banco banco;
    private int agencia;
    @Column(length = 1, nullable = false)
    private String digitoAgencia;
    private int conta;
    @Column(length = 1, nullable = false)
    private String digitoConta;
    private TipoContaEnum tipoConta;
    @Column(length = 100, nullable = false)
    private String titular;
    private long cpf;

    public String getCpfFormat() {
        return Util.format("###.###.###-##", Util.zeroFill(cpf, 11));
    }

    public void setCpfFormat(String text) {
        this.cpf = Util.toLong(text);
    }

}
