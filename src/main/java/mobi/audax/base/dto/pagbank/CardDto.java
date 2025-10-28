package mobi.audax.base.dto.pagbank;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import mobi.audax.base.bean.Cartao;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CardDto implements Serializable {

    private String encrypted;

}