/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package mobi.audax.base.enumeration;

import org.jetbrains.annotations.Nullable;

/**
 * @author links
 */
public enum TipoContaEnum {

    CORRENTE("Conta corrente"),
    POUPANCA("Conta poupança");
    private final String description;

    TipoContaEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

}
