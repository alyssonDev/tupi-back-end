package mobi.audax.base.dto;

public class GanhosMotoristaMes {

    private double valorMes;
    private int viagensMes;
    private double valorSemana;
    private int[] diasTrabalhadoSemana;

    public double getValorMes() {
        return valorMes;
    }

    public void setValorMes(double valorMes) {
        this.valorMes = valorMes;
    }

    public int getViagensMes() {
        return viagensMes;
    }

    public void setViagensMes(int viagensMes) {
        this.viagensMes = viagensMes;
    }

    public double getValorSemana() {
        return valorSemana;
    }

    public void setValorSemana(double valorSemana) {
        this.valorSemana = valorSemana;
    }

    public int[] getDiasTrabalhadoSemana() {
        return diasTrabalhadoSemana;
    }

    public void setDiasTrabalhadoSemana(int[] diasTrabalhadoSemana) {
        this.diasTrabalhadoSemana = diasTrabalhadoSemana;
    }

}
