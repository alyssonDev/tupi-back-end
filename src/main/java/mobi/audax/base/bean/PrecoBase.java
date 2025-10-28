package mobi.audax.base.bean;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import lombok.Data;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
public class PrecoBase implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double precoViagem;
    private double precoMinutoRodado;
    private double precoQuilometroRodado;
    private double taxaCancelamento;
    private double percentualCobradoCorrida;
    private int minutosCancelamento;
    @Temporal(TemporalType.TIMESTAMP)
    private Date alteracaoEm;

}
