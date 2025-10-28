package mobi.audax.base.dto;

import java.util.Date;

import org.hibernate.annotations.Cascade;

import mobi.audax.base.bean.Endereco;

public class PessoaDto {
	private Long id;
	private String nome;
	private String cpf;
	private String rg;
	private Date nascimento;
	private String celular;	
	private Endereco endereco;
	private String fileFotoPerfil;
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getCpf() {
		return cpf;
	}
	public void setCpf(String cpf) {
		this.cpf = cpf;
	}
	public String getRg() {
		return rg;
	}
	public void setRg(String rg) {
		this.rg = rg;
	}
	public Date getNascimento() {
		return nascimento;
	}
	public void setNascimento(Date nascimento) {
		this.nascimento = nascimento;
	}
	public String getCelular() {
		return celular;
	}
	public void setCelular(String celular) {
		this.celular = celular;
	}
	public Endereco getEndereco() {
		return endereco;
	}
	public void setEndereco(Endereco endereco) {
		this.endereco = endereco;
	}
	public String getFileFotoPerfil() {
		return fileFotoPerfil;
	}
	public void setFileFotoPerfil(String fileFotoPerfil) {
		this.fileFotoPerfil = fileFotoPerfil;
	}
	
	
}
