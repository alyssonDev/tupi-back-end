<%-- 
    Document   : ra
    Created on : 21 de mai. de 2022, 16:07:22
    Author     : links
--%>
<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true" enabled="true">

    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
            <style>
                .header {
                    position: fixed;
                    top: 0;
                    z-index: 1;
                    width: 100%;
                    background-color: #f1f1f1;
                }

                .header h2 {
                    text-align: center;
                }

                .progress-container {
                    width: 100%;
                    height: 8px;
                    background: #ccc;
                }

                .progress-bar {
                    height: 8px;
                    background: #035efc;
                    width: 0%;
                }

                main {
                    margin-top: 20px;
                }

                label {
                    font-weight: bold;
                }
            </style>
        </s:param> 
    </s:include>

    <div class="header">
        <div class="progress-container">
            <div class="progress-bar" id="myBar"></div>
        </div>  
    </div>

    <main class="container">
        <h1>Ol&aacute; ${motorista.pessoa.nome}</h1>
        <p>${motorista.veiculo.placa} - ${motorista.veiculo.modelo}</p>

        <s:form theme="bootstrap" method="post" action="weeklyEarningsReport">
            <input type="hidden" name="token" value="${param.token}" />
            <s:textfield label="Selecione a semana" type="week" name="week" id="week" required="true" />
        </s:form>

        <br />

        <h4>
            <span style="font-size: 11px">DE:</span><br/>
            <s:date name="inicio" format="E dd/MM/yyyy" />
            <br/>
            
            <span style="font-size: 11px">AT&Eacute;:</span><br/>
            <s:date name="fim" format="E dd/MM/yyyy" />
        </h4>

        <p class="text-center">Verifique seus ganhos</p>

        <table class="table table-hover table-striped">
            <tbody>
                <s:set var="c_passagens" value="0" />
                <s:set var="c_estorno" value="0" />
                <s:set var="c_valor" value="0" />

                <s:set var="dt" value="" />
                <s:set var="count" value="0" />

                <s:iterator value="viagens" status="s">
                    <s:date name="dateInicio" format="E dd/MM/yyyy" var="fmData" />
                    <s:if test="#fmData != #dt">
                        <tr>
                            <td class="fw-bold text-uppercase fs-4"><s:date name="dateInicio" format="E dd/MM/yyyy" /></td>
                        </tr>
                        <s:set var="count" value="0" />
                    </s:if>
                    <s:set var="dt" value="fmData" />
                    <s:set var="count" value="#count +1" />


                    <tr> 
                        <td>
                            <span class="badge text-bg-dark float-end">${count}</span>
                            <p class="text-break">${rota.nome}</p>
                            <table class="table">
                                <tr>
                                    <td>Passageiros</td>
                                    <td class="text-end">${financeiro.passagens}</td>
                                </tr>
                                <tr>
                                    <td>Valor da corrida</td>
                                    <td class="text-end">
                                        <s:text name="format.moneyDecimal">
                                            <s:param value="financeiro.valor"/>
                                        </s:text>
                                    </td>
                                </tr>
                                <tr class="table-danger">
                                    <td>Estornos</td>
                                    <td class="text-end text-danger">
                                        -
                                        <s:text name="format.moneyDecimal">
                                            <s:param value="financeiro.estorno"/>
                                        </s:text>
                                    </td>
                                </tr>
                                <tr>
                                    <td>Total</td>
                                    <td class="text-end">
                                        <s:text name="format.moneyDecimal">
                                            <s:param value="financeiro.valor - financeiro.estorno"/>
                                        </s:text>
                                    </td>
                                </tr>
                                <tr class="table-primary fw-bolder">
                                    <td>
                                        Minha parte
                                    </td>
                                    <td class="text-end">
                                        <s:text name="format.moneyDecimal">
                                            <s:param value="(financeiro.valor - financeiro.estorno) / 100 * precoBase.percentualCobradoCorrida" />
                                        </s:text>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>

                    <s:set var="c_passagens" value="#c_passagens + financeiro.passagens" />
                    <s:set var="c_estorno" value="#c_estorno + financeiro.estorno" />
                    <s:set var="c_valor" value="#c_valor + financeiro.valor" />
                </s:iterator>
                <tr class="table-success">
                    <td>
                        <span class="badge text-bg-dark float-end">FIM</span>
                        <p class="text-break fw-bolder">TOTAL</p>
                        <table class="table">
                            <tr>
                                <td>Passagens</td>
                                <td class="text-end">${c_passagens}</td>
                            </tr>
                            <tr>
                                <td>Total arrecadado</td>
                                <td class="text-end">
                                    <s:text name="format.moneyDecimal">
                                        <s:param value="c_valor"/>
                                    </s:text>
                                </td>
                            </tr>
                            <tr class="table-danger">
                                <td>Total estorno</td>
                                <td class="text-end text-danger">
                                    -
                                    <s:text name="format.moneyDecimal">
                                        <s:param value="%{c_estorno}"/>
                                    </s:text>
                                </td>
                            </tr>
                            <tr>
                                <td>Total final</td>
                                <td class="text-end">
                                    <s:text name="format.moneyDecimal">
                                        <s:param value="#c_valor - #c_estorno"/>
                                    </s:text>
                                </td>
                            </tr>
                            <tr class="table-primary fw-bolder">
                                <td>Minha parte</td>
                                <td class="text-end">
                                    <s:text name="format.moneyDecimal">
                                        <s:param value="(#c_valor - #c_estorno) / 100 * precoBase.percentualCobradoCorrida" />
                                    </s:text>
                                </td>
                            </tr>
                        </table>
                    </td>
                </tr>
            </tbody>
        </table>

    </main>


    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript">
                $(function () {
                    $("#week").on("change", function () {
                        $("form").submit();
                    });
                    var currentWeek = `${param.week}`;


                    let now = new Date();
                    let startDate = new Date(now.getFullYear(), 0, 1);
                    let days = Math.floor((now - startDate) / (24 * 60 * 60 * 1000));
                    let weekNumber = String(Math.ceil(days / 7)).padStart(2, '0');

                    if (currentWeek.length === 0) {
                        currentWeek = now.getFullYear() + '-W' + weekNumber;
                    }
                    $("#week").val(currentWeek);

                });

                window.onscroll = function () {
                    scrollProgress();
                };

                function scrollProgress() {
                    var winScroll = document.body.scrollTop || document.documentElement.scrollTop;
                    var height = document.documentElement.scrollHeight - document.documentElement.clientHeight;
                    var scrolled = (winScroll / height) * 100;
                    document.getElementById("myBar").style.width = scrolled + "%";
                }
            </script>
        </s:param> 
    </s:include>
</compress:html>


