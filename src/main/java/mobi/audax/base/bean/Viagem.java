package mobi.audax.base.bean;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import lombok.*;
import mobi.audax.base.dto.ViagemFinanceiro;
import mobi.audax.base.type.PointArrayTypeConverter;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.locationtech.jts.geom.Point;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@DynamicInsert
@DynamicUpdate
public class Viagem implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Motorista motorista;
    @ManyToOne
    private Rota rota;
    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT false")
    private boolean concluido;
    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT false")
    private boolean concluidoAntesDestino;

    @Convert(converter = PointArrayTypeConverter.class)
    @Column(columnDefinition = "POINT[]", updatable = false, insertable = false)
    private Point[] geoMovimentacao;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private Date dateInicio;
    @Temporal(TemporalType.TIMESTAMP)
    @Column(insertable = false)
    private Date dateConclusao;

    @Transient
    private ViagemFinanceiro financeiro;

    public Viagem(Long id) {
        this.id = id;
    }

}
