package mobi.audax.base.dto.dashboard;

import java.util.List;

import mobi.audax.base.bean.Motorista;

public class DashBoardDto {
	private List<Motorista> motoristasOnline;
	private Motorista idPhoto;
	private int qtdMotoristasCadastrados;
	private int qtdOcorrenciasAnalise;
	private int qtdViagensFinalizadas;

	public List<Motorista> getMotoristasOnline() {
		return motoristasOnline;
	}

	public void setMotoristasOnline(List<Motorista> motoristasOnline) {
		this.motoristasOnline = motoristasOnline;
	}

	public int getQtdMotoristasCadastrados() {
		return qtdMotoristasCadastrados;
	}

	public void setQtdMotoristasCadastrados(int qtdMotoristasCadastrados) {
		this.qtdMotoristasCadastrados = qtdMotoristasCadastrados;
	}

	public int getQtdOcorrenciasAnalise() {
		return qtdOcorrenciasAnalise;
	}

	public void setQtdOcorrenciasAnalise(int qtdOcorrenciasAnalise) {
		this.qtdOcorrenciasAnalise = qtdOcorrenciasAnalise;
	}

	public int getQtdViagensFinalizadas() {
		return qtdViagensFinalizadas;
	}

	public void setQtdViagensFinalizadas(int qtdViagensFinalizadas) {
		this.qtdViagensFinalizadas = qtdViagensFinalizadas;
	}

	public Motorista getIdPhoto() {
		return idPhoto;
	}

	public void setIdPhoto(Motorista idPhoto) {
		this.idPhoto = idPhoto;
	}
	

}
