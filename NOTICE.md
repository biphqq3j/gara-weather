# 志゛ょいねるの出典・利用条件

## 独自のプログラム

Copyright (c) 2026 Joyner contributors. 独自に作成した Java、XML、スクリプト、テストコード、文書は MIT License で提供します。ソースやAPKを再配布する際は、同梱の LICENSE の著作権表示と許諾文を保持してください。MIT License はアプリ名や第三者の標章に関する権利を付与しません。

アプリID `com.github.biphqq3j.gara_weather` は配布者とアプリを識別するための技術上の名称です。GitHub, Inc. や気象庁の公式アプリではありません。

## 気象庁ホームページからの情報

「志゛ょいねる」の開発者が、気象庁ホームページの次の情報を加工しました。区域と時刻の抽出、表記・表示順の整理、地図の合成、境界の簡略化を行っています。独自の予報や警報の発表は行いません。

- [地域時系列予報](https://www.jma.go.jp/bosai/wdist/timeseries.html)、[天気予報](https://www.jma.go.jp/bosai/forecast/)、[警報・注意報](https://www.jma.go.jp/bosai/warning/)
- [雨雲の動き・雷](https://www.jma.go.jp/bosai/nowc/)、[地震情報](https://www.jma.go.jp/bosai/quake/)
- assets/cities.tsv は [区域一覧](https://www.jma.go.jp/bosai/common/const/area.json)と[区域代表座標](https://www.jma.go.jp/bosai/common/const/xy.json)を抽出・結合しました。
- assets/districts.bin は [予報区等GISデータ](https://www.data.jma.go.jp/developer/gis.html) の「市町村等（気象警報等）」2026年12月2日版の境界を簡略化し、端末用に変換したものです。原資料には国土地理院の測量成果が含まれます。原資料の承認番号と利用上の留意点は同ページを参照してください。
- assets/warning_types.tsv は [全国警報データ](https://www.jma.go.jp/bosai/warning/data/r8/map.json)から種類の識別子を抽出しました。
- ソース配布物の test/fixtures/ は上記配信データの保存例・抽出例です。画面例の予報・防災情報も気象庁の情報を加工した過去の例です。

これらの情報は独自コードの MIT License の対象外です。再利用時は[気象庁ホームページの利用規約](https://www.jma.go.jp/jma/kishou/info/coment.html)、[公共データ利用規約第1.0版](https://www.digital.go.jp/resources/open_data/public_data_license_v1.0)と各資料の権利表記を確認してください。出典を残し、追加の加工をした場合は加工内容と加工者を明示してください。地図を別用途で再配布する場合は、元の測量成果の扱いも確認してください。

## アプリアイコン

`res/drawable/icon.xml` は、このアプリ用に雨粒・雲・太陽・雨を組み合わせて新たに描いた Android のベクター図案です。外部のアイコン、ロゴ、フォントや気象庁の図記号を取り込んでいません。開発者が許諾できる著作権の範囲で、MIT License と同じ条件で利用、改変、再配布を許諾します。商標権や図案の独占的な使用権は付与しません。

## 人物画と依存関係

res/drawable-nodpi/nagi.png は内蔵の画像生成機能で作成した架空の人物のイラストです。人物画について、プロジェクト側が許諾できる権利がある範囲で、同梱の MIT License と同じ条件で利用、改変、再配布を許諾します。独占性や権利の成立を保証するものではありません。生成時の指示はソース配布物の docs/NAGI.md に収録しています。

Android 標準 API（org.json を含む）を利用しています。PC の任意テストで使用する android-json は APK・ソース配布物に含めていません。Breezy Weather は気象情報の取得方法を検討する際の参考です。アプリの依存関係には含みません。
