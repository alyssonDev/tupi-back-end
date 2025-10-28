<%@taglib prefix="s" uri="/struts-tags"%>
<section class="">


	<div class="card-body">

		<form acceptcharset="UTF-8" method="post" action="${param.action}"
			theme="bootstrap">
			<div class="row">
				<div class="col-lg-3">
					<div class="form-group">
						<label>Data:</label>
						<div>
							<s:textfield name="consultaRelatorio.filtroInicio" class="form-control"
								type="date" />
						</div>
					</div>
				</div>
				<div class="col-lg-3">
					<div class="form-group">
						<label>Data:</label>
						<div>
							<s:textfield name="consultaRelatorio.filtroFim" class="form-control"
								type="date" />
						</div>
					</div>
				</div>
				<div class="col-lg-6">
					<div class="form-group">
						<div>

							<div class="form-group">
								<label>&nbsp;</label>
								<div class="input-group m-bot15 right">
									<s:textfield
										style="border-radius: 5.97108px 0px 0px 6.8241px !important;"
										name="consultaRelatorio.pesquisa" id="consulta.valor"
										placeholder="${param.placeholder}"
										cssClass="form-control rounded" />
									<span class="input-group-addon">
										<button
											style="border-radius: 0px 5.97108px 6.8241px 0px; width: 100% !important; height: 100%"
											type="submit" class="btn-buscar btn btn-primary">
											<i class="fa fa-search"></i>
										</button>
									</span>
								</div>
							</div>

						</div>
					</div>

				</div>
			</div>

		</form>
	</div>