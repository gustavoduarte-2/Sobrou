update categoria set cor = case nome
    when 'Mercado' then '#3ddc84'
    when 'Comida' then '#ffb14a'
    when 'Transporte' then '#7c83ff'
    when 'Casa' then '#c9a6ff'
    when 'Contas' then '#ff7a6b'
    when 'Estudos' then '#5fd3f3'
    when 'Lazer' then '#ff7ab8'
    when 'Saúde' then '#ff9d8f'
    when 'Compras' then '#e1fd32'
    when 'Salário' then '#3ddc84'
    when 'Freela' then '#7c83ff'
    else '#9a9fb0'
end;
