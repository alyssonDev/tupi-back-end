package mobi.audax.base.dto;

import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String nome;
    private String email;
    private String hash;
    private String token;

}
