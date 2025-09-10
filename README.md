# バッチ実行方法

## 1.アプリケーション実行

`KsbatchappApplication` を実行する。

## 2.コマンド実行

コンソールで以下を実行する

```shell
# ディレクトリはksbatchappで実行
./gradlew bootRun

# ジョブ名を指定、パラメータを渡す場合は以下
./gradlew bootRun --args='--job.name=sampleJob --job.params.param1=value1'
```
