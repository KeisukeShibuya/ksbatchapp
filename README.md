# バッチ実行方法

## 前提条件

- Java 24 以上がインストールされていること
- Gradle（プロジェクト内の Wrapper 推奨）
- 実行ディレクトリはプロジェクトルート（`ksbatchapp` ディレクトリ）としてください

## 1. アプリケーションの起動

`KsbatchappApplication` クラスをエントリーポイントとして起動します。

### IntelliJから起動する方法

実行/デバッグ構成を編集してください。

#### 起動前タスクの追加

* プログラム: `docker`
* 引数: `compose up -d`
* ディレクトリ: (空欄でOK)

これにより、Docker Compose が起動し、アプリケーションが正常に起動する環境が整います。

### コマンドによる起動方法

#### Mac/Linux の場合

```shell
./gradlew bootRun
```

#### Windows の場合

```shell
gradlew.bat bootRun
```

#### ジョブ名・パラメータを指定する場合

パラメータを付与して実行するケースを試す場合、 `BatchConfig` クラスの `@Configuration` アノテーションを有効にしてください。

```shell
./gradlew bootRun --args='--job.name=sampleJob --job.params.param1=value1'
```

> ※ Windows の場合は `./gradlew` を `gradlew.bat` に置き換えてください。

##### パラメータ例

- ジョブ名（例）：`sampleJob`
- パラメータ（例）：`param1=value1`  
  （複数パラメータを渡す場合は半角スペース区切りで指定）

## 2. キューの追加

### 準備: AWS CLIのインストール

SQS(ElasticMQ)にキューを送信するためにAWS CLIをインストールしてください。 すでにインストール済みの場合は不要です。

### 2-1. AWS CLIでキューを作成

ElasticMQを起動するたびに、1度実行してください。

```shell
aws --endpoint-url http://localhost:9324 sqs create-queue \
  --queue-name dbRegisterQueue \
  --region ap-northeast-1
```

### 2-2. AWS CLIでメッセージを送信

```shell
aws --endpoint-url http://localhost:9324 sqs send-message \
  --queue-url http://localhost:9324/queue/dbRegisterQueue \
  --message-body '{"param":"hello-batch"}' \
  --region ap-northeast-1
```

## 3. 実行の停止方法

- コンソールで `Ctrl + C` を押してください。

## 備考

- 本アプリケーションは Spring Boot を利用しています。
- 利用可能なジョブ名やパラメータはソースコードをご参照ください。
