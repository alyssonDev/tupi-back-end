/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dto;

import java.util.Date;
import java.util.List;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bean.Endereco;
import mobi.audax.base.bean.Pessoa;
import mobi.audax.base.bean.Veiculo;

/**
 *
 * @author links
 */

public class MotoristaDto {
	private int qtdViagens;
	private int diasTotais;
	private String token;
	private Long id;
	private String email;
	private String cnpj;
	private String senha;
	private List<Documento> documento;
	private Pessoa pessoa;
	private String hash;
	private Endereco endereco;
	private Veiculo veiculo;
	private Date dateCadastro;
	private Date dateAceito;
	private List<RotaDto> rotas;
	private String pushId;

	private Date ultimoAcesso;

	public int getQtdViagens() {
		return qtdViagens;
	}

	public void setQtdViagens(int qtdViagens) {
		this.qtdViagens = qtdViagens;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	public Endereco getEndereco() {
		return endereco;
	}

	public void setEndereco(Endereco endereco) {
		this.endereco = endereco;
	}

	public Veiculo getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(Veiculo veiculo) {
		this.veiculo = veiculo;
	}

	public Date getDateCadastro() {
		return dateCadastro;
	}

	public void setDateCadastro(Date dateCadastro) {
		this.dateCadastro = dateCadastro;
	}

	public Date getDateAceito() {
		return dateAceito;
	}

	public void setDateAceito(Date dateAceito) {
		this.dateAceito = dateAceito;
	}

	public List<Documento> getDocumento() {
		return documento;
	}

	public void setDocumento(List<Documento> documento) {
		this.documento = documento;
	}

	public List<RotaDto> getRotas() {
		return rotas;
	}

	public void setRotas(List<RotaDto> rotas) {
		this.rotas = rotas;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getPushId() {
		return pushId;
	}

	public void setPushId(String pushId) {
		this.pushId = pushId;
	}

	public Date getUltimoAcesso() {
		return ultimoAcesso;
	}

	public void setUltimoAcesso(Date ultimoAcesso) {
		this.ultimoAcesso = ultimoAcesso;
	}

	public String getHash() {
		return hash;
	}

	public void setHash(String hash) {
		this.hash = hash;
	}

	public String getCnpj() {
		return cnpj;
	}

	public void setCnpj(String cnpj) {
		this.cnpj = cnpj;
	}
	

}
