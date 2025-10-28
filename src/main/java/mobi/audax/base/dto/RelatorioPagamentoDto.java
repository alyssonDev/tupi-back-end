package mobi.audax.base.dto;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class RelatorioPagamentoDto {
	private String percurso;
	private Long id;
	private String passageiro;
	private String distancia;
	private String placa;
	private String concluidoAntesDestino;
	private String data;
	private String valor;

	public String getPercurso() {
		return percurso;
	}

	public void setPercurso(String percurso) {
		this.percurso = percurso;
	}

	

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public String getDistancia() {
		return distancia;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setDistancia(String distancia) {
		this.distancia = distancia;
	}

	public String getPlaca() {
		return placa;
	}

	public void setPlaca(String placa) {
		this.placa = placa;
	}

	public String getConcluidoAntesDestino() {
		return concluidoAntesDestino;
	}

	public void setConcluidoAntesDestino(String concluidoAntesDestino) {
		this.concluidoAntesDestino = concluidoAntesDestino;
	}

	public String getPassageiro() {
		return passageiro;
	}

	public void setPassageiro(String passageiro) {
		this.passageiro = passageiro;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	public static List<String> exportDataHeader() {
		return Arrays.asList(new String[] { "Percurso", "Distancia", "Nome do motorista", "Placa do veiculo",
				"Data conclusão", "Concluido antes do destino" });

	}

	public List<String> exportData() throws ParseException {
		DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

		List<String> list = new ArrayList<>();
		list.add(getPercurso());
		list.add(getDistancia());
		list.add(getPassageiro());
		list.add(getPlaca());
		list.add(getData());
		list.add(getValor());
		return list;
	}
}
