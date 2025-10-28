package mobi.audax.base.bean;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "ocorrencia_passageiro")
public class OcorrenciaPassageiro implements Serializable {
	@Id
	@ManyToOne
	@JoinColumn(name = "ocorrencia_id")
	private Ocorrencia ocorrencia;
	@Id
	@ManyToOne
	@JoinColumn(name = "passageiro_id")
	private Passageiro passageiro;

	public Ocorrencia getOcorrencia() {
		return ocorrencia;
	}

	public void setOcorrencia(Ocorrencia ocorrencia) {
		this.ocorrencia = ocorrencia;
	}

	public Passageiro getPassageiro() {
		return passageiro;
	}

	public void setPassageiro(Passageiro passageiro) {
		this.passageiro = passageiro;
	}

}
