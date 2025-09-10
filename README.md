# バッチ実行方法

## 前提条件

- Java 24 以上がインストールされていること
- Gradle（プロジェクト内の Wrapper 推奨）
- 実行ディレクトリはプロジェクトルート（`ksbatchapp` ディレクトリ）としてください

## 1. アプリケーションの起動

クラス `KsbatchappApplication` をエントリーポイントとして起動します。  
または、以下のコマンドを使用してアプリケーションを起動できます。

## 2. コマンドによる起動方法

### Mac/Linux の場合

```shell
./gradlew bootRun
```

### Windows の場合

```shell
gradlew.bat bootRun
```

### ジョブ名・パラメータを指定する場合

```shell
./gradlew bootRun --args='--job.name=sampleJob --job.params.param1=value1'
```

> ※ Windows の場合は `./gradlew` を `gradlew.bat` に置き換えてください。

#### パラメータ例

- ジョブ名（例）：`sampleJob`
- パラメータ（例）：`param1=value1`  
  （複数パラメータを渡す場合は半角スペース区切りで指定）

## 3. 実行の停止方法

- コンソールで `Ctrl + C` を押してください。

## 備考

- 本アプリケーションは Spring Boot を利用しています。
- 利用可能なジョブ名やパラメータはソースコードをご参照ください。
