package mobi.audax.base.dto;

import lombok.Data;

@Data
public class EstornoAsaasDto {

    private Integer status;
    private String mensagem;
    private boolean estornado;
    private String estornoId;
    private String comprovante;
    private double valor;

}
