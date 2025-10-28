package mobi.audax.base.bean;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigInteger;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import mobi.audax.base.api.asaas.model.cobranca.TipoCobrancaEnum;

@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
public class Cartao implements Serializable {

	@Serial
    private static final long serialVersionUID = 4847989379024230290L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Passageiro passageiro;

    @Column
    private String creditCardNumber; 
    @Column
    private String creditCardBrand;
    @Column
    @JsonIgnore
    private String creditCardToken;
    @Column
    private Boolean defaultPayment;
    
    @Column
    private Integer cvv;
    
    @Column
    private String holder;

    @Enumerated(EnumType.ORDINAL)
    @Column(name =  "tipo_cartao")
    private TipoCobrancaEnum tipoCartao;
    
    @JsonIgnore
    private String mesExpiracao;
    @JsonIgnore
    private Integer anoExpiracao;

    @XmlTransient
    public Passageiro getPassageiro() {
        return passageiro;
    }

}
