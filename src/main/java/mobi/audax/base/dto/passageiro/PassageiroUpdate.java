/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.dto.passageiro;

import java.io.Serializable;
import lombok.Data;

/**
 *
 * @author links
 */
@Data
public class PassageiroUpdate implements Serializable {

    private Long id;
    private String nome;
    private String email;
    private String celular;
    private String cidade;
    private int cep;
    private String senha;
    private String foto;
    
}
