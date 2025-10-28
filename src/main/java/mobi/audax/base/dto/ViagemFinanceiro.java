/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import javax.xml.bind.annotation.XmlTransient;
import lombok.Data;
import mobi.audax.base.bean.Passagem;

/**
 *
 * @author links
 */
@Data
public class ViagemFinanceiro {

    private int passagens;
    private BigDecimal valor;
    private BigDecimal estorno;
    private List<Passagem> passagems;
 
    @XmlTransient
    public BigDecimal getValor() {
        if (valor != null) {
            return valor.setScale(2, RoundingMode.HALF_EVEN);
        } else {
            return BigDecimal.ZERO;
        }
    }

    @XmlTransient
    public BigDecimal getEstorno() {
        if (estorno != null) {
            return estorno.setScale(2, RoundingMode.HALF_EVEN);
        } else {
            return BigDecimal.ONE;
        }
    }

}
