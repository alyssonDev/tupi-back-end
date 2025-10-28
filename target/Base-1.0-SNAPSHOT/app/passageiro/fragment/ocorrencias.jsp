<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">

<div class="card-body left">

	<s:form acceptcharset="UTF-8" theme="bootstrap"
		cssClass="form-vertical" method="post" action="persistPassageiro">

		<div class="row">
			<div class="col-5">
				<label>Categoria</label>
			</div>
			<div class="col-1">
				<label>Status</label>
			</div>
			<div class="col-3">
				<label>Data da ocorrência</label>
			</div>
		</div>

		<div class="row">
			<div class="col-5">
				<div class="dropdown-motorista-info">
					<a type="button" class="seta" id="dropdownMenuButton"
						data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><img
						src="../layout/img/seta_baixo_cinza.svg"></a>
					<div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

						<a class="dropdown-item"
							onclick="window.location='preparePassageiro?passageiro.id=${id}'">Conta
							do passageiro<img class="img-config"
							src="../layout/img/user_config_icon.svg">
						</a>
					</div>
				</div>
			</div>
			<div class="col-1">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>
			<div class="col-3">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>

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
									onclick="window.location='preparePassageiro?motorista.id=${id}'">Conta
									do motorista<img class="img-config"
									src="../layout/img/user_config_icon.svg">
								</a>
							</div>
						</div>
					</div>
				</div>
			</div>
			 --%>


		</div>

		<div class="row">
			<div class="col-5">
				<div class="dropdown-motorista-info">
					<a type="button" class="seta" id="dropdownMenuButton"
						data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><img
						src="../layout/img/seta_baixo_cinza.svg"></a>
					<div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

						<a class="dropdown-item"
							onclick="window.location='preparePassageiro?passageiro.id=${id}'">Conta
							do motorista<img class="img-config"
							src="../layout/img/user_config_icon.svg">
						</a>
					</div>
				</div>
			</div>
			<div class="col-1">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>
			<div class="col-3">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>

		</div>

		<div class="row">
			<div class="col-5">
				<div class="dropdown-motorista-info">
					<a type="button" class="seta" id="dropdownMenuButton"
						data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><img
						src="../layout/img/seta_baixo_cinza.svg"></a>
					<div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

						<a class="dropdown-item"
							onclick="window.location='preparePassageiro?passageiro.id=${id}'">Conta
							do motorista<img class="img-config"
							src="../layout/img/user_config_icon.svg">
						</a>
					</div>
				</div>
			</div>
			<div class="col-1">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>
			<div class="col-3">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>

		</div>

		<div class="row">
			<div class="col-5">
				<div class="dropdown-motorista-info">
					<a type="button" class="seta" id="dropdownMenuButton"
						data-toggle="dropdown" aria-haspopup="true" aria-expanded="false"><img
						src="../layout/img/seta_baixo_cinza.svg"></a>
					<div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

						<a class="dropdown-item"
							onclick="window.location='preparePassgeiro?passageiro.id=${id}'">Conta
							do motorista<img class="img-config"
							src="../layout/img/user_config_icon.svg">
						</a>
					</div>
				</div>
			</div>
			<div class="col-1">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>
			<div class="col-3">
				<div class="row">
					<s:textfield name="" required="true" maxlength="11" />
				</div>
			</div>

		</div>





	</s:form>

</div>





</compress:html>