package mobi.audax.base.bean;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import lombok.Data;

import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.enumeration.TipoPagamentoEnum;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
public class Passagem implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double valor;
    private String idCobranca;
    private String comprovante;
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataPagamento;
    @Column(insertable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataEstorno;
    private double estorno;
    @Column(insertable = false)
    private String comprovanteEstorno;
    private Boolean pago;
    private TipoPagamentoEnum tipoPagamento;

}
