<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">



<div class="card-body">

	<s:form acceptcharset="UTF-8" theme="bootstrap"
		cssClass="form-vertical" method="post" action="persistMotorista">

		<div class="row">
			<div class="col-5">
				<label>Categoria</label>
			</div>
			<div class="col-1">
				<label>Status</label>
			</div>
			<div class="col-2">
				<label>Data da ocorrência</label>
			</div>
			<div class="col-3">
				<label>Descrição da ocorrência</label>
			</div>
		</div>
   
   <%-- <s:iterator value="motorista.documento">
			<div class="row">
				<nav class="navbar navbar-light">
					<div class="col-4" style="padding: 0px;">
						<ul class="navbar-nav">
							<li class="nav-item dropdown"><a
								class="nav-link dropdown-toggle" href="#"
								id="navbarDropdownMenuLink" data-toggle="dropdown"
								aria-haspopup="true" aria-expanded="false">${nome}</a>
								<div class="dropdown-menu"
									aria-labelledby="navbarDropdownMenuLink">
									<a class="dropdown-item" onClick="mudancaStatus(${id},true)">APROVADO
										<img src="../layout/img/aprovado_icon.svg">
									</a> <a class="dropdown-item">PENDENTE <img
										src="../layout/img/pendente_icon.svg">
									</a> <a class="dropdown-item" style="border-bottom: none;"
										onClick="mudancaStatus(${id},false)">REPROVADO <img
										src="../layout/img/reprova_icon.svg">
									</a>
								</div></li>
						</ul>
					</div>

				</nav>


				<div class="col-1">
					<div class="form-control">
						<img id="aprovado">
					</div>
				</div>
				
				<div class="col-2">
					<s:textfield name="documento.id" required="true" maxlength="11" />

				</div>
				<div class="col-3">

					<s:textfield name="" required="true" maxlength="11" />

				</div>


			</div>
		</s:iterator>--%>

		
		<%--
			<div class="col-3">
				<label><br></label>
				<div class="row">
					<div class="doc-motorista">
						<div class="doc-visualizer">
							<a type="button" class="seta-status" id="dropdownMenuButton"
								data-toggle="dropdown" aria-haspopup="true"
								aria-expanded="false"><img src="../layout/img/.svg"></a>Ver
							Documento
							<div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
								<a class="dropdown-item"
									onclick="window.location='prepareMotorista?motorista.id=${id}'">Conta
									do motorista<img class="img-config"
									src="../layout/img/user_config_icon.svg">
								</a>
							</div>
						</div>
					</div>
				</div>
			</div>
			 --%>


	</s:form>
	
	

</div>


</compress:html>