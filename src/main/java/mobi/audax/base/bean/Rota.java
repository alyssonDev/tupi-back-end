package mobi.audax.base.bean;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.locationtech.jts.geom.Point;

import javax.persistence.*;
import javax.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.List;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "rota")
public class Rota implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 100)
    private String nome;
    private String inicio;
    private String fim;
    private int distancia;
    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private boolean deleted;

    @ManyToMany
    @JoinTable(name = "rota_parada",
            joinColumns = {
                    @JoinColumn(name = "rota_id", nullable = false, referencedColumnName = "id")},
            inverseJoinColumns = {
                    @JoinColumn(name = "parada_id", nullable = false, referencedColumnName = "id")}
    )
    private List<Parada> paradas;

    @Transient
    private Point geoInicio;
    @Transient
    private Point geoFim;

    @XmlTransient
    public String getDistanciaFormat() {
        if (distancia > 1000) {
            return new DecimalFormat("0.00 'km'").format(distancia / 1000.0);
        } else {
            return distancia + " m";
        }
    }

    public Rota() {
    }

    public Rota(Long id) {
        this.id = id;
    }

}
