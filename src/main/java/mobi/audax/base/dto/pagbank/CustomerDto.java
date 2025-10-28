package mobi.audax.base.dto.pagbank;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto implements Serializable {

    private String name;
    private String email;
    @JsonProperty("tax_id")
    private String cpf;


}
