/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bean;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 *
 * @author links
 */
@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
public class Motorista implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Pessoa pessoa;
    @OneToOne
    private Veiculo veiculo;
    @OneToOne
    private Endereco endereco;
    @OneToOne
    private ContaBancaria contaBancaria;

    @Column(columnDefinition = "text")
    private String pushId;
    @Column(length = 100)
    private String email;
    @Column(length = 100)
    private String senha;
    private String cnpj;
    @Temporal(TemporalType.TIMESTAMP)
    private Date ultimoAcesso;
    @Column(length = 32)
    private String hash;
    @Column(updatable = false, nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCadastro;
    private boolean pendente;
    @Column(insertable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateAceito;

    @Column(length = 200, updatable = false)
    private String antecedentesCriminais;

    @OneToMany
    private List<Documento> documento;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "motorista_rota",
            joinColumns = {
                @JoinColumn(name = "motorista_id", nullable = false, referencedColumnName = "id")},
            inverseJoinColumns = {
                @JoinColumn(name = "rota_id", nullable = false, referencedColumnName = "id")
            })
    private Set<Rota> rotas;

    @Transient
    private int diasTotais;
    @Transient
    private int qtdViagens;
    @Transient
    private String token;

    public void addDocumento(Documento entity) {
        if (entity != null) {
            if (this.documento == null) {
                this.documento = new ArrayList<>();
            }
            this.documento.add(entity);
        }
    }

}
