<%@taglib prefix="s" uri="/struts-tags" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true">


    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-striped table-advance table-hover">
                <thead>
                <tr>
                    <th>Nome</th>
                    <th>CPF</th>
                    <th>Data da solicita&ccedil;&atilde;o</th>
                    <th>Status</th>
                    <th class="text-right">A&ccedil;&otilde;es</th>
                </tr>
                </thead>
                <tbody>
                <s:iterator value="motoristasSolicitantes">
                    <tr>
                        <td>${pessoa.nome}</td>
                        <td>${pessoa.cpfFormat}</td>
                        <td><s:date name="dateCadastro" format="E dd/MM/yyyy"/></td>
                        <td class="text-center">Aguardando verificação</td>
                        <td class="text-right-acoes">

                            <div class="dropdown-passageiro">
                                <a type="button" id="dropdownMenuButton" data-toggle="dropdown"
                                   aria-haspopup="true" aria-expanded="false"><img
                                        src="../layout/img/seta_p_baixo.svg"></a>
                                <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

                                    <a class="dropdown-item-small"
                                       onclick="window.location = 'prepareMotoristaSolicitante?motorista.id=${id}'">Analisar documentos<img class="img-config"
                                                                                                                                            src="../layout/img/analiseDoc_icon.svg">
                                    </a>
                                </div>
                            </div>

                        </td>

                    </tr>
                </s:iterator>
                </tbody>
            </table>
        </div>
    </div>


</compress:html>