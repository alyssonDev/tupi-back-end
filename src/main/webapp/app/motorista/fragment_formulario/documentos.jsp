<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">


    <div class="card-body">

        <s:form acceptcharset="UTF-8" theme="bootstrap"
                cssClass="form-vertical" method="post" action="persistMotorista">

            <div class="">



                <div class="row">
                    <div class="col-4">
                        <label style="padding-top: 0px">Categoria</label>
                    </div>
                    <div class="col-1">
                        <label style="padding-left: 72px;">Status</label>
                    </div>
                    <div class="col-3">
                        <label style="padding-left: 90px;">Data de envio</label>
                    </div>
                    <div class="col-1" style="margin-left: -39px;">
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
                                                onClick="exibirFoto('${caminho}')">${nome}<img
                                                    src="../layout/img/seta_baixo_cinza.svg" class="setaBaixo"></a>
                                            <div class="dropdown-menu"
                                                 aria-labelledby="navbarDropdownMenuLink">
                                                <a class="dropdown-item" onClick="mudancaStatus(${id}, true)">APROVADO
                                                    <img src="../layout/img/aprovado_icon.svg">
                                                </a> <a class="dropdown-item">PENDENTE <img
                                                        src="../layout/img/pendente_icon.svg">
                                                </a> <a class="dropdown-item" style="border-bottom: none;"
                                                        onClick="mudancaStatusBack(${id}, false)" data-toggle="modal"
                                                        href="#deleteModal">REPROVADO <img
                                                        src="../layout/img/reprova_icon.svg">
                                                </a>
                                            </div></li>
                                    </ul>
                                </div>
                            </nav>




                            <div class="col-1" style="padding-left: 0px">
                                <div class="form-control">
                                    <img id="img_status_${id}"
                                         style="margin-left: 2px; width: 20px;"
                                         <s:if test="aprovado==true">											
                                             src="../layout/img/aprovado_icon.svg" </s:if>
                                         <s:elseif test="aprovado==false">
                                             <s:set var="testo" value="0"></s:set> src="../layout/img/reprova_icon.svg" </s:elseif>
                                         <s:else> <s:set var="testo" value="0"></s:set>	
                                             src="../layout/img/pendente_icon.svg"</s:else>>
                                    </div>
                                </div>

                                <div class="col-3">
                                    <div class="row">
                                    <s:textfield name="enviado_at" readonly="true" />
                                </div>
                            </div>

                            <div class="col-1">
                                <div class="form-control">
                                    <a class="fa fa-search-plus" aria-hidden="true"
                                       style="border-bottom: none;" onClick="mostrarComentario(${id})"
                                       data-toggle="modal" href="#comentModal"></a>
                                </div>
                            </div>



                        </div>
                    </s:iterator>
                </div>
                <div class="card-right">
                    <div class="row">
                        <div class="doc-motorista" id="doc-motorista">
                            <a class="doc-visualizer" type="button" id="fancyBoxDoc" class=""
                               onclick="document.getElementById('frame').click()"><img
                                    src="../layout/img/zoom_in.svg">Ver Documento </a> <a
                                href="${caminho}" data-fancybox="images" id="frame"><img
                                    id="framePhoto" src="${caminho}" /> </a>
                        </div>
                    </div>



                </div>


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
                            foi reprovado:</div>
                        <textarea id="story" name="story" rows="5" cols="33"
                                  style="height: 121px; border: 3px solid #00000024;"></textarea>
                        <div class="modal-footer">
                            <button data-dismiss="modal" class="btn btn-secondary"
                                    type="button">Cancelar</button>
                            <button class="btn btn-warning" type="button"
                                    onclick="redirecionar()">Enviar</button>
                        </div>
                    </div>
                </div>
            </div>

            <div class="modal fade" id="comentModal" tabindex="-1" role="dialog"
                 aria-labelledby="myModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-sm">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h4 class="modal-title">Hist&oacute;rico de
                                reprova&ccedil;&atilde;o</h4>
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

    <s:param name="scripts">
        <script type="text/javascript" src="../motorista/js/script.js"></script>
        <script type="text/javascript"
        src="../motorista/js/script_pagination.js"></script>
        <script type="text/javascript">


                                        let comentarios = []
                                        let comentario = {}
                                        let html = ''
                                        console.log(${documentoComentario.size()} + "asd")
            <s:iterator value="documentoComentario">
                                        comentario = {}
                                        comentario.documento_id = "${documento.id}"
                                        comentario.comentario = "${comentario}"
                                        comentario.created_at = "${created_at}"
                                        comentarios.push(comentario)
            </s:iterator>
                                        console.log(comentarios)
                                        pegar(comentarios)

        </script>


    </s:param>

</compress:html>