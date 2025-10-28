package mobi.audax.base.dto.pagbank;

import java.io.Serializable;

import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AmountDto implements Serializable {

    private Integer value;
    private String currency;

}
