<%@taglib prefix="s" uri="/struts-tags" %>
<%@taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
            <style>
                #map {
                    width: 100%;
                }

                .card-reset {
                    padding-left: 0;
                    padding-right: 0;
                    margin-bottom: 0;
                }

                #form {
                    position: absolute;
                    z-index: 2;
                    width: 100%;
                    max-width: 1200px;
                }

                .block-selection {
                    -moz-user-select: none;
                    -webkit-user-select: none;
                    -ms-user-select: none;
                    user-select: none;
                    -o-user-select: none;
                }

                a.paradas {
                    color: white;
                    width: 160px;
                    display: block;
                    padding: 0px 10px;
                    text-align: center;
                }

                a.paradas:hover {
                    color: whitesmoke;
                }

                .dropdown-menu.show {
                    max-height: 400px;
                    overflow: auto;
                }
            </style>
        </s:param>
    </s:include>

    <s:include value="../layout/fragment/header_border_rota.jsp">
        <s:param name="title">Adicionar uma rota</s:param>
    </s:include>

    <section class="card card-reset">
        <div id="map"></div>

        <s:form action="persistRota" id="form" method="post" theme="bootstrap">
            <s:hidden name="rota.id"/>
            <div class="card-body block-selection" unselectable="on" onselectstart="return false;">
                <div class="card-body-back-icon">
                    <a href="listRota" class="btn btn-primary rounded-circle">
                        <i class="fas fa-arrow-left"></i>
                    </a>
                </div>
                <div class="card-body-back-icon">

                    <div class="row">
                        <div class="col-8">
                            <s:textfield label="Nome da rota" name="rota.nome" maxlength="100" required="true"/>
                        </div>
                        <div class="col-2">
                            <div class="form-group">
                                <label>&nbsp;</label>
                                <div>
                                    <button class="form-control" id="button_config" type="button">
                                        <img src="../layout/img/zoom_out_map_icon.svg" style="padding-right: 10px;"/>
                                        Centralizar
                                    </button>
                                </div>
                            </div>
                        </div>
                        <div class="col-2">
                            <div class="form-group">
                                <label>&nbsp;</label>
                                <div>
                                    <button onClick="verificarParadas(event)" class="btn btn-primary btn-block" id="shadow-save-bttn">
                                        Salvar rota
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="row mb-10">
                        <div class="col-5">
                            <input type="search" class="form-control dropdown-toggle" id="dropdownMenuButton" data-toggle="dropdown" placeholder="In&iacute;cio da rota" aria-haspopup="true" aria-expanded="false"/>
                            <div class="dropdown-menu" aria-labelledby="dropdownMenuButton" id="drop" style="padding: 0;"></div>
                        </div>
                        <div class="col-1">
                            <button class="form-control" id='button_iniciar' type="button">
                                <img src="../layout/img/gps_icon.svg"/>
                            </button>
                        </div>
                        <div class="col-5">
                            <input type="search" class="form-control dropdown-toggle" id="dropdownMenuButton2" data-toggle="dropdown" placeholder="Fim da rota" aria-haspopup="true" aria-expanded="false"/>
                            <div class="dropdown-menu" aria-labelledby="dropdownMenuButton" id="drop2" style="padding: 0;"></div>
                        </div>
                        <div class="col-1">
                            <button class="form-control" id="button_finalizar" type="button">
                                <img src="../layout/img/gps_icon.svg">
                            </button>
                        </div>
                    </div>

                    <div class="row mb-10">
                        <div class="col-5">
                            <input type="search" class="form-control dropdown-toggle" id="dropdownMenuButton3" data-toggle="dropdown" placeholder="Paradas na rota" aria-haspopup="true" aria-expanded="false"/>
                            <div class="dropdown-menu" aria-labelledby="dropdownMenuButton" id="drop3" style="padding: 0;"></div>
                        </div>
                        <div class="col-3">
                            <button class="form-control" id="button_parada" type="button">
                                <img src="../layout/img/gps_icon.svg" style="padding-right: 10px;">
                                Adicionar paradas
                            </button>
                        </div>
                    </div>

                </div>
            </div>
        </s:form>


        <div class="card-body">

            <h5>Paradas</h5>

            <table class="table table-striped table-condensed">
                <thead>
                <tr>
                    <th colspan="2" class="text-right">#</th>
                    <th>Coordenada</th>
                    <th>Nome</th>
                    <th class="text-right">A&ccedil;&otilde;es</th>
                </tr>
                </thead>
                <tbody>
                <s:iterator value="rota.paradas" status="i">
                    <tr id="parada-${id}">
                        <td class="text-center">
                            <s:if test="#i.count == rota.paradas.size()">
                                <i class="fas fa-circle" title="&Uacute;ltima parada"></i>
                            </s:if>
                            <s:elseif test="#i.count == 1">
                                <i class="far fa-circle" title="Primeira parada"></i>
                            </s:elseif>
                            <s:else>
                                <i class="fas fa-ellipsis-v" title="Parada"></i>
                            </s:else>
                        </td>
                        <td class="text-right">${i.count}</td>
                        <td>${latitude}, ${longitude}</td>
                        <td>${nome}</td>
                        <td class="text-right">
                            <button type="button" class="btn btn-sm btn-outline-danger" onclick="js_removeParada(${id}, '<s:property value="nome" escapeJavaScript="true"/>');">
                                <i class="fas fa-trash-alt"></i> excluir
                            </button>
                        </td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>

        </div>

    </section>
    <div id="panel" hidden></div>

    </section>


    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript" src="../rota/js/index.js?v=${currentDate}"></script>
            <script type="text/javascript" src="../rota/js/click_map.js?v=${currentDate}"></script>
            <script type="text/javascript" src="../rota/js/script.js?v=${currentDate}"></script>
            <script type="text/javascript">
                if ($.trim('${rota.id}').length > 0) {
                    let parada;
                    <s:iterator value="rota.paradas" status="incr">
                    paradas.push({
                        index: ${incr.index+1},
                        id: ${id},
                        latitude: ${latitude},
                        longitude:${longitude},
                        nome: "<s:property value="nome" escapeJavaScript="true"/>"
                    });
                    </s:iterator>
                    atualizarParadas();
                }
            </script>
        </s:param>
    </s:include>
</compress:html>