package mobi.audax.base.dto.passageiro;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.dto.rota.CoordenadaDto;

public class HistoricoPassageiroDto {
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private Long id_paradaembarque;
	private RotaDto rota;
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private Long id_paradadesembarque;
	private Date embarcado_at;
	private Long id_viagem;
	private String urlFoto;
	private String nome_motorista;
	private String placa_veiculo;
	private Integer ano_veiculo;
	private String modelo_veiculo;

	public RotaDto getRota() {
		return rota;
	}

	public void setRota(RotaDto rota) {
		this.rota = rota;
	}

	public Date getEmbarcado_at() {
		return embarcado_at;
	}

	public void setEmbarcado_at(Date embarcado_at) {
		this.embarcado_at = embarcado_at;
	}

	public Long getId_viagem() {
		return id_viagem;
	}

	public void setId_viagem(Long id_viagem) {
		this.id_viagem = id_viagem;
	}

	public String getNome_motorista() {
		return nome_motorista;
	}

	public void setNome_motorista(String nome_motorista) {
		this.nome_motorista = nome_motorista;
	}

	public String getPlaca_veiculo() {
		return placa_veiculo;
	}

	public void setPlaca_veiculo(String placa_veiculo) {
		this.placa_veiculo = placa_veiculo;
	}

	public Integer getAno_veiculo() {
		return ano_veiculo;
	}

	public void setAno_veiculo(Integer ano_veiculo) {
		this.ano_veiculo = ano_veiculo;
	}

	public String getModelo_veiculo() {
		return modelo_veiculo;
	}

	public void setModelo_veiculo(String modelo_veiculo) {
		this.modelo_veiculo = modelo_veiculo;
	}

	public Long getId_paradaembarque() {
		return id_paradaembarque;
	}

	public void setId_paradaembarque(Long id_paradaembarque) {
		this.id_paradaembarque = id_paradaembarque;
	}

	public Long getId_paradadesembarque() {
		return id_paradadesembarque;
	}

	public void setId_paradadesembarque(Long id_paradadesembarque) {
		this.id_paradadesembarque = id_paradadesembarque;
	}

	public String getUrlFoto() {
		return urlFoto;
	}

	public void setUrlFoto(String urlFoto) {
		this.urlFoto = urlFoto;
	}

}
