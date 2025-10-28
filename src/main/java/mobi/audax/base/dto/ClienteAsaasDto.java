package mobi.audax.base.dto;

public class ClienteAsaasDto {

	private Integer status;
	private String mensagem;
	private String customerAsaasId;
	
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public String getMensagem() {
		return mensagem;
	}
	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}
	public String getCustomerAsaasId() {
		return customerAsaasId;
	}
	public void setCustomerAsaasId(String customerAsaasId) {
		this.customerAsaasId = customerAsaasId;
	}
	
}
