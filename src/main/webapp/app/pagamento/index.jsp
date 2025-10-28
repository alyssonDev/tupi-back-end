<%@taglib prefix="s" uri="/struts-tags" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
            <style>
                .logo-on {
                    width: auto;
                }

                .floats {
                    margin: 10px;
                    width: auto !important;
                    height: auto !important;
                    top: auto !important;
                    position: initial !important;
                }

                .row > .col:first-child {
                    font-weight: bold;
                }

                h6 {
                    margin-bottom: 0px;
                }
            </style>
        </s:param>
    </s:include>


    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Pagamentos</s:param>
    </s:include>

    <section class="card shadow-sm d-flex" style="height: auto">
        <div class="card-body">
            <div class="row mb-10">
                <div class="col-lg-6">
                    <div class="card-body floats">
                        <p class="logo-on text-center">Pagamentos - <s:date format="MMMM 'de' yyyy" name="currentDate"/></p>
                        <div style="padding: 16px">

                            <div class="row mb-10">
                                <div class="col">M&eacute;todo de pagamento:</div>
                                <div class="col text-right">Tranfer&ecirc;ncia banc&aacute;ria</div>
                            </div>
                            <div class="row mb-10">
                                <div class="col">Banco:</div>
                                <div class="col text-right">461 - ASAAS I.P S.A</div>
                            </div>
                            <div class="row mb-10">
                                <div class="col">Ag&ecirc;ncia:</div>
                                <div class="col text-right">0001</div>
                            </div>
                            <div class="row">
                                <div class="col">Conta:</div>
                                <div class="col text-right">1551166-0</div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card-body floats">
                        <p class="logo-on text-center">Detalhes - <s:date format="MMMM 'de' yyyy" name="currentDate"/></p>
                        <div style="padding: 16px">
                            <div class="row mb-10">
                                <div class="col">Valor base:</div>
                                <div class="col text-right">
                                    <s:text name="format.money">
                                        <s:param value="precoBase.precoViagem"/>
                                    </s:text>
                                </div>
                            </div>
                            <div class="row mb-10">
                                <div class="col">Dist&acirc;ncia base:</div>
                                <div class="col text-right">
                                    <s:text name="format.money">
                                        <s:param value="precoBase.precoQuilometroRodado"/>
                                    </s:text>
                                </div>
                            </div>
                            <div class="row mb-10">
                                <div class="col">Tempo base:</div>
                                <div class="col text-right">
                                    <s:text name="format.money">
                                        <s:param value="precoBase.precoMinutoRodado"/>
                                    </s:text>
                                </div>
                            </div>
                            <hr/>
                            <div class="row mb-10">
                                <div class="col">Viagens:</div>
                                <div class="col text-right">${pagamentos.viagens}</div>
                            </div>
                            <div class="row mb-10">
                                <div class="col">Valores bruto:</div>
                                <div class="col text-right">
                                    <s:text name="format.money">
                                        <s:param value="pagamentos.valores"/>
                                    </s:text>
                                </div>
                            </div>
                            <div class="row mb-10">
                                <div class="col">Motorista:</div>
                                <div class="col text-right">${pagamentos.motoristas}</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row">
                <div class="col-lg-6">
                    <div class="card-body floats">
                        <p class="logo-on text-center">Viagens - <s:date format="MMMM 'de' yyyy" name="currentDate"/></p>
                        <div id="chart_div"></div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card-body floats">
                        <p class="logo-on text-center">Recebidos - <s:date format="MMMM 'de' yyyy" name="currentDate"/></p>
                        <div id="donut_single"></div>
                        <div class="row">
                            <div class="col text-center">
                                <h6>
                                    VALOR DAS VIAGENS
                                </h6>
                                <p class="bold">
                                    <s:if test="pagamentos.valores > 0">
                                        <s:text name="format.money">
                                            <s:param value="pagamentos.valores"/>
                                        </s:text>
                                    </s:if>
                                    <s:else>
                                        R$ 0,00
                                    </s:else>
                                </p>
                            </div>
                            <div class="col text-center">
                                <h6>
                                    TAXA DO TUPI
                                </h6>
                                <p class="bold">
                                    <s:text name="format.money">
                                        <s:param value="pagamentos.valores * precoBase.percentualCobradoCorrida / 100.0"/>
                                    </s:text>
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

        </div>
    </section>

    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript" src="https://www.gstatic.com/charts/loader.js"></script>
            <script type="text/javascript">
                google.charts.load('current', {
                    'packages': ['corechart', 'bar']
                });
                google.charts.setOnLoadCallback(drawCharts);

                function parseDecimal(number) {
                    return parseFloat(number.replace(',', '.'));
                }

                function drawCharts() {
                    recebidos();
                    viagens();
                }

                function recebidos() {
                    let data = google.visualization.arrayToDataTable([
                        ['Grupo', 'Valores (R$)'],
                        ['Valor Bruto Arrecadado', parseDecimal("<s:property value="pagamentos.valores"/>")],
                        ['Taxa TUPI', parseDecimal("<s:property value="pagamentos.valores * precoBase.percentualCobradoCorrida / 100.0" />")]
                    ]);
                    let options = {
                        height: 400,
                        pieHole: 0.7,
                        pieSliceTextStyle: {
                            color: 'black',
                        },
                        legend: 'none',
                        colors: ['#2a7ac2', '#e57c04']
                    };
                    let chart = new google.visualization.PieChart(document.getElementById('donut_single'));
                    chart.draw(data, options);
                }

                function viagens() {
                    let data = new google.visualization.arrayToDataTable([
                        ['Motoristas', 'Ganhos']
                        <s:iterator value="pagamentos.ganhosMotoristas" status="i">
                        <s:if test="#i.count < 6">
                        , ["<s:property value="motorista.pessoa.nome"/>", parseDecimal("<s:property value="ganhos" />")]
                        </s:if>
                        </s:iterator>
                    ]);

                    let options = {
                        height: 500,
                        legend: {position: 'none'},
                        chart: {
                            title: 'Maiores ganhor por motorista',
                            subtitle: 'Rank dos 6 melhores motoristas da plataforma'
                        },
                        axes: {
                            x: {
                                0: {side: 'top', label: 'Ganhos'}
                            }
                        },
                        bar: {groupWidth: "90%"},
                        colors: ['#2a7ac2', '#e57c04', '#07800d', '#ff0000', '#e57c04', '#e70dfd']
                    };


                    let container = document.getElementById('chart_div');
                    let chart = new google.visualization.ColumnChart(container);

                    let observer = new MutationObserver(setBorderRadius);
                    google.visualization.events.addListener(chart, 'ready', function () {
                        setBorderRadius();
                        observer.observe(container, {
                            childList: true,
                            subtree: true
                        });
                    });

                    function setBorderRadius() {
                        Array.prototype.forEach.call(container.getElementsByTagName('rect'), function (rect) {
                            if (parseFloat(rect.getAttribute('x')) > 0) {
                                rect.setAttribute('rx', 0);
                                rect.setAttribute('ry', 0);
                            }
                        });
                    }

                    chart.draw(data, google.charts.Bar.convertOptions(options));
                }
            </script>
        </s:param>
    </s:include>

</compress:html>