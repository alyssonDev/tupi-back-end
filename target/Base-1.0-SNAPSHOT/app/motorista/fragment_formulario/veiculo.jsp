<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">

<div class="" style="padding-top: 20px;">
	<s:form acceptcharset="UTF-8" theme="bootstrap"
		cssClass="form-vertical" method="post" action="persistMotorista">
		<div class="row">
			<div class="col-6" >
				<label>Modelo</label>
				<s:textfield name="motorista.veiculo.modelo" required="true"
					readonly="true" />
			</div>
			
			<div class="col-2">
				<label>Quantidade de assentos</label>
				<s:textfield name="motorista.veiculo.numeroAssentos" required="true"
					 readonly="true"/>
			</div>

			<div class="col-2">
				<label>Placa</label>
				<s:textfield name="motorista.veiculo.placa" required="true"
					readonly="true" />
			</div>

			<div class="col-2">
				<label>Ano do veículo</label>
				<s:textfield name="motorista.veiculo.ano" required="true"
					readonly="true" />
			</div>
		</div>
	</s:form>
</div>






</compress:html>