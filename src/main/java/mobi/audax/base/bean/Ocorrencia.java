package mobi.audax.base.bean;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import lombok.Data;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import mobi.audax.base.enumeration.OcorrenciaEnum;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
public class Ocorrencia implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "viagem_id")
    private Viagem viagem;

    private OcorrenciaEnum ocorrenciaEnum;
    @Column(columnDefinition = "TEXT")
    private String acontecimento;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private Date acontecidoAt;

}
