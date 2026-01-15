package mobi.audax.base.bean;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.api.asaas.model.cobranca.TipoCobrancaEnum;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import javax.xml.bind.annotation.XmlTransient;
import java.io.Serializable;

@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
public class Cartao implements Serializable {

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
    @Column(name = "tipo_cartao")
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
