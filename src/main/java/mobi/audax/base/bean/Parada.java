package mobi.audax.base.bean;

import lombok.*;
import mobi.audax.base.type.PointTypeConverter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.locationtech.jts.geom.Point;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "parada")
public class Parada implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    @Convert(converter = PointTypeConverter.class)
    @Column(columnDefinition = "POINT", name = "geoposicao")
    private Point geoPosicao;
    @Column(columnDefinition = "BOOLEAN NOT NULL DEFAULT FALSE")
    private boolean deleted;
    @Transient
    private Double latitude;
    @Transient
    private Double longitude;

}
