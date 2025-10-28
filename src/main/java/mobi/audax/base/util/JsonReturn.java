package mobi.audax.base.util;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JsonReturn {

    private String mensagem;
    private boolean success;

    public JsonReturn(boolean success) {
        this.success = success;
    }

}
