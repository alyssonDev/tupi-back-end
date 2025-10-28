package mobi.audax.base.dto.pagbank;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SummaryDto implements Serializable {

    private int total;
    private int paid; //valor pago
    private int refunded; //valor devolvido

}