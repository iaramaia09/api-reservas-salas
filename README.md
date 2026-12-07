# API de reservas de salas

Projeto Maven com Spring Boot 2.7.18 para Java 16 e PostgreSQL. O Maven Wrapper baixa o Maven no primeiro uso.

## Banco e execução

Se o PostgreSQL local estiver parado, inicie-o pelo gerenciador da sua instalação ou execute `pg_ctl -D /caminho/do/diretorio-de-dados -l postgres.log start` para um cluster já inicializado. Em seguida, crie um usuário e um banco vazio. Ajuste o usuário administrador `postgres` conforme sua instalação.

```sh
createuser -h localhost -U postgres --pwprompt reservas
createdb -h localhost -U postgres -O reservas reservas
```

Preencha as variáveis com o endereço e as credenciais do banco. Use a senha definida no comando `createuser`.

```sh
export DB_URL='jdbc:postgresql://localhost:5432/reservas'
export DB_USER='reservas'
read -r -s DB_PASSWORD
export DB_PASSWORD
./mvnw spring-boot:run
```

O Flyway aplica V1 (salas) e V2 (reservas) na inicialização. O Hibernate valida o schema. Para gerar o JAR, execute `./mvnw package`.

## Teste com curl

Execute os exemplos em outro terminal, com o banco inicialmente vazio. Use os identificadores retornados no cadastro se forem diferentes de `1`.

```sh
api=http://localhost:8080
curl -i "$api/status"
curl -i "$api/salas"

curl -i -u avaliador:senai123 -H 'Content-Type: application/json' \
  -d '{"nome":"Sala de Reuniões 1","localizacao":"Bloco A","capacidade":12,"ativa":true}' \
  "$api/salas"
curl -i -u avaliador:senai123 "$api/salas"
curl -i -u avaliador:senai123 "$api/salas/1"

reserva='{"responsavel":"Maria da Silva","emailResponsavel":"maria@example.com","quantidadeParticipantes":10,"dataHoraInicio":"2026-12-10T14:00:00","dataHoraFim":"2026-12-10T16:00:00","finalidade":"Planejamento","salaId":1}'
curl -i -u avaliador:senai123 -H 'Content-Type: application/json' -d "$reserva" "$api/reservas"
curl -i -u avaliador:senai123 -H 'Content-Type: application/json' -d "$reserva" "$api/reservas"
curl -i -u avaliador:senai123 "$api/reservas?salaId=1&status=AGENDADA"
curl -i -u avaliador:senai123 "$api/reservas/1"
curl -i -u avaliador:senai123 -X PUT -H 'Content-Type: application/json' -d "$reserva" "$api/reservas/1"
curl -i -u avaliador:senai123 -X PATCH "$api/reservas/1/cancelamento"
curl -i -u avaliador:senai123 -X PATCH "$api/reservas/1/cancelamento"
curl -i -u avaliador:senai123 -H 'Content-Type: application/json' -d "$reserva" "$api/reservas"
```

Os cadastros retornam `201` com `Location`. Consultas, atualização e cancelamento bem-sucedidos retornam `200`. Validações retornam `400`, falhas de autenticação retornam `401`, recursos inexistentes retornam `404` e conflitos de horário ou de estado retornam `409`.
