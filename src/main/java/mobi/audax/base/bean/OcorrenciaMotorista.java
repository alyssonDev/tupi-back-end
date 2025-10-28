package mobi.audax.base.bean;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "ocorrencia_motorista")
public class OcorrenciaMotorista implements Serializable {
	@Id
	@ManyToOne
	@JoinColumn(name="ocorrencia_id")
	private Ocorrencia ocorrencia;
	@Id
	@ManyToOne
	@JoinColumn(name="motorista_id")
	private Motorista motorista;

}
