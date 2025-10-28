package mobi.audax.base.dto;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class RelatorioViagemDto {
	private String percurso;
	private Long id;
	private String motorista;
	private String distancia;
	private String placa;
	private String concluidoAntesDestino;
	private String data;

	public String getPercurso() {
		return percurso;
	}

	public void setPercurso(String percurso) {
		this.percurso = percurso;
	}

	public String getMotorista() {
		return motorista;
	}

	public void setMotorista(String motorista) {
		this.motorista = motorista;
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

	public static List<String> exportDataHeader() {
		return Arrays.asList(new String[] { "Percurso", "Distancia", "Nome do motorista", "Placa do veiculo",
				"Data conclusão", "Concluido antes do destino" });

	}

	public List<String> exportData() throws ParseException {
		DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

		List<String> list = new ArrayList<>();
		list.add(getPercurso());
		list.add(getDistancia());
		list.add(getMotorista());
		list.add(getPlaca());
		list.add(getData());
		list.add(getConcluidoAntesDestino());
		return list;
	}

}
