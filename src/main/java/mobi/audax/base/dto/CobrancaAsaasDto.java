package mobi.audax.base.dto;

public class CobrancaAsaasDto {

	// dados necessarios para estorno
	private String cobrancaId;
	private String dateCreated;
	private String customer;
	private String dueDate;
	private double value;
	private String billingType = "CREDIT_CARD";
	
	// resultado do request
	private Integer status;
	private String mensagem;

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
	public String getCobrancaId() {
		return cobrancaId;
	}
	public void setCobrancaId(String cobrancaId) {
		this.cobrancaId = cobrancaId;
	}
	public String getDateCreated() {
		return dateCreated;
	}
	public void setDateCreated(String dateCreated) {
		this.dateCreated = dateCreated;
	}
	public String getCustomer() {
		return customer;
	}
	public void setCustomer(String customer) {
		this.customer = customer;
	}
	public String getDueDate() {
		return dueDate;
	}
	public void setDueDate(String dueDate) {
		this.dueDate = dueDate;
	}
	public double getValue() {
		return value;
	}
	public void setValue(double value) {
		this.value = value;
	}
	public String getBillingType() {
		return billingType;
	}
	public void setBillingType(String billingType) {
		this.billingType = billingType;
	}
	
	
}
