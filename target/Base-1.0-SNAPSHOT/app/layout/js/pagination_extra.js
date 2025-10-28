/**
 *  Funçao cria paginação a partir de parametros em um array.
 *  JSON
 *  @param parametros JSON Object
 */
var paginate = {
    create: function (parametros) {
//    setCookie("lastSearch", JSON.stringify(parametros));

        var self = parametros.url;

        var HTML = "";
        var paginas = parseInt(parametros.paginas, 10);
        var atual = parseInt(parametros.atual, 10);

        var params = "";
        params += "&consultaRelatorio.limiteResultados=" + parametros.limite;
        params += "&consultaRelatorio.operador=" + parametros.operador;
        params += "&consultaRelatorio.campo=" + parametros.campo;
        params += "&consultaRelatorio.valor=" + parametros.valor;

        if (parametros.dataIniciar !== undefined && parametros.dataInicial !== null) {
            params += "&consultaRelatorio.dataInicial=" + parametros.dataInicial;
            params += "&consultaRelatorio.dataFinal=" + parametros.dataFinal;
        }

        if (parametros.filtro !== undefined && parametros.filtro !== null) {
            params += "&" + parametros.filtro;
        }

        if (parametros.conversao !== undefined && parametros.conversao !== null) {
            params += "&consultaRelatorio.conversao=" + parametros.conversao;
        }

        if (parametros.ordem !== undefined && parametros.ordem !== null) {
            params += "&consultaRelatorio.ordem=" + parametros.ordem;
        }

        if (atual > 1) {
            var menos = atual - 1;
            var url = self + "?consultaRelatorio.paginaAtual=" + menos + params;
            var url1 = self + "?consultaRelatorio.paginaAtual=1" + params;
            HTML += "<li class=\"page-item\"><a href=\"" + url1 + "\" class=\"page-link\">Primeira</a></li>" +
                    "<li class=\"page-item\"><a href=\"" + url + "\" class=\"page-link\">Anterior</a></li>";
        }
        if (atual < 9) {
            ini = 1;
            fim = 10;
        } else {
            ini = atual - 4;
            fim = atual + 4;
        }
        for (var i = 1; i <= paginas; i++) {

            if (i !== atual) {
                if ((i >= ini) && (i <= fim)) {
                    url = self + "?consultaRelatorio.paginaAtual=" + i + params;
                    HTML += " <li class=\"page-item\"><a class=\"page-link\" href=\"" + url + "\">" + i + "</a></li> ";
                }

            } else {
                HTML += " <li class=\"active page-item\"><a class=\"page-link\" href=\"javascript:void(0);\">" + i + "</a></li>";
            }
        }
        if (atual < paginas) {
            mais = atual + 1;
            url = self + "?consultaRelatorio.paginaAtual=" + mais + params;
            url2 = self + "?consultaRelatorio.paginaAtual=" + paginas + params;
            HTML += " <li class=\"page-item\"><a class=\"page-link\" href=\"" + url + "\">Pr&oacute;xima</a></li>" +
                    "<li class=\"page-item\"><a class=\"page-link\" href=\"" + url2 + "\">&Uacute;ltima</a></li>";
        }

        $("ul#pagination").html(HTML);
    }
};