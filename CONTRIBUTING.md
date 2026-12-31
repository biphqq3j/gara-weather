# 開発・レビューの案内

最初に [操作・仕様](docs/GUIDE.md) と [文言の編集](docs/EDITING.md) を確認してください。KYF33（Android 5.1.1、API 22）のキー操作を基準にしています。

## コードの読み方

Java の起点は [src/com/github/biphqq3j/gara_weather](src/com/github/biphqq3j/gara_weather/) です。

| ファイル | 主な役割 |
| --- | --- |
| [Main.java](src/com/github/biphqq3j/gara_weather/Main.java) | 画面遷移、登録地点と設定の保存、明示的な更新、GPSの開始・停止 |
| [CornerKeys.java](src/com/github/biphqq3j/gara_weather/CornerKeys.java) | 十字キーの周囲4キーと Android のキーコードの対応 |
| [ForecastDay.java](src/com/github/biphqq3j/gara_weather/ForecastDay.java) | 日本時間での日付・表示時間帯の選択、＊・＃での日付またぎ |
| [Screen.java](src/com/github/biphqq3j/gara_weather/Screen.java) | ネイティブ TextView の配置。home、alertBar、hourCards、empty、tabs、styles、help など |
| [Backdrop.java](src/com/github/biphqq3j/gara_weather/Backdrop.java)、[Brush.java](src/com/github/biphqq3j/gara_weather/Brush.java) | 背景の描画と共通図形。設計座標は360×640、KYF33のアプリ領域は480×758 px |
| [Art.java](src/com/github/biphqq3j/gara_weather/Art.java)、[Travel.java](src/com/github/biphqq3j/gara_weather/Travel.java)、[Nagi.java](src/com/github/biphqq3j/gara_weather/Nagi.java) | 天気・猫・未取得のアイコン、観光地、人物の描画 |
| [Theme.java](src/com/github/biphqq3j/gara_weather/Theme.java) | 配色、見本、都道府県番号、天気と服装の対応 |
| [Weather.java](src/com/github/biphqq3j/gara_weather/Weather.java)、[Radar.java](src/com/github/biphqq3j/gara_weather/Radar.java) | 気象庁の電文、警報種別・取消判定、レーダー・雷解析と地図 |
| [Atlas.java](src/com/github/biphqq3j/gara_weather/Atlas.java) | 同梱データの読み込みと端末内の区域判定 |
| [Session.java](src/com/github/biphqq3j/gara_weather/Session.java) | 手動更新1回分の通信。HTTPS、サイズ制限、キャンセル |
| [icon.xml](res/drawable/icon.xml) | ホーム画面用の雨粒・雲・太陽のアイコン。アプリ内の表示モードとは独立 |

画面は Main の状態変更から Screen.refresh、compose、各画面の順で組み立てます。ラベルは res/values 内から取得し、背景の描画から分離します。R.java はビルド時に自動生成されます。画面の座標を少し変える場合は Screen.java の left、mid、right の順に「表示文、横位置、基準線、文字サイズ、色、最大幅、太字」を確認します。

## 守る動作

- 位置情報は「現在地」での手動更新時のみ。全国の地震情報は測位不要。起動、日付切替、地点切替、見本の表示、背景化で新規の通信や測位を開始しません。画面消灯時・前面を離れたときには進行中の処理を止めます。
- 取得失敗、未取得、発表なしを区別します。明日画面の警報は取得時点の発表分です。時間別の枠は選択した日のみ。時刻は日本時間で、3時間・6時間の情報を補間しません。
- 文字は TextView のまま使います。テーマ記号はデータ未取得のアイコンに流用しません。タッチ操作に依存させません。
- 1.4以降の上書き更新にはアプリID `com.github.biphqq3j.gara_weather` と署名鍵を維持します。1.3以前のデータは別の領域にあります。独立した派生版を配布する場合は独自のIDと署名鍵を使い、AndroidManifest.xml の package、Javaのパッケージ宣言・import、src 配下のディレクトリとテストを揃えます。ビルドと配布ツールは [app_id.py](tools/app_id.py) でマニフェストからIDを読みます。

## GitHubに載せるもの

- ソースZIPの `Joyner/` の中身をリポジトリのルートに置きます。`LICENSE` と `NOTICE.md` を保持し、ドットから始まる `.gitignore` も含めます。作業フォルダには非公開の署名鍵があるため、フォルダ全体をアップロードしないでください。
- APKはリリースの添付ファイルとして配布できます。配布ページでも [出典・利用条件](NOTICE.md) と1.3以前からの移行方法を案内します。
- 独自コード・文書の変更は [MIT License](LICENSE) で配布できるものを提出してください。外部のデータや素材を追加する場合は、出典・利用条件・加工者・加工内容を [NOTICE.md](NOTICE.md) に記載し、ソースとAPKの両方で配布できるか確認してください。

## テストとリリース

1. `./test.sh` と `./build.sh` を実行します。XMLの構文・配列数・書式記号の一部は tools/check_text.py が検証します。書式付きの新しい文字列を作る場合は同ファイルの formats に引数の型を登録します。警報配信の変更には test/fixtures 内の例と DataTest.java を更新します。
2. 実機で十字キー、決定、戻る、四隅、数字、＊・＃を確認します。ADBのキー入力はアプリの受け取りテストであり、物理ボタンを押したときの端末独自処理までは再現しません。端末による差が判明したら CornerKeys.java とヘルプを一緒に更新します。
3. 予報なし・今日・明日、21時から翌0時、警報の保存分、未取得の雷・地震、表示モードの見本6つと保存・取消を確認します。長い地点名・文言に重なりや省略がないかも確認します。
4. 公開版は AndroidManifest.xml の versionCode を増やし、versionName と操作・開発ガイドを更新します。APK内の assets/LICENSE と assets/NOTICE.md、署名検証、配布ファイルのSHA-256を確認します。
5. [LICENSE](LICENSE) と [NOTICE.md](NOTICE.md) を確認します。出典、加工内容、地図の元資料、テスト用データ、人物素材、新しい依存関係、名称・商標の確認を記録します。許諾範囲が不明な素材は公開前に提供元へ確認するか置き換えます。
6. `python3 tools/source_archive.py` でソースZIPを作れます。収録ファイルは `unzip -l dist/Joyner-source.zip` で点検します。公開先には配布用に選んだファイルだけを置き、端末固有のスクリーンショット、署名鍵、パスワード、位置情報、開発用ログを含めません。

## 他のAIに依頼する場合

ソースZIPと一緒に、再現するキーの順番、期待する表示、現在の表示、変更範囲を伝えると調査しやすくなります。必要なら次の文章を使えます。

> README.md、CONTRIBUTING.md、docs/EDITING.md を読み、KYF33の動作条件を維持してください。対象画面と関連テストを確認し、必要なファイルだけを変更してください。./test.sh と ./build.sh の実行結果と、実機で未確認の事項を示してください。署名鍵や実機の個人情報は共有しません。
