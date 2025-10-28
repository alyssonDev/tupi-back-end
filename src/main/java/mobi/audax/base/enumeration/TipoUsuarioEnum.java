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
public enum TipoUsuarioEnum {

    ADMINISTRADOR("Administrador"),
    SUPERVISOR("Supervisor"),
    COMUM("Normal");
    private final String name;

    private TipoUsuarioEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

}
