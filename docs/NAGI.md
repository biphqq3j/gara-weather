# なぎの人物設定と素材

なぎは長野県松本市で生まれ育った18歳の架空の青年。自転車で通学し、空気の澄んだ朝は家を出る前に常念岳の稜線を眺める。山歩きが好きで、小さな星のピンを付けたリュックを愛用している。夜は望遠鏡を持ち出して星を見る。家族旅行で見たペンギンがきっかけで、いつか南極の空を見るのが夢。雪の探検服姿はその想像を描いたもの。

出身地は日常の習慣や持ち物で表現する。髪は自然な黒、瞳は濃い茶色。天候に応じて防寒具や雨具を着替える。実在の人物の写真は使っていない。

## 差し替え

- 絵は [nagi.png](../res/drawable-nodpi/nagi.png) にまとめた。透過PNG、1536×1024 px、横3列×縦2行。各セルは512×512 px。配置を維持すると絵だけを差し替えられる。隣の枠にはみ出させず、顔を枠の上寄りに置き、胸の高さで下辺をそろえる。
- 上段は左から山歩き、プール、雨具。下段は探検服、星空観察、寒い日の普段着。選択は [Theme.outfit](../src/com/github/biphqq3j/gara_weather/Theme.java)、実際の切り出しと小物は [Nagi.java](../src/com/github/biphqq3j/gara_weather/Nagi.java)。KYF33のメモリを節約するため、初めて必要になったときに縦横を半分にして読み込む。
- 9キーで美少年UIを選び、左右で6つの見本を確認する。表示する紹介文は [arrays.xml](../res/values/arrays.xml) と [help.xml](../res/values/help.xml) にある。置き換えた素材の出典と利用条件を [NOTICE.md](../NOTICE.md) に反映する。

## 生成記録

内蔵の画像生成機能を使用。外部CLIや参照写真は使用していない。以下は実際の生成指示。再生成のたびに表情や構図は変わりうる。

```text
Create ONE precise, transparent-background sprite atlas for a Japanese weather app. Landscape 3:2 image, exactly six portrait busts on a regular 3-column x 2-row grid of equal SQUARE cells. No drawn gridlines or words. The same original fictional 18-year-old young adult Japanese man Nagi, born in Matsumoto, Nagano Prefecture, in six outdoor outfits. A handsome bishounen with realistic youthful proportions and a strong natural jawline, dark brown almond eyes, naturally tousled layered jet-black hair, breezy separated bangs, kind quiet smile, lightly sun-touched skin, gentle and lively personality. He loves alpine hiking and stargazing. High-end semi-realistic hand painted Japanese character illustration with expressive eyes, very fine confident lines, detailed natural skin shading, realistic hair highlights, rich color and luminous light. No chibi, not a child, no animal ears, no makeup, no text, no logos. Portraits are tightly framed from the upper chest up with large face, short hair entirely visible and full shoulders. All busts look towards the viewer or slightly toward the LEFT. Precisely center each bust horizontally inside its own square cell. Keep transparent space on all sides of each bust, clear vertical and horizontal gaps, no overlap, identical scale. Crop each bust at the chest with a straight horizontal bottom edge just above bottom of its own square. No backgrounds or effects: transparent cutouts.
Top left: sunny hiking day, teal windbreaker over cream T-shirt, small yellow five-point star pin on a backpack strap, cheerful friendly smile, wind blowing his bangs. Top middle: summer pool, bright blue AND WHITE high-neck fully covered athletic swim rashguard, swim goggles resting up on wet hair, big happy smile, water droplets, a little of a yellow inflatable ring at bottom edge. Top right: rainy day, yellow rain jacket, hood up, raindrops on hood, amused warm smile.
Bottom left: snowy Antarctic expedition, warm vivid burnt-orange expedition parka zipped up with fluffy light fur-trimmed hood framing face, blue snow goggles pushed up on his forehead, cheerful. Bottom middle: watching stars, deep indigo outdoor jacket with a small golden star pin, burgundy scarf, gently looking up left, blue rim light. Bottom right: cool cloudy autumn day, sage green outdoor coat, brick red wool scarf and a dark navy ribbed knit beanie, thoughtful half-smile. Keep the six likenesses consistent. Maximize the portrait sizes while leaving a few transparent pixels in between. Absolutely no words or symbols except the tiny star pins.
```
