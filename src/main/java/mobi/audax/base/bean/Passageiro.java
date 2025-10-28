package mobi.audax.base.bean;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import lombok.Data;

@Getter
@Setter
@Table(name = "passageiro", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"email"})})
@Entity
@DynamicInsert
@DynamicUpdate
public class Passageiro implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    private Pessoa pessoa;
    @OneToMany(fetch = FetchType.EAGER, mappedBy = "passageiro", cascade = CascadeType.ALL)
    private List<Cartao> cartoes;
    @Column(length = 100)
    private String email;
    @Column
    private String complemento;
    @Column(length = 50)
    private String cidade;
    @Column(length = 200)
    private String senha;
    @Column(length = 200)
    private String fileFotoPerfil;
    @Temporal(TemporalType.TIMESTAMP)
    private Date ultimoAcesso;
    @Column(length = 32)
    private String hash;
    @Column(columnDefinition = "text")
    private String pushId;
    @Column(length = 100)
    private String fireBaseId;

    @Column(length = 200)
    private String idCustomer;
    @Transient
    private String token;

}
