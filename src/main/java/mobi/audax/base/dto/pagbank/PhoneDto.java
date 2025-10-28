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
public class PhoneDto implements Serializable {

    private String country;
    private String area;
    private String number;
    private String type;

}
