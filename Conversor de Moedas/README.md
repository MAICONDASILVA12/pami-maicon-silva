# Conversor de Moedas (React Native + Expo)

Aplicativo mobile criado com **React Native** e **Expo**, inspirado no tutorial [CRIANDO APLICATIVOS iPhone e Android DO ZERO](https://www.youtube.com/watch?v=a8YvzTXft9c) (DevClub).

## Funcionalidades

- Conversão de moedas em tempo real via API pública `https://open.er-api.com/v6/latest/{base}` (sem necessidade de chave de API)
- Suporte a 10 moedas (`USD`, `BRL`, `EUR`, `GBP`, `JPY`, `CAD`, `AUD`, `CHF`, `ARS`, `CNY`) com bandeira, código e nome
- Botão para inverter rapidamente as moedas de origem e destino
- Aceita vírgula (`,`) ou ponto (`.`) como separador decimal
- Exibição da taxa unitária de câmbio e horário da última atualização

## Como rodar no Android

1. Instale as dependências (se ainda não estiverem instaladas):
   ```bash
   npm install
   ```
2. Inicie o servidor Expo:
   ```bash
   npx expo start
   ```
3. Escaneie o QR Code com o aplicativo **Expo Go** no seu celular Android (ou pressione `a` para abrir no Emulador Android).

## Testes

```bash
npm test
```
