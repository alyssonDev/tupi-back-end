/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.exception;

/**
 *
 * @author links
 */
public class PaymentRefusedException extends Exception {

    public PaymentRefusedException() {
        super("Pagamento recusado. Verifique com a operadora de cartão de crédito e seu banco.");
    }

}
