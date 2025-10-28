package mobi.audax.base.dto.pagbank;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDto implements Serializable {

    private String reference_id;
    private String name;
    private Integer quantity;
    private Integer unit_amount;

}