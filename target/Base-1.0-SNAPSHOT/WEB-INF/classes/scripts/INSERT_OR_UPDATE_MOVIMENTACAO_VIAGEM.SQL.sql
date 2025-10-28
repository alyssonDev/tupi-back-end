CREATE OR REPLACE FUNCTION INSERT_OR_UPDATE_MOVIMENTACAO_VIAGEM(POSICAO varchar, ID bigint) RETURNS int AS $$
DECLARE
	movimentacao varchar;
	fore varchar[];
begin
	EXECUTE 'SELECT viagem.geomovimentacao FROM viagem WHERE ID='||id INTO movimentacao;
	
if movimentacao IS NOT NULL AND LENGTH(movimentacao)>0 THEN
movimentacao:=substr(movimentacao,2, LENGTH(movimentacao)-2);
movimentacao:=movimentacao||',"'||POSICAO||'"';
movimentacao:=REPLACE(movimentacao,'"','''');
EXECUTE 'UPDATE viagem SET geomovimentacao =CAST(ARRAY['||movimentacao||'] AS POINT[]) WHERE id='||id;

ELSE
	EXECUTE 'UPDATE viagem SET geomovimentacao =CAST(ARRAY['''||posicao||'''] AS POINT[]) WHERE id='||id;
end if;
return 1;
end;
$$ LANGUAGE PLPGSQL
