/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.enumeration;

/**
 *
 * @author links
 */
public enum OcorrenciaEnum {

    ACIDENTE("Eu me envolvi em um acidente"),
    VEICULO_QUEBROU("Meu veículo quebrou"),
    ASSALTO("Ocorreu um assalto"),
    CLIENTE_NAO_SUBIU("Cliente não subiu no veículo"),
    ITENS_PERDIDOS("Itens perdidos"),
    ALGO_DIFERENTE("Algo diferente aconteceu");
	
    private final String name;

    OcorrenciaEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

}
