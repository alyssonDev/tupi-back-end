/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dto;


/**
 *
 * @author links
 */


public class VeiculoDto{
	
    private Long id;
    private String modelo;
    //int(4)
    private int ano;
    private String plano;
    //int(3)
    private int numeroAssentos;
    private String placa;
    private String marca;
    private boolean aceitaPet;
    private boolean carroVip;
    private boolean malaGrande;
    private boolean viagem;
	
    public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getModelo() {
		return modelo;
	}
	public void setModelo(String modelo) {
		this.modelo = modelo;
	}
	public int getAno() {
		return ano;
	}
	public void setAno(int ano) {
		this.ano = ano;
	}
	public String getPlano() {
		return plano;
	}
	public void setPlano(String plano) {
		this.plano = plano;
	}
	public int getNumeroAssentos() {
		return numeroAssentos;
	}
	public void setNumeroAssentos(int numeroAssentos) {
		this.numeroAssentos = numeroAssentos;
	}
	public String getPlaca() {
		return placa;
	}
	public void setPlaca(String placa) {
		this.placa = placa;
	}
	public String getMarca() {
		return marca;
	}
	public void setMarca(String marca) {
		this.marca = marca;
	}
	public boolean isAceitaPet() {
		return aceitaPet;
	}
	public void setAceitaPet(boolean aceitaPet) {
		this.aceitaPet = aceitaPet;
	}
	public boolean isCarroVip() {
		return carroVip;
	}
	public void setCarroVip(boolean carroVip) {
		this.carroVip = carroVip;
	}
	public boolean isMalaGrande() {
		return malaGrande;
	}
	public void setMalaGrande(boolean malaGrande) {
		this.malaGrande = malaGrande;
	}
	public boolean isViagem() {
		return viagem;
	}
	public void setViagem(boolean viagem) {
		this.viagem = viagem;
	}
    

}
