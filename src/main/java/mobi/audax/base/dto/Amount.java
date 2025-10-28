package mobi.audax.base.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Amount {

    private int value;
    private String currency;

}
