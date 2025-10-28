package mobi.audax.base.bean;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.enumeration.TipoPagamentoEnum;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import mobi.audax.base.enumeration.MotivoNaoEmbarqueEnum;

@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "passageiro_viagem")
public class PassageiroViagem implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Passageiro passageiro;

    @ManyToOne
    private ViagemParada paradaEmbarque;

    @ManyToOne
    private ViagemParada paradaDesembarque;

    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT true", name = "paramim")
    private boolean paraMim;

    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT false", name = "embarcou")
    private boolean embarcou;

    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT false", name = "desembarcou")
    private boolean desembarcou;

    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT false", name = "cancelou")
    private boolean cancelou;

    @Column(columnDefinition = "INTEGER DEFAULT null", name = "motivonaoembarqueenum")
    private MotivoNaoEmbarqueEnum motivoNaoEmbarqueEnum;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "dateembarque")
    private Date dateEmbarque;

    private double valorPassagem;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "datedesembarque")
    private Date dateDesembarque;

    @OneToOne
    private Passagem passagem;

}
