CREATE VIEW vw_passagers_in_trip AS
(

SELECT passageiro.id,
       pessoa.nome,
       pessoa.cpf,
       passageiro_viagem.embarcou,
       passageiro_viagem.desembarcou,
       passageiro.pushid,
       passageiro_viagem.paramim,
       pe.id     AS parada_embarque_id,
       pe.nome   AS parada_embarque,
       pd.id     AS parada_desembarque_id,
       pd.nome   AS parada_desembarque,
       viagem.id AS viagem_id

FROM passageiro_viagem
         INNER JOIN viagemparada vpe ON vpe.id = passageiro_viagem.paradaembarque_id
         INNER JOIN viagemparada vpd ON vpd.id = passageiro_viagem.paradadesembarque_id
         INNER JOIN viagem ON viagem.id = vpe.viagem_id AND viagem.id = vpd.viagem_id
         INNER JOIN passageiro ON passageiro.id = passageiro_viagem.passageiro_id
         INNER JOIN pessoa ON pessoa.id = passageiro.pessoa_id
         INNER JOIN passagem ON passagem.id = passageiro_viagem.passagem_id
         INNER JOIN parada pe ON pe.id = vpe.parada_id
         INNER JOIN parada pd ON pd.id = vpd.parada_id

WHERE passageiro_viagem.cancelou = FALSE
  AND passagem.pago = TRUE

UNION

SELECT passageiro.id,
       passageironaocadastrado.nome,
       passageironaocadastrado.documento,
       passageiro_viagem.embarcou,
       passageiro_viagem.desembarcou,
       NULL,
       FALSE,
       pe.id     AS parada_embarque_id,
       pe.nome   AS parada_embarque,
       pd.id     AS parada_desembarque_id,
       pd.nome   AS parada_desembarque,
       viagem.id AS viagem_id
FROM passageiro_viagem
         INNER JOIN viagemparada vpe ON vpe.id = passageiro_viagem.paradaembarque_id
         INNER JOIN viagemparada vpd ON vpd.id = passageiro_viagem.paradadesembarque_id
         INNER JOIN viagem ON viagem.id = vpe.viagem_id AND viagem.id = vpd.viagem_id
         INNER JOIN passageironaocadastrado ON passageironaocadastrado.passageiroviagem_id = passageiro_viagem.id
         INNER JOIN passageiro ON passageiro.id = passageiro_viagem.passageiro_id
         INNER JOIN passagem ON passagem.id = passageiro_viagem.passagem_id
         INNER JOIN parada pe ON pe.id = vpe.parada_id
         INNER JOIN parada pd ON pd.id = vpd.parada_id

WHERE passageiro_viagem.cancelou = FALSE
  AND passagem.pago = TRUE
    )