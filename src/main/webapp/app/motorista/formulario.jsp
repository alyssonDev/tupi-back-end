<%@taglib prefix="s" uri="/struts-tags" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">

            <style type="text/css">
                ul.navbar-nav > li.nav-item > a {

                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
                }
            </style>

        </s:param>
    </s:include>


    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Motoristas</s:param>
    </s:include>


    <section class="card">

        <div class="card-body">
            <img src="../layout/img/return_icon.svg" class="img-return" onclick="window.location = 'listMotorista'">
        </div>

        <div class="card-body">
            <s:form acceptcharset="UTF-8" theme="bootstrap" method="post" action="persistMotorista">
                <s:textfield label="Nome do Motorista" name="motorista.pessoa.nome" required="true" maxlength="100" readonly="true"/>
                <div class="row">
                    <div class="col-lg-3">
                        <s:textfield label="CPF" name="motorista.pessoa.cpfFormat" id="motorista.CpfMask" data-mask="999.999.999-99" maxlength="14" required="true" readonly="true"/>
                    </div>
                    <div class="col-lg-2">
                        <div class="form-group">
                            <s:textfield label="RG" name="motorista.pessoa.rg" id="motorista.pessoa.rg" maxlength="20" required="true" readonly="true"/>
                        </div>
                    </div>

                    <div class="col-lg-2">
                        <div class="form-group">
                            <s:textfield label="Celular" name="motorista.pessoa.celular" data-mask="(99)99999-9999" maxlength="14" required="true" readonly="true"/>
                        </div>
                    </div>
                    <div class="col-lg-5">
                        <s:textfield label="E-mail" name="motorista.email" required="true" type="email" maxlength="100" readonly="true"/>
                    </div>
                </div>


                <hr/>

                <div class="row">
                    <div class="col-lg-5">
                        <s:textfield label="CEP" name="motorista.endereco.cep" id="cep" maxlength="255" required="true" readonly="true"/>
                    </div>
                </div>
                <div class="row">
                    <div class="col-lg-8">
                        <s:textfield label="Logradouro" name="motorista.endereco.rua" maxlength="255" required="true" readonly="true"/>
                    </div>
                    <div class="col-lg-4">
                        <s:textfield label="N&ordm;" name="motorista.endereco.numero" maxlength="255" required="true" readonly="true"/>
                    </div>
                </div>
                <s:textfield label="Complemento" name="motorista.endereco.complemento" maxlength="255" required="true" readonly="true"/>
                <div class="row">
                    <div class="col-lg-5">
                        <s:textfield label="Bairro" name="motorista.endereco.bairro" maxlength="255" required="true" readonly="true"/>
                    </div>

                    <div class="col-lg-5">
                        <s:textfield label="Cidade" name="motorista.endereco.cidade" maxlength="255" required="true" readonly="true"/>
                    </div>

                    <div class="col-lg-2">
                        <s:textfield label="UF" name="motorista.endereco.estadoUfEnum" maxlength="255" required="true" readonly="true"/>
                    </div>
                </div>
            </s:form>

        </div>


        <section class="card shadow-sm d-flex">
            <div class="">
                <ul class="nav nav-tabs list" role="tablist">
                    <li class="nav-item list">
                        <a class="nav-link active list" data-toggle="tab" href="#tab1"> Documentos </a>
                    </li>
                    <li class="nav-item list">
                        <a class="nav-link list" data-toggle="tab" href="#tab2">Ve&iacute;culo</a>
                    </li>
                    <li class="nav-item list">
                        <a class="nav-link list" data-toggle="tab" href="#tab3">Hist&oacute;rico</a>
                    </li>
                </ul>

                <div class="">
                    <div class="tab-content" id="myTabContent">
                        <div class="tab-pane fade show active" id="tab1">
                            <%@include file="../motorista/fragment_formulario/documentos.jsp" %>
                        </div>
                        <div class="tab-pane fade" id="tab2">
                            <%@include file="../motorista/fragment_formulario/veiculo.jsp" %>
                        </div>
                        <div class="tab-pane fade" id="tab3">
                            <%@include file="../motorista/fragment_formulario/historicoViagens.jsp" %>
                        </div>
                    </div>
                </div>
            </div>

            <section class="card">
                <div class="card-body">
                    <div>
                        <nav>
                            <ul class="pagination justify-content-end" id="pagination"></ul>
                        </nav>
                    </div>
                </div>
            </section>

        </section>
    </section>


    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript" src="../motorista/js/script.js"></script>
            <script type="text/javascript"
                    src="../motorista/js/script_pagination.js"></script>
            <script type="text/javascript">
                createPaginationHistory('${qtd}', "paginationHistory", "${motorista.id}");

                let comentarios = [];
                let comentario = {};
                let html = '';
                console.log(${documentoComentario.size()} +"asd")
                <s:iterator value="documentoComentario">
                comentario = {}
                comentario.documento_id = "${documento.id}"
                comentario.comentario = "${comentario}"
                comentario.created_at = "${created_at}"
                comentarios.push(comentario)
                </s:iterator>
                pegar(comentarios);

            </script>

            <script src="https://cdnjs.cloudflare.com/ajax/libs/fancybox/3.5.5/jquery.fancybox.min.js" integrity="sha512-6Y83sDiJcDjGM2WxCOl3v2Cw131OonHOF1R4RvRam5i+kEy91Oat3a7iua/ty/51KiDJm+xkMVWCnMai/vS9Uw==" crossorigin="anonymous" referrerpolicy="no-referrer"></script>
            <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/fancybox/3.5.5/jquery.fancybox.min.css" integrity="sha512-H9jrZiiopUdsLpg94A333EfumgUBpO9MdbxStdeITo+KEIMaNfHNvwyjjDJb+ERPaRS6DpyRlKbvPUasNItRyw==" crossorigin="anonymous" referrerpolicy="no-referrer"/>

        </s:param>
    </s:include>
</compress:html>