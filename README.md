# 🛒 Lista de Compras

App Android para planejar compras e acompanhar o gasto **em tempo real** no mercado.

## Funcionalidades

- **Várias listas** — crie, renomeie, duplique (ótimo para compras recorrentes) e exclua.
- **Check na hora da compra** — ao marcar um item ele vai para "No carrinho" e o **total soma automaticamente**.
- **Preço na hora** — se o item ainda não tem preço, ao marcar o app pergunta *"Quanto custou?"*.
- **Itens extras durante a compra** — adicione itens novos a qualquer momento; eles já entram no carrinho e ficam identificados como *extra*.
- **Quantidade e preço unitário** — aceita decimais (ex.: `1,5` kg) e formato brasileiro (`12,50`).
- **Resumo fixo no rodapé** — total no carrinho, itens marcados e quanto falta (estimado).
- **Desmarcar todos** — reaproveite a lista na próxima compra.
- Dados salvos no próprio aparelho, funciona offline. Tema claro/escuro com cores dinâmicas (Android 12+).

## Stack

Kotlin · Jetpack Compose · Material 3 · ViewModel · SharedPreferences (JSON)

## Baixar o APK

Cada push na `main` gera um APK via GitHub Actions e publica em **[Releases](../../releases/latest)**.

> O APK é assinado com uma chave fixa versionada no repositório (`app/keystore`), para que novas versões instalem por cima das antigas sem perder dados. Para publicar na Play Store, troque por uma chave privada guardada em *secrets*.

## Rodando localmente

```bash
./gradlew assembleDebug
# APK em app/build/outputs/apk/debug/
```

Requer JDK 17+ e Android SDK (compileSdk 35). Também abre direto no Android Studio.
