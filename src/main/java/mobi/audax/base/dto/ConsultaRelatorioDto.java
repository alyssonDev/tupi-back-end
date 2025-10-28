package mobi.audax.base.dto;

import java.util.Date;

public class ConsultaRelatorioDto {
	private int paginaAtual = 1;
	private int limiteResultados = 10;
	private int paginas = 1;
	private Date filtroInicio;
	private Date filtroFim;
	private String pesquisa;

	public int getPaginaAtual() {
		return paginaAtual;
	}

	public int getPaginaAtualSql() {
		if (paginaAtual == 1) {
			return 0;
		} else {
			return paginaAtual * limiteResultados;
		}
	}

	public void setPaginaAtual(int paginaAtual) {
		this.paginaAtual = paginaAtual;
	}

	public int getLimiteResultados() {
		return limiteResultados;
	}

	public void setLimiteResultados(int limiteResultados) {
		this.limiteResultados = limiteResultados;
	}

	public int getPaginas() {
		return paginas;
	}

	public void setPaginas(int paginas) {
		this.paginas = paginas;
	}

	public Date getFiltroInicio() {
		return filtroInicio;
	}

	public void setFiltroInicio(Date filtroInicio) {
		this.filtroInicio = filtroInicio;
	}

	public Date getFiltroFim() {
		return filtroFim;
	}

	public void setFiltroFim(Date filtroFim) {
		this.filtroFim = filtroFim;
	}

	public String getPesquisa() {
		return pesquisa;
	}

	public void setPesquisa(String pesquisa) {
		this.pesquisa = pesquisa;
	}

}
