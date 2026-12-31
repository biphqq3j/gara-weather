# 初めて文言を変更する方へ

文章だけの修正は Android のリソース XML を UTF-8 で編集します。ソースを変えた後は APK の再作成と上書きインストールで端末に反映します。

| 変えたいもの | ファイル | 探す目印 |
| --- | --- | --- |
| ホームのアプリ名 | [strings.xml](../res/values/strings.xml) | app_name。端末のメニューとアプリ内で共用 |
| 今日・明日、更新ボタン、未取得、エラー | [strings.xml](../res/values/strings.xml) | today、tomorrow、update_key、not_fetched、empty_action、network_error |
| メニュー、タブ、モード名、なぎの紹介、空画面の説明 | [arrays.xml](../res/values/arrays.xml) | menu、pages、theme_names、theme_notes、empty_hints |
| 8キーで開く説明 | [help.xml](../res/values/help.xml) | help_keys、help_corners、help_themes など |
| 名所名 | [sights.xml](../res/values/sights.xml) | 地名で検索。先頭は共通、その後は都道府県番号順 |
| 絵と人物設定 | [NAGI.md](NAGI.md) | 素材、構図、生成指示 |
| キーや画面配置 | [開発案内](../CONTRIBUTING.md) | CornerKeys.java、Screen.java |

## 編集例

未取得画面で「決定で雷情報を取得」を「決定キーで雷情報を取得」にする場合、strings.xml の empty_action を次の1行に置き換えます。共用文なので雨雲や地震などにも適用されます。

```xml
<string name="empty_action">決定キーで%1$sを取得</string>
```

「雷情報」だけを「雷の情報」にするには、同じファイルで lightning の値を変更します。上の文にある %1$s に入るのがこの名称です。

```xml
<string name="lightning">雷の情報</string>
```

1. 引用符の内側にある name の値はプログラムが使う識別子です。通常はタグで囲まれた本文だけを編集します。%1$s は文字列、%2$d は2番目の整数です。置換記号の番号と型を維持してください。書式付きの文でパーセント記号そのものを出すには %% と書きます。
2. XML の本文では &amp; を入力するときは `&amp;`、小なり記号は `&lt;` と書きます。英語のアポストロフィや二重引用符は Android の規則に従いバックスラッシュでエスケープします。
3. 配列は項目の順番で操作と対応します。メニューの番号の変更だけではキーの動作は変わりません。ヘルプは先頭の見出しと本文10行まで。長い行は分けます。ほかの項目も長すぎると文字が縮小・省略されます。
4. 編集したい語を探すには、エディタで res/values 内を検索します。同じ語でも見出し、メニュー、説明で別々の項目があるため、変更箇所を確認します。気象庁から届く文や警報種別、解除・取消の判定は別に処理しています。

## 手元のKYF33に反映する

Macのターミナルで README.md があるフォルダを開きます。1.4でアプリIDが変わりました。1.3以前の利用者は新版を別アプリとしてインストールし、地点や表示モードを設定し直してください。同一IDの版に上書きするときは、元の signing フォルダがある作業ディレクトリで実行します。ソースZIPの展開先で新規作成した署名鍵では上書きできません。

```sh
python3 tools/check_text.py
./test.sh
./build.sh
adb devices
adb install -r dist/Joyner.apk
```

複数台接続している場合は `adb -s 端末番号 install -r dist/Joyner.apk` にします。署名が一致しないときは元の鍵を確認してください。アプリのアンインストールで登録地点と保存分が消えるため、上書きの失敗時に削除して再試行しないでください。

[テストの要件](GUIDE.md) と [リリース前の確認](../CONTRIBUTING.md) も参照してください。
