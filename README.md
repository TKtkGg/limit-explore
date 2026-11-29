# LIMIT EXPLORE

限られた「マス（25 手 × 3 ラップ）」の中で探索・戦闘・強化を行い、最終スコアで競い合う Web ゲームです。  
Java（Spring Boot）でゲームロジックと API を構築し、Next.js で操作 UI を提供するフルスタック構成です。

**Author:** [Yuki Miyamoto (TKtkGg)](https://github.com/TKtkGg)

---

## Screenshots

| 探索画面 | カード選択 | 宝箱イベント |
|:---:|:---:|:---:|
| ![探索画面](./docs/screenshots/explore.png) | ![カード選択](./docs/screenshots/card-select.png) | ![宝箱イベント](./docs/screenshots/treasure.png) |

- **探索画面** — 残りマス数を表示し、3 方向のルート（戦闘 / ショップ / 休憩など）から進行先を選択
- **カード選択** — 未所持カードが残っている場合に出現。永続的な強化要素として獲得
- **宝箱イベント** — ステータス強化または装備入手の分岐

---

## プロジェクト概要

### ゲームコンセプト

1 ランは **3 ラップ構成**で、各ラップ **25 マス** の制限の中でランダムに提示されるルートを選びながら進みます。

| ルート | 内容 |
|--------|------|
| BATTLE | 敵とターン制戦闘。経験値・ゴールドを獲得 |
| SHOP | 回復アイテムやカードを購入 |
| REST | HP を回復して次のマスへ |
| TREASURE | ステータス強化 or 装備宝箱 |
| CARD | 未所持カードから 1 枚を選択して獲得 |
| BOSS | 各ラップ最終マスで出現。撃破後にスペシャルカード選択と中間発表へ |

ラップが進むと探索背景が変化し、出現敵の傾向も変わります。ボス撃破後はスペシャルカードを獲得でき、中間発表画面でスコアと進行状況を確認して次ラップへ進めます。  
全ラップクリア、または戦闘敗北・マス枯渇でゲーム終了。ログインして開始したゲームの結果を PostgreSQL に保存し、ランキングで競い合います。ゲストでもプレイできますが、ランキング登録にはログインが必要です。

### 作成背景

コンソール版 Java ゲームの知見を活かしつつ、**学習中の Java を実際のアプリケーションとして形にする**ことを目的に開発を開始しました。  
単なる CLI 演習ではなく、REST API 設計・状態管理・認証・セーブ・DB 連携まで含めた Web アプリとして設計しています。

---

## 技術スタック

| 領域 | 技術 / 用途 | 実行環境 |
|------|------------|----------|
| Frontend | TypeScript, Next.js 16 (App Router), Tailwind CSS 4 | Vercel |
| Backend | Java 21, Spring Boot 4, Spring Security | Render（Docker Web Service） |
| Database | PostgreSQL | 開発: Docker Compose / 本番: Neon |
| ローカル開発 | Docker Compose（PostgreSQL のみ） | ローカル PC |

### 技術選定理由

| 技術 | 選定理由 |
|------|----------|
| **Java / Spring Boot** | 学習中の Java を、Controller → Service → Repository の実務的なレイヤ構成で使い、オブジェクト指向設計と DI を実践するため |
| **Spring Security** | ユーザー認証・認可を標準的な仕組みで実装し、ゲストプレイとログイン必須機能を分離するため |
| **TypeScript / Next.js** | 現行のフロントエンド主力スタック。App Router による画面分割と API 連携を標準的な構成で実装するため |
| **PostgreSQL** | Java エコシステムとの相性が良く、JPA/Hibernate による永続化を学ぶうえで一般的な選択肢のため |

---

## アーキテクチャと設計方針

### 全体構成

```
ブラウザー
    ├── 画面を取得 ───────────────> Vercel（Next.js）
    │
    └── HTTPS API（Cookie / CSRF / X-Session-Id）
                                  │
                                  ▼
                         Render（Spring Boot / Docker）
                            ├── GameSessionManager
                            │   └── 実行中のゲーム状態（メモリ上）
                            └── Neon PostgreSQL
                                └── ユーザー / セーブ / スコア
```

ブラウザー上のフロントエンドから Render の API を直接呼び出します。Cookie を使う認証とクロスオリジン通信のため、バックエンドでは CORS と CSRF を設定しています。開発時は PostgreSQL を Docker Compose で起動し、本番では Neon を使います。

### バックエンドの設計判断

**1. `gamestate/` へのゲーム状態の集約**

プレイヤー・敵・カード・装備・ショップ・宝箱などの状態を `service/gamestate/` 配下に配置し、Service 層がこれらを組み合わせてユースケースを実現しています。  
ドメインの状態と API 向けの処理を分けつつ、1 プレイ分は `GameSession` に束ねています。

**2. `sessionId` によるゲーム状態の分離**

ゲーム開始時に UUID の `sessionId` を発行し、`GameSessionManager`（`ConcurrentHashMap`）でプレイごとの `GameSession` を保持します。  
ゲーム進行 API は `X-Session-Id` ヘッダーで対象セッションを特定するため、**複数のゲーム状態が互いに干渉しません**。
フロントエンドは `localStorage` に `sessionId` を保存し、`apiClient.ts` が全リクエストへ自動付与。`useRequireSession` / `useRequireActiveGame` で画面遷移もガードしています。

**3. ゲストプレイとログイン必須機能の分離**

Spring Security により、探索・戦闘などのゲーム進行はゲストでも利用可能にし、**セーブ / ロード・スコア登録・ランキング**はログイン必須にしています。  
遊びに入るハードルを下げつつ、永続化が必要な機能だけ認証を要求する方針です。ランキング登録できるのは、ログイン状態で開始し、終了した本人のゲームセッションです。

**4. DTO による API 契約の明示**

`MoveRequest` / `MoveResponse` など、画面ごとに入出力型を定義。  
フロントエンドは `apiClient.ts` 経由で型付き通信を行い、エラーは `GlobalExceptionHandler` で統一レスポンスに変換します。

### フロントエンドの設計判断

**1. App Router による画面単位の分割**

`src/app/` 配下にゲームフェーズごとの `page.tsx` を配置（explore, battle, shop, treasure, card, progress, status, gameover, ranking, login, signup など）。

**2. Atomic Design によるコンポーネント整理**

| レイヤ | 例 |
|--------|-----|
| atoms | `MainButton`, `Title`, `HpBar`, `BattleSpriteEffect`, `BattleScreenFlash`, `BattleFloatingNumber`, `IconButton` |
| molecules | `BattleEnemyDisplay`, `BattleCommandBox`, `BattleMessageBox`, `BattleResultModal`, `SettingModal`, `Tooltip` |
| providers | `AudioProvider`（BGM / SE の再生・音量管理） |

画面ロジック（API 呼び出し・状態遷移・アニメーション制御）は `page.tsx` に集約し、UI 部品は再利用可能なコンポーネントとして切り出しています。

**3. 演出・音声・画像パスの一元管理**

- `lib/audioPaths.ts` / `lib/effectPaths.ts` / `lib/imagePaths.ts` — BGM・SE・エフェクト・背景・アイコンのパスを定義
- `hooks/useAudio.ts` + `AudioProvider` — 画面遷移に応じた BGM 切り替え、音量設定
- 戦闘画面 — ダメージフロート表示・画面フラッシュ・スプライトエフェクト・敵撃破アニメーションを段階再生
- 探索背景 — ラップ数に応じて草原 / 海岸 / 火山へ切り替え

### 開発分担

| 担当 | 範囲 |
|------|------|
| **本人** | バックエンド全般、フロントエンドの機能実装（API 連携・画面遷移・状態管理） |
| **AI（Cursor）** | フロントエンドのレイアウト実装（Tailwind による UI 再現） |

ゲームルールと API 設計は本人が主導し、UI の見た目部分は AI を補助ツールとして活用しています。

---

## 工夫した点

### `sessionId` による複数プレイの分離

当初はサーバー上のゲーム状態が 1 つに集約されており、複数タブや同時アクセスで状態が上書きされる問題がありました。  
これを解消するため、以下の設計に変更しています。

| 層 | 実装 |
|----|------|
| バックエンド | `StartController` で UUID を発行 → `GameSessionManager` が `sessionId` キーで `GameSession` を保持 |
| API | ゲーム系エンドポイントが `X-Session-Id` ヘッダーで対象セッションを特定 |
| フロントエンド | `session.ts` で `localStorage` に保存し、`apiClient.ts` が自動付与 |
| 画面ガード | `useRequireSession`（未開始時はタイトルへ）、`useRequireActiveGame`（終了後の探索画面アクセスを防止） |

タイトルに戻る・ゲームオーバー時には `sessionId` を破棄し、新規プレイごとに独立した状態で開始できます。

### ゲストでも遊べる認証設計

- ゲーム進行 API は `permitAll`、セーブ・スコア登録・ランキングは `authenticated`
- ログインなしでも開始できる一方、スコアを残したい場合はアカウント作成を促す導線
- 登録パスワードは 8〜24 文字。DB には BCrypt でハッシュ化して保存

### 認証・API 保護

- `GET /auth/csrf` で CSRF トークンを取得し、フロントエンドは POST リクエストに `X-CSRF-TOKEN` を付けます。
- ログイン時にセッション ID を更新し、認証情報は Spring Security の `SecurityContextRepository` を通じて HTTP セッションに保存します。
- セッション Cookie は `HttpOnly`。本番では `Secure` と `SameSite=None` を設定し、HTTPS のフロントエンドからの Cookie 付き API 通信に対応します。
- CORS は設定したフロントエンドの Origin のみを許可し、Cookie 付き通信を有効にします。
- DTO の `@Valid` とフィールド制約で、アカウント情報やゲーム操作の入力を検証します。ゲームルート・カード候補・進行フェーズはサーバー側で確認します。
- スコアはサーバー側で算出します。ゲーム終了とセッション所有者を確認し、本人がログイン状態で開始したゲームだけを登録対象にします。
- ログイン・登録・ゲーム API にはアプリ内のレート制限を設け、ゲームセッション数とアイドル時間にも上限を設けています。
- DB 例外の詳細はサーバーログに記録し、API 利用者には一般化したエラーを返します。本番の標準エラー応答でもスタックトレース等を含めない設定です。

### セーブデータのスナップショット化

`GameSession` をそのまま DB に持たせず、`GameSaveSnapshot` に変換して JSON として保存しています。  
ロード時はスナップショットから新しい `sessionId` の `GameSession` を復元するため、メモリ上のセッション管理と永続化の責務を分離できます。  
ゲームオーバー時にはセーブデータを削除し、クリア済みデータの残骸を残さないようにしています。

### 実務を意識したファイル構成

- **Controller / Service / Repository** の 3 層を Spring Boot の慣例に沿って配置
- **config/** に CORS・Security を集約し、横断関心を Controller から分離
- **DTO** で API の入出力を型として固定し、フロントとの契約を可視化
- スコア計算は `ScoreService` に集約し、フロントからスコア値を受け取らない

### ゲームルールの条件分岐を Service 層に集約

例：`MoveService` では未所持カードがなくなった場合に CARD ルートを除外し、各ラップ最終マスでは BOSS ルートを出現させます。  
ボス戦では逃走不可、撃破後はスペシャルカード選択へ遷移するなど、**ルールはサーバー側が唯一の真実（Single Source of Truth）** という方針です。

### フロントエンドの関心分離

- `lib/apiClient.ts` — HTTP 通信・`X-Session-Id` 付与・エラーハンドリング
- `lib/session.ts` — セッション ID とゲーム終了フラグの管理
- `lib/imagePaths.ts` / `audioPaths.ts` / `effectPaths.ts` — アセットパスの一元管理
- `hooks/` — 画面アクセス制御（`useRequireSession`, `useRequireActiveGame`）
- `type/types.ts` — レスポンス型の定義
- `page.tsx` — 画面ごとの状態管理・ルーティング・アニメーション制御

---

## ディレクトリ構成

```
explore-mass-game/
├── .env.example                      # ローカル Docker 用の例。秘密情報は含めない
├── backend/
│   ├── Dockerfile                    # Render 用コンテナ
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/backend/
│       │   ├── config/               # CORS / Security / レート制限フィルター
│       │   ├── controller/           # REST エンドポイント
│       │   ├── domain/               # ルート・敵種別など
│       │   ├── dto/                  # API リクエスト / レスポンス
│       │   ├── entity/               # User / SaveData / ScoreRecord
│       │   ├── exception/            # 例外・API エラー処理
│       │   ├── repository/           # DB アクセス
│       │   └── service/
│       │       ├── gamestate/        # ゲーム状態
│       │       └── treasure/         # 宝箱処理
│       ├── main/resources/
│       │   ├── application.properties
│       │   ├── application-prod.properties
│       │   └── application-local.properties # ローカル専用・Git 管理外
│       └── test/
├── frontend/
│   ├── package.json
│   ├── public/                       # 音声・背景・画像素材
│   └── src/
│       ├── app/                      # App Router の各画面
│       ├── components/               # atoms / molecules / providers
│       ├── hooks/                    # セッション・画面ガード
│       ├── lib/                      # API / session / アセットパス
│       └── type/                     # フロントエンドの型
├── docs/screenshots/
├── docker-compose.yml                # ローカル PostgreSQL
└── README.md
```

ローカル専用の `.env`、`frontend/.env.local`、`application-local.properties` は Git に含めません。

---

## API エンドポイント（概要）

| Method | Path | 用途 | 認証 |
|--------|------|------|------|
| GET | `/auth/csrf` | CSRF トークン取得 | 不要 |
| POST | `/auth/register` | ユーザー登録 | 不要 |
| POST | `/auth/login` | ログイン | 不要 |
| GET | `/auth/user` | ログイン状態取得 | 不要 |
| POST | `/auth/logout` | ログアウト | 不要 |
| POST | `/start` | ゲーム開始・`sessionId` 発行 | 不要 |
| GET | `/move/status` | 現在の探索状態取得 | 不要 |
| POST | `/move` | ルート選択・移動 | 不要 |
| POST | `/move/rest` | 休憩・HP 回復 | 不要 |
| POST | `/battle/start` | 戦闘開始・状態取得 | 不要 |
| POST | `/battle/action` | 戦闘行動 | 不要 |
| GET | `/shop` | ショップ表示 | 不要 |
| POST | `/shop/buy` | 商品購入 | 不要 |
| POST | `/shop/close` | ショップを閉じて探索へ戻る | 不要 |
| GET | `/treasure` | 宝箱イベント表示 | 不要 |
| POST | `/treasure/open` | 宝箱を開ける | 不要 |
| GET | `/card` | 選択可能なカード取得 | 不要 |
| GET | `/cards` | 所持カード取得 | 不要 |
| POST | `/card/choose` | カード選択 | 不要 |
| GET | `/status` | プレイヤーステータス取得 | 不要 |
| GET | `/equipment` | 装備一覧取得 | 不要 |
| POST | `/equipment/change` | 装備変更 | 不要 |
| GET | `/items` | 所持アイテム一覧取得 | 不要 |
| GET | `/progress` | 中間発表・進行状態取得 | 不要 |
| POST | `/progress/continue` | 次ラップへ続行 | ゲスト可（所有者確認あり） |
| POST | `/save` | セーブ | 要ログイン |
| POST | `/save/load` | セーブデータのロード | 要ログイン |
| GET | `/gameover` | 終了結果・スコア取得 | ゲスト可（所有者確認あり） |
| POST | `/score/register` | 終了した本人のスコア登録 | 要ログイン |
| GET | `/ranking` | ランキング取得 | 要ログイン |

ゲームセッションを扱う API では、開始時に返された `sessionId` を `X-Session-Id` ヘッダーで送ります。POST リクエストには CSRF トークンも必要です。フロントエンドの `apiClient.ts` がトークン取得とヘッダー付与を行います。

---

## セットアップ

### 前提

- Java 21+
- Node.js 20+
- Docker / Docker Compose

### 1. データベース起動

```bash
cp .env.example .env
docker compose up -d
```

必要に応じて `.env` の PostgreSQL 用ローカル値を変更します。このファイルは Git に追加しません。PostgreSQL が `localhost:5433` で起動します。

### 2. ローカル用バックエンド設定と起動

Git 管理外の `backend/src/main/resources/application-local.properties` を作成します。以下のユーザー名・パスワードは `.env.example` の例なので、変更した場合は `.env` と同じ値にしてください。

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/explore_game
spring.datasource.username=local_user
spring.datasource.password=change-me-local
cors.allowed-origins=http://localhost:3001
server.servlet.session.cookie.same-site=lax
server.servlet.session.cookie.secure=false
```

ローカルプロファイルを有効にしてバックエンドを起動します。

```bash
cd backend
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

API は `http://localhost:8080` で待ち受けます。Render 用の `application-prod.properties` は本番環境でのみ使用します。

### 3. フロントエンド起動

```bash
cd frontend
npm install
```

`frontend/.env.local` を作成します。

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
```

```bash
npm run dev
```

ブラウザーで `http://localhost:3001` を開きます（バックエンドの CORS 設定が `http://localhost:3001` を許可）。

### 本番環境の設定

本番環境変数はコードや README に値を保存せず、各サービスのダッシュボードで設定します。

**Vercel（フロントエンド）**

| Key | Value |
|-----|-------|
| `NEXT_PUBLIC_API_URL` | Render のバックエンド URL（例: `https://<service>.onrender.com`） |

`NEXT_PUBLIC_` の値はブラウザーへ公開されます。API URL は秘密情報ではありません。DB の接続情報は設定しないでください。

**Render（バックエンド）**

| Key | 用途 |
|-----|------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `SPRING_DATASOURCE_URL` | Neon の pooler ホストと DB 名を使った JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | Neon の Role 名 |
| `SPRING_DATASOURCE_PASSWORD` | Neon の Role パスワード（Secret） |
| `CORS_ALLOWED_ORIGINS` | Vercel の本番 Origin（例: `https://<project>.vercel.app`） |

JDBC URL は `jdbc:postgresql://<pooler-host>/<database>?sslmode=require&channel_binding=require` の形式です。URL にユーザー名やパスワードを含めず、別の環境変数で設定します。CORS の Origin はフロントエンドの実際のドメインと完全一致させます。Render の `PORT` はサービスから提供されます。

---

## ライセンス

[MIT License](./LICENSE)

---

## 関連リンク

- GitHub: [https://github.com/TKtkGg](https://github.com/TKtkGg)
- リポジトリ: [https://github.com/TKtkGg/explore-mass-game](https://github.com/TKtkGg/explore-mass-game)
- DEMO: [https://limit-explore.vercel.app](https://limit-explore.vercel.app)
