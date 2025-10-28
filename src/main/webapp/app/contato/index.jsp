<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Contato Tupi</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css"
	rel="stylesheet"
	integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC"
	crossorigin="anonymous">
<style>
html {
	height:100%;
	padding: 0;
	margin: 0;
	border: 0;
}

body {
	height:100%;
	padding: 0;
	margin: 0;
	border: 0;
}
.row{
	height:100%;
	width: 100%;
	align-items: center;
}
.card{
	border-radius: 5px;
}
.btn{
	margin-top: 15px;
}
.col-lg-2{
	background: linear-gradient(180deg, #0F8E9F 0%, #0F8E9F 92.19%);
 	height: 100%;
	
}
</style>
</head>
<body>
	<div class="row">
		<div class="col-lg-2"></div>
		<div class="col-lg-8">
			<section class="card">
				<div class="card-body">
					<header class="card-title"> 
						<h2><b>Contato Tupi</b></h2>
					</header>
					<s:form id="form" acceptcharset="UTF-8" method="post"
						cssClass="cmxform" action="enviarMensagemContato" theme="simple"
						enctype="multipart/form-data">
						<s:hidden name="mensagemcContato.id" />

						<div class="row">
							<div class="col-lg-12">
								<div class="form-group">
							<label>Nome:</label>
							<div>
								<s:textfield name="mensagemContato.nome"
									id="mensagemContato.nome" maxlength="100"
									cssClass="form-control" required="true" />
							</div>
						</div>
							</div>
						</div>
						<div class="row">
							<div class="col-lg-6">
								<label>Assunto:</label>
								<div class="form-group">
									<s:textfield name="mensagemContato.assunto"
										cssClass="form-control" required="true" />
								</div>
							</div>
							<div class="col-lg-6">
								<label>Telefone:</label>
								<div class="form-group">
									<s:textfield name="mensagemContato.telefone" type="number"
										cssClass="form-control" required="true" />
								</div>
							</div>
						</div>
						<div class="row">
							<div class="col-lg-12">
								<div class="form-group">
									<label>Mensagem:</label>
									<div>
										<s:textarea name="mensagemContato.mensagem"
											id="mensagemContato.mensagem"
											placeholder="Insira a mensagem aqui." cssClass="form-control"
											cols="80" rows="10" required="true" />
									</div>
								</div>
							</div>
						</div>
						<div class="panel-body float-end">
							<button type="submit" class="btn btn-success">Enviar</button>
						</div>
					</s:form>
				</div>
			</section>
		</div>
		<div class="col-lg-2"></div>
	</div>

	<script
		src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.9.2/dist/umd/popper.min.js"
		integrity="sha384-IQsoLXl5PILFhosVNubq5LC7Qb9DXgDA9i+tQ8Zj3iwWAwPtgFTxbJ8NT4GN1R8p"
		crossorigin="anonymous"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.min.js"
		integrity="sha384-cVKIPhGWiC2Al4u+LWgxfKTRIcfu0JTxR+EQDz/bgldoEyl4H0zUF0QKbrJ0EcQF"
		crossorigin="anonymous"></script>

</body>
</html>