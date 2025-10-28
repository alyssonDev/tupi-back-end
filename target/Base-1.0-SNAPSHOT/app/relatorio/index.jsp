<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
            <style type="text/css">
                .btn-expand {
                    border-radius: 50%;
                    width: 30px;
                    height: 30px;
                    background-color: white;
                    border-color: #ccc;
                }

                .odd {
                    background-color: rgba(0,0,0,.075);
                }

                .card-header {
                    font-size: 24px;
                }

                .label-back_icon {
                    padding-left: 20px;
                }

                .card {
                    padding-top: 10px;
                    display: block;
                }

                form {
                    margin-top: 20px;
                    margin-bottom: 20px;
                }
            </style>
        </s:param>
    </s:include>

    <section class="card shadow-sm">

        <h1>Relatório financeiro de viagens por motorista</h1>

        <s:form acceptcharset="UTF-8" method="post" action="listRelatorios" theme="bootstrap" cssClass="hidden-print">
            <div class="row">
                <div class="col-lg-3">
                    <s:date name="inicio" format="yyyy-MM-dd" var="i" />
                    <s:textfield label="De" name="inicio" required="true" type="date" value="%{i}" />
                </div>
                <div class="col-lg-3">
                    <s:date name="fim" format="yyyy-MM-dd" var="f" />
                    <s:textfield label="Até" name="fim"  required="true" type="date" value="%{f}" />
                </div>
                <div class="col-lg-6">
                    <s:select label="Motorista" name="motorista.id" list="motoristas" listKey="id" listValue="pessoa.nome" cssClass="select2" emptyOption="true" />
                </div>
            </div>
            <div class="row">
                <div class="offset-lg-10 col-lg-2">
                    <div>
                        <button type="submit" class="btn btn-primary btn-block">
                            <i class="fas fa-search"></i>
                            pesquisar
                        </button>
                    </div>
                </div>
            </div>
        </s:form>


        <a href="javascript: window.print();" class="btn btn-outline-secondary btn-sm hidden-print">
            <i class="fas fa-print"></i>
            Imprimir
        </a>
        
        <s:set var="hasMotorista" value="false" />
        <s:if test="motorista != null">
            <h4>
                <span style="font-size: 11px; color: black; font-weight: bold">MOTORISTA</span><br/>
                ${motorista.pessoa.nome}
            </h4>
            <p>${motorista.veiculo.placa} - ${motorista.veiculo.modelo}</p>
            <s:set var="hasMotorista" value="true" />
        </s:if>



        <div class="table-responsive">
            <table class="table table-hover">
                <thead>
                    <tr>
                        <th colspan="2">In&iacute;cio da viagem</th>
                        <th>Percurso</th>
                            <s:if test="#hasMotorista == false">
                            <th>Motorista</th>
                            </s:if>
                        <th class="text-right">Passageiros</th>
                        <th class="text-right" style="width: 115px">Valor</th>
                        <th class="text-right" style="width: 115px">Estornos</th>
                        <th class="text-right" style="width: 115px">Total</th>
                    </tr>
                </thead>
                <tbody>
                    <s:set var="c_passagens" value="0" />
                    <s:set var="c_estorno" value="0" />
                    <s:set var="c_valor" value="0" />
                    <s:iterator value="viagens" status="s">
                        <tr class="${s.index % 2 == 0 ? "odd" : ""}">
                            <td>
                                <button onclick="expand(this)" data-id="${id}" type="button" class="btn btn-sm btn-white btn-expand hidden-print">
                                    <i class="fas fa-angle-up rotate-icon"></i>
                                </button>
                            </td>             
                            <td><s:date name="dateInicio" format="E dd/MM/yyyy HH:mm" /></td>
                            <td>
                                <strong>${rota.nome}</strong><br/>
                                <i class="fas fa-map-marker text-primary"></i> ${rota.inicio}<br/>
                                <i class="fas fa-map-marker-alt text-danger"></i> ${rota.fim}
                            </td>
                            <s:if test="#hasMotorista == false">
                                <td>
                                    ${motorista.pessoa.nome}<br/>
                                    ${motorista.veiculo.placa} - ${motorista.veiculo.modelo}
                                </td>
                            </s:if>
                            <td class="text-right">${financeiro.passagens}</td>
                            <td class="text-right">
                                <s:text name="format.moneyDecimal">
                                    <s:param value="financeiro.valor"/>
                                </s:text>
                            </td>
                            <td class="text-right text-danger">
                                -
                                <s:text name="format.moneyDecimal">
                                    <s:param value="financeiro.estorno"/>
                                </s:text>
                            </td>
                            <td class="text-right">
                                <s:text name="format.moneyDecimal">
                                    <s:param value="financeiro.valor - financeiro.estorno"/>
                                </s:text>
                            </td>
                        </tr>
                        <tr style="display:none" id="passagens-${id}">
                            <td colspan="${hasMotorista ? 7 : 8}">
                                <s:if test="financeiro.passagems.size() > 0">

                                    <table class="table">
                                        <tr>
                                            <th>ID</th>
                                            <th style="width: 150px">Compra</th>
                                            <th style="width: 115px">Valor</th>
                                            <th style="width: 150px">Estorno</th>
                                            <th style="width: 115px">Valor</th>
                                        </tr>
                                        <s:iterator value="financeiro.passagems"> 
                                            <tr>
                                                <td>${idCobranca}</td>
                                                <td>
                                                    <s:date name="dataPagamento" format="dd/MM/yyyy HH:mm" />
                                                    <a href="${comprovante}" target="_blank" class="pull-right">
                                                        <i class="fas fa-external-link-alt"></i>
                                                    </a>
                                                </td>
                                                <td class="text-right">
                                                    <s:text name="format.moneyDecimal">
                                                        <s:param value="valor"/>
                                                    </s:text>
                                                </td>
                                                <td>
                                                    <s:if test="dataEstorno != null">
                                                        <s:date name="dataEstorno" format="dd/MM/yyyy HH:mm" />
                                                        <a href="${comprovanteEstorno}" target="_blank" class="pull-right">
                                                            <i class="fas fa-external-link-alt"></i>
                                                        </a>
                                                    </s:if>
                                                </td>
                                                <td class="text-right text-danger">
                                                    <s:if test="estorno > 0">
                                                        <s:text name="format.moneyDecimal">
                                                            <s:param value="estorno"/>
                                                        </s:text>
                                                    </s:if>
                                                </td>
                                            </tr>
                                        </s:iterator>
                                    </table>
                                </s:if>
                                <s:else>
                                    <p class="text-danger"><strong>Nenhuma passagem gerada para essa viagem.</strong></p>
                                </s:else>
                            </td>
                        </tr>

                        <s:set var="c_passagens" value="#c_passagens + financeiro.passagens" />
                        <s:set var="c_estorno" value="#c_estorno + financeiro.estorno" />
                        <s:set var="c_valor" value="#c_valor + financeiro.valor" />
                    </s:iterator>
                    <tr>
                        <th colspan="${hasMotorista ? 3 : 4}">TOTALIZA&Ccedil;&Atilde;O</th>
                        <th class="text-right">${c_passagens}</th>
                        <th class="text-right">
                            <s:text name="format.moneyDecimal">
                                <s:param value="c_valor"/>
                            </s:text>
                        </th>
                        <th class="text-right text-danger">
                            -
                            <s:text name="format.moneyDecimal">
                                <s:param value="%{c_estorno}"/>
                            </s:text>
                        </th>
                        <th class="text-right">
                            <s:text name="format.moneyDecimal">
                                <s:param value="#c_valor - #c_estorno"/>
                            </s:text>
                        </th>
                    </tr>
                    <tr>
                        <th colspan="${hasMotorista ? 6 : 7}">
                            Comiss&atilde;o 
                            <s:text name="format.percent">
                                <s:param value="precoBase.percentualCobradoCorrida" />
                            </s:text>
                        </th>
                        <th class="text-right">
                            <s:text name="format.moneyDecimal">
                                <s:param value="(#c_valor - #c_estorno) / 100 * precoBase.percentualCobradoCorrida" />
                            </s:text>
                        </th>
                    </tr>
                </tbody>
            </table>
        </div>
    </section>


    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript">
                function expand(data) {
                    let id = $(data).data("id");
                    let display = $("#passagens-" + id).css("display");
                    if (display === "none") {
                        $("#passagens-" + id).slideDown(0, function () {
                            $(data).css("transform", "rotate(180deg)");
                        });
                    } else {
                        $("#passagens-" + id).slideUp(0, function () {
                            $(data).css("transform", "rotate(0deg)");
                        });
                    }
                }
            </script>
        </s:param>
    </s:include>


</compress:html>