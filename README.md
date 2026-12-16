# Mack Beach

App de treino gamificado da dupla de vôlei de praia rumo ao campeonato de 2027.

Site estático (GitHub Pages) com sincronização pelo Firebase Firestore.
A configuração do Firebase fica em `firebase-config.js`. Enquanto ela estiver `null`, o app funciona só no aparelho.

No iPhone: abra o link no Safari → Compartilhar → Adicionar à Tela de Início.

## Android

`mack-beach.apk` é um app Android que abre o site acima e manda os lembretes como notificação do celular, mesmo com o app fechado.
O código fica em `android/` e é compilado com `android/build.sh`, sem Gradle.
Como o app carrega o site, as mudanças no site chegam ao app sozinhas, sem precisar instalar o APK de novo.
