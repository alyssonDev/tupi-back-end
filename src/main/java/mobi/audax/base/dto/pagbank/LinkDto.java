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
public class LinkDto implements Serializable {

    private String rel;
    private String href;
    private String media;
    private String type;

}
