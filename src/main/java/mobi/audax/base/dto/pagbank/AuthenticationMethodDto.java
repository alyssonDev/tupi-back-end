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
public class AuthenticationMethodDto implements Serializable {

    private String type;
    private String cavv;
    private String eci;
    private String xid;
    private String version;

}
