<%@taglib prefix="s" uri="/struts-tags" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true" enabled="false">
    <s:set var="testo" value="1"/>

    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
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

            <s:form acceptcharset="UTF-8" theme="bootstrap" cssClass="form-vertical" method="post" action="persistMotorista">
            <s:textfield label="Nome do Motorista" name="motorista.pessoa.nome" maxlength="100" readonly="true"/>
            <div class="row">
                <div class="col-lg-1">
                    <s:textfield label="ID" name="motorista.id" maxlength="11" readonly="true"/>
                </div>
                <div class="col-lg-4">
                    <s:textfield label="CPF" name="motorista.pessoa.cpf" id="motorista.CpfMask" data-mask="999.999.999-99" maxlength="14" cssClass="form-control" readonly="true"/>
                </div>
                <div class="col-lg-4">
                    <div class="form-group">
                        <s:textfield label="RG" name="motorista.pessoa.rg" id="motorista.pessoa.rg" maxlength="20" cssClass="form-control" readonly="true"/>
                    </div>
                </div>
                <div class="col-lg-3">
                    <div class="form-group">
                        <s:textfield label="Celular" name="motorista.pessoa.celular" id="motorista.telefone" data-mask="(99)99999-9999" cssClass="form-control" readonly="true"/>
                    </div>
                </div>
                <div class="col-lg-6">
                    <s:textfield label="E-mail" name="motorista.email" type="email" maxlength="100" readonly="true"/>
                </div>
                <div class="col-lg-6">
                    <s:textfield label="Cnpj" name="motorista.cnpj" maxlength="100" readonly="true"/>
                </div>
            </div>
        </div>

        <hr/>

        <div class="card-body">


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
            <div class="card-body"></div>

            <div class="">

                <s:form acceptcharset="UTF-8" theme="bootstrap"
                        cssClass="form-vertical" method="post" action="persistMotorista">


                    <div class="row">
                        <div class="col-4">
                            <label style="padding-top: 0px">Categoria</label>
                        </div>
                        <div class="col-1">
                            <label style="padding-left: 53px;">Status</label>
                        </div>
                        <div class="col-3">
                            <label style="padding-left: 78px;">Data de envio</label>
                        </div>
                        <div class="col-1" style="margin-left: -60px;">
                            <label>Reprovados</label>
                        </div>
                    </div>
                    <div class="card-left">
                        <s:iterator value="motorista.documento">
                            <div class="row">
                                <nav class="navbar navbar-light">
                                    <div>
                                        <ul class="navbar-nav">
                                            <li class="nav-item dropdown"><a
                                                    class="nav-link dropdown-toggle" href="#"
                                                    id="navbarDropdownMenuLink" data-toggle="dropdown"
                                                    aria-haspopup="true" aria-expanded="false"
                                                    onClick="exibirFoto('${caminho}')">${nome.length()>40?nome.substring(0,41):nome}<img
                                                    src="../layout/img/seta_baixo_cinza.svg" class="setaBaixo"></a>
                                                <div class="dropdown-menu"
                                                     aria-labelledby="navbarDropdownMenuLink">
                                                    <a class="dropdown-item" onClick="mudancaStatus(${id}, true)">APROVADO
                                                        <img src="../layout/img/aprovado_icon.svg">
                                                    </a> <a class="dropdown-item">PENDENTE <img
                                                        src="../layout/img/pendente_icon.svg">
                                                </a> <a class="dropdown-item" style="border-bottom: none;"
                                                        onClick="mudancaStatus(${id}, false)" data-toggle="modal"
                                                        href="#deleteModal">REPROVADO <img
                                                        src="../layout/img/reprova_icon.svg">
                                                </a>
                                                </div>
                                            </li>
                                        </ul>
                                    </div>
                                </nav>


                                <div class="col-1" style="padding-left: 0px">
                                    <div class="form-control">
                                        <img id="img_status_${id}"
                                             style="width: 20px; margin-left: 2px;"
                                        <s:if test="aprovado==true">
                                             src="../layout/img/aprovado_icon.svg"</s:if>
                                        <s:elseif test="aprovado==false">
                                            <s:set var="testo" value="0"></s:set> src="../layout/img/reprova_icon.svg"
                                        </s:elseif>
                                        <s:else>
                                            <s:set var="testo" value="0"></s:set>
                                             src="../layout/img/pendente_icon.svg"
                                        </s:else>>
                                    </div>
                                </div>
                                <div class="col-3">
                                    <div class="row">
                                        <div class="form-control" style="padding-left: 60px;">

                                            <s:date name="enviado_at" format="dd/MM/yyyy"/>

                                        </div>


                                    </div>
                                </div>

                                <div class="col-1">
                                    <div class="form-control">
                                        <a class="fa fa-search-plus" aria-hidden="true"
                                           style="border-bottom: none;"
                                           onClick="mostrarComentario(${id})" data-toggle="modal"
                                           href="#comentModal"></a>
                                    </div>
                                </div>

                            </div>
                        </s:iterator>
                    </div>
                    <div class="card-right">
                        <div class="row">
                            <div class="doc-motorista" id="doc-motorista">
                                <a class="doc-visualizer" type="button" id="fancyBoxDoc" onclick="document.getElementById('frame').click()">
                                    <img src="../layout/img/zoom_in.svg">
                                    Ver Documento
                                </a>
                                <a href="${caminho}" data-fancybox="images" id="frame">
                                    <img id="framePhoto" src="${caminho}"/>
                                </a>
                            </div>
                        </div>

                        <div class="doc-bottom" id="botao_liberar" onclick="aprovarMotorista(${testo==1},${motorista.id})" ${testo==1?"type='submit' style= 'background-color: #51BE35; cursor: pointer'" :""}>
                            APROVAR MOTORISTA
                        </div>

                    </div>

                </s:form>
            </div>


            <div class="modal fade" id="deleteModal" tabindex="-1" role="dialog"
                 aria-labelledby="myModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-sm">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h4 class="modal-title">Reprovar?</h4>
                            <button type="button" class="close" data-dismiss="modal"
                                    aria-hidden="true">
                                <span aria-hidden="true">&times;</span>
                            </button>
                        </div>
                        <div class="modal-body">Insira o motivo pelo qual o documento
                            foi reprovado:
                        </div>
                        <textarea id="story" name="story" rows="5" cols="33"
                                  style="height: 121px; border: 3px solid #00000024;"></textarea>
                        <div class="modal-footer">
                            <button data-dismiss="modal" class="btn btn-secondary"
                                    type="button">Cancelar
                            </button>
                            <button class="btn btn-warning" type="button"
                                    onclick="redirecionar()">Enviar
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            <div class="modal fade" id="comentModal" tabindex="-1" role="dialog"
                 aria-labelledby="myModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-sm">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h4 class="modal-title">Hist&oacute;rico de reprova&ccedil;&atilde;o</h4>
                            <button type="button" class="close" data-dismiss="modal"
                                    aria-hidden="true">
                                <span aria-hidden="true">&times;</span>
                            </button>
                        </div>
                        <div class="modal-body" id="coment"></div>

                        <div class="modal-footer"></div>
                    </div>
                </div>
            </div>


            </s:form>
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

    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript" src="../motorista/js/script.js"></script>
            <script type="text/javascript" src="../motorista/js/script_pagination.js"></script>

            <script type="text/javascript">
                createPaginationHistory('${qtd}', "paginationHistory", "${motorista.id}");

                let comentarios = [];
                let comentario = {};
                let html = '';
                console.log(${documentoComentario.size()} +"asd");
                <s:iterator value="documentoComentario">
                comentario = {};
                comentario.documento_id = "${documento.id}";
                comentario.comentario = "${comentario}";
                comentario.created_at = "${created_at}";
                comentarios.push(comentario);
                </s:iterator>
                console.log(comentarios);
                pegar(comentarios);
            </script>
        </s:param>
    </s:include>
</compress:html>