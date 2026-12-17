# Apothic World Tiers

Minecraft 1.21 以降の Apotheosis 8.x で追加された **World Tier（ワールドティア）** システムを、
**Minecraft 1.20.1 / Forge / Apotheosis 7.x** 向けにバックポートする非公式アドオン MOD です。

> 現在の状態: GitHub Actions でのビルドは成功しています（2026-12-15）。
> jar は Actions の Artifacts「apothic-world-tiers-jar」から取得できます。
> 実機（Minecraft 1.20.1 / Forge / Apotheosis 7.4.8）での起動と、
> ティアを上げたときの変化も確認済みです（2026-12-15〜16）。
> ただし全機能を網羅的に検証したわけではないため、まずはシングルプレイか
> コピーしたワールドで試してください。

## 仕組み

ティアは5段階で、プレイヤーごとに個別に保持されます（マルチでも各自別ティア）。

| ティア | 解放条件 | 敵の体力/攻撃 | エンチャント上限 |
|---|---|---|---|
| Haven（避難所） | 最初のアフィックスアイテム入手 | 1.00x / 1.00x | Lv30 |
| Frontier（辺境） | アフィックス装備フルセット（防具4＋武器） | 1.25x / 1.15x | Lv45 |
| Ascent（上昇） | Uncommon以上のフルセット＋Apotheosisボス討伐 | 1.60x / 1.35x | Lv60 |
| Summit（頂上） | Rare以上のフルセット＋ウィザー討伐 | 2.10x / 1.60x | Lv75 |
| Pinnacle（絶頂） | Epic以上のフルセット＋エンダードラゴン討伐 | 2.80x / 1.90x | Lv100 |

ティアを上げると:

- 敵が強くなる（体力・攻撃・防具・速度・ノックバック耐性。スポーン時点の最寄りプレイヤーのティアで固定）
- アフィックス装備・ジェムのレアリティ分布が良くなる（1.20.1の Ancient レアリティにも対応。
  ディメンション基準の既存ルールと併用し、ティア側の上限まで引き上げ可能）
- Apotheosis ボス（Invader相当）の追加スポーンが Frontier 以降で発生する
- 敵がアフィックス装備を持ってスポーンする確率が上がる
- プレイヤーに運（Luck）ボーナスと経験値倍率が付く
- エンチャントテーブルの Eterna 上限がティアで制限される

解放条件は進捗（Advancement）タブ「ワールドティア」でも確認できます。

## 操作方法

- **Ctrl+T**: ティア選択画面を開く。解放済みティアの「有効化」で切り替え（サーバー側で検証）。
  Apotheosis 本体も Ctrl+T を使っているため、開かない場合はキー設定で競合を確認してください
- コマンド（権限レベル2が必要なものあり）:
  - `/worldtier get [player]` — 現在のティアと解放済み一覧
  - `/worldtier set <tier> [player]` — ティアを設定（解放も同時に行う）
  - `/worldtier unlock <tier|all> [player]` — ティアを解放

## 導入方法

前提（クライアント・サーバー両方に入れる）:

- Minecraft **1.20.1** + Forge **47.x**（開発対象は 47.3.0）
- **Apotheosis 7.4.x**（開発対象は 7.4.8。CurseForge / Modrinth で「Apotheosis」の 1.20.1 Forge 版）
- Apotheosis の依存: Placebo、Apothic Attributes、Patchouli（各 1.20.1 版）

この MOD の jar を `mods` フォルダに入れるだけです。設定ファイルは
ワールドフォルダ内 `serverconfig/apothic_world_tiers-server.toml` に生成されます
（ティアごとの倍率・レアリティ重み・解放条件の要否などを調整可能）。

## ビルド方法

### GitHub Actions（推奨）

1. zip を展開し、中身をそのまま GitHub リポジトリのルートに push する
   （`build.gradle` がリポジトリ直下に来る形）
2. push すると `.github/workflows/build.yml` が自動で動き、JDK 17 + Gradle 8.8 でビルドされる
   （手動実行は Actions タブ → Build → Run workflow）
3. 完了後、Actions の実行結果ページ下部 **Artifacts** から
   `apothic-world-tiers-jar` をダウンロードすると jar が入っている

### ローカル

JDK 17 を入れた状態で:

```bash
./gradlew build
# 生成物: build/libs/apothic_world_tiers-1.20.1-0.1.0.jar
```

Gradle Wrapper（8.8）同梱済みです。開発用クライアントは `./gradlew runClient`
（Apotheosis とその依存は Maven から自動取得します）。

## 実装メモ

- ティア保持: Forge Capability（死亡時コピー、ログイン/次元移動/リスポーン時同期、サーバー権威）
- ルート連動: Apotheosis 1.20 ブランチの公開ソースを確認し、レアリティ抽選の共通経路
  `LootRarity.random(rand, luck, clamp)` に Mixin で差し込み。
  プレイヤー文脈は、チェスト/ドロップ/変換/ジェム/ボス生成などの入口に Mixin で
  ThreadLocal コンテキストを積む方式。文脈が無い抽選は元の挙動のまま
- ボス判定: Apotheosis がエンティティの永続データに付ける `apoth.boss` フラグで判定
  （ソースで確認済み）
- Eterna 上限: `ApothEnchantmentMenu.gatherStats` の戻り値を Mixin でキャップ。
  7.x の Eterna スケール（50 = Lv100）に合わせ、15 / 22.5 / 30 / 37.5 / 50
- Apotheosis 本体のコード・アセットは一切含まず、Maven 依存として参照するのみ
  （`maven.shadowsoffire.dev` の `dev.shadowsoffire:Apotheosis:1.20.1-7.4.8` 等）。
  Apotheosis は MIT ライセンス。本プロジェクトも MIT（LICENSE 参照）。
  公式 MOD と誤認されないよう、名称・説明文に非公式である旨を明記しています

## 既知の制限・要確認

ビルド・実機起動・ティア変更による変化は確認済みですが、以下は未検証または制限事項です。Ctrl+T のティア選択画面が Apotheosis 本体の同キー割り当てと競合しないかも未確認です。

- Mixin の対象は Apotheosis **7.4.8**（1.20 ブランチ HEAD）のソースで確認したもの。
  他の 7.4.x でも動く可能性は高いが未保証。対象が見つからないと起動時に落ちます
  （`mods.toml` の依存範囲は `[7.4,8)`）
- ルート連動の対象外: リフォージ台とジェムカッティング台（素材・既存レアリティで
  決まるため）、コマンド生成、構造物のアイテムフレーム内ジェムなど、
  プレイヤー文脈を持たない生成経路。チェスト・モブドロップ（ジェム含む）・
  アフィックス変換・ボス/ミニボス・行商人取引は対象です
- ジェム純度（Purity）は 7.x に存在しないため未対応。代わりにジェムのレアリティ抽選自体が
  ティアで偏ります
- Haven でも Apotheosis 本来のボス自然スポーンは止まりません
  （止めたい場合は Apotheosis 側の設定でボススポーンを無効化してください。
  本 MOD の追加スポーンは Frontier 以降のみです）
- 敵強化は `Enemy` なモブのみ。スポーン時に半径128以内にプレイヤーがいない場合は Haven 扱い。
  ボス級（Apotheosis ボス／基礎体力100以上）は倍率が `bossScalingFactor`（既定0.5）分に弱まります
- チェスト等のルートは、ルートコンテキストからプレイヤーが取れない場合、
  発生地点から最寄りのプレイヤーのティアで判定します
- `expandRarityCap=true`（既定）では、データパックのルートエントリで明示された
  レアリティ上限もティアで引き上げられます。厳密に守りたい場合は false にしてください
- Eterna 上限は「テーブルから16ブロック以内の最寄りプレイヤー」のティアで判定します
- 運ボーナスは Apotheosis 本来の抽選にも効くため、レアリティ分布は設定の重みより
  さらに上振れします

## テスト手順（ビルド後）

1. 前提 MOD 一式＋本 MOD でシングルプレイを起動し、クラッシュしないこと
2. Ctrl+T で画面が開き、Haven のみ有効化済み・他はグレーアウトしていること
3. `/worldtier unlock all` → Ctrl+T で Pinnacle を有効化できること
4. Pinnacle で夜に敵を湧かせ、体力が増えていること（`/worldtier set haven` に戻しても
   既存の敵は弱くならないこと）
5. チェストを開く／敵を倒してアフィックス装備のレアリティが上振れすること
6. `/worldtier set haven` でエンチャントテーブルを開き、Eterna が 15 で頭打ちになること
7. アフィックス装備フルセットを着て Frontier が解放され、進捗が付くこと
8. 死亡・再ログイン・次元移動後もティアが維持されること
