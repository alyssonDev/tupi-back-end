package mobi.audax.base.dto;

public class DetalhesPagamentoDto {
	private double valorBase;
	private double distanciaBase;
	private double tempoBase;
	private double viagens;
	private double taxaTupi;
	private double motorista;

	public double getValorBase() {
		return valorBase;
	}

	public void setValorBase(double valorBase) {
		this.valorBase = valorBase;
	}

	public double getDistanciaBase() {
		return distanciaBase;
	}

	public void setDistanciaBase(double distanciaBase) {
		this.distanciaBase = distanciaBase;
	}

	public double getTempoBase() {
		return tempoBase;
	}

	public void setTempoBase(double tempoBase) {
		this.tempoBase = tempoBase;
	}

	public double getViagens() {
		return viagens;
	}

	public void setViagens(double viagens) {
		this.viagens = viagens;
	}

	public double getTaxaTupi() {
		return taxaTupi;
	}

	public void setTaxaTupi(double taxaTupi) {
		this.taxaTupi = taxaTupi;
	}

	public double getMotorista() {
		return motorista;
	}

	public void setMotorista(double motorista) {
		this.motorista = motorista;
	}

}
