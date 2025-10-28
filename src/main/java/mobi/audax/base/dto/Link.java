package mobi.audax.base.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Link {

    private String rel;
    private String href;
    private String media;

}
