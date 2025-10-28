<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<script src="https://assets.pagseguro.com.br/checkout-sdk-js/rc/dist/browser/pagseguro.min.js"></script>
<script>
    const card = PagSeguro.encryptCard({
        publicKey: `${pagbankCardEncrypt.publicKey}`,
        holder: `${pagbankCardEncrypt.holder}`,
        number: `${pagbankCardEncrypt.number}`,
        expMonth: `${pagbankCardEncrypt.expMonth}`,
        expYear: `${pagbankCardEncrypt.expYear}`,
        securityCode: `${pagbankCardEncrypt.securityCode}`
    });

    const data = new FormData();
    data.append('ecs', card.encryptedCard);
    data.append('uuid', '${pagbankCardEncrypt.uuid}');
    const options = {
        method: 'POST',
        body: data
    };
    const url = 'http://localhost:8080/Tupi/web/encryptCardStorePagbank';
    fetch(url, options)
        .then(response => {
            if (!response.ok) {
                throw new Error('Erro ao fazer a requisição: ' + response.status);
            }
            return response.json();
        })
        .then(data => {
            console.log('Resposta recebida:', data);
        })
        .catch(error => {
            console.error('Erro durante a requisição:', error);
        });
</script>
