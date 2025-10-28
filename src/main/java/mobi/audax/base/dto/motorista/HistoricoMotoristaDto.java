package mobi.audax.base.dto.motorista;

import java.util.Date;
import java.util.List;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Pessoa;
import mobi.audax.base.bean.Veiculo;
import mobi.audax.base.dto.RotaDto;

public class HistoricoMotoristaDto {

	private String rota;
	private int paradas;
	private double km;
	private double lucro;
	private Date data_viagem;
	private int distancia;
	private long id_viagem;

	public String getRota() {
		return rota;
	}

	public void setRota(String rota) {
		this.rota = rota;
	}

	public int getParadas() {
		return paradas;
	}

	public void setParadas(int paradas) {
		this.paradas = paradas;
	}

	public double getKm() {
		return km;
	}

	public void setKm(double km) {
		this.km = km;
	}

	public double getLucro() {
		return lucro;
	}

	public void setLucro(double lucro) {
		this.lucro = lucro;
	}

	public Date getData_viagem() {
		return data_viagem;
	}

	public void setData_viagem(Date data_viagem) {
		this.data_viagem = data_viagem;
	}

	public long getId_viagem() {
		return id_viagem;
	}

	public int getDistancia() {
		return distancia;
	}

	public void setDistancia(int distancia) {
		this.distancia = distancia;
	}

	public void setId_viagem(long id_viagem) {
		this.id_viagem = id_viagem;
	}

}
