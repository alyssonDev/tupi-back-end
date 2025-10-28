package mobi.audax.base.dto.dashboard;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pagamentos implements Serializable {

    private int motoristas;
    private int passagens;
    private int viagens;
    private BigDecimal valores;
    private List<GanhoMotorista> ganhosMotoristas;

    public BigDecimal getValores() {
        if (valores != null) {
            return valores.setScale(2, RoundingMode.HALF_EVEN);
        }
        return BigDecimal.ZERO;
    }
}
