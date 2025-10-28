package mobi.audax.base.dto.dashboard;

import lombok.*;
import mobi.audax.base.bean.Motorista;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GanhoMotorista implements Serializable {

    private Motorista motorista;
    private BigDecimal ganhos;

    public BigDecimal getGanhos() {
        if (ganhos != null) {
            return ganhos.setScale(2, RoundingMode.HALF_EVEN);
        }
        return BigDecimal.ZERO;
    }
}
