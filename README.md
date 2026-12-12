# ピッピ英語

15分、声に出す。会議の前も、昼休みも、海外の夜も。

ピッピが迎えてくれる、話すための英語アプリです。単語を眺める時間ではなく、今日口に出す文から始めます。

<p align="center">
  <img src="docs/screenshots/home.png" width="230" alt="ホーム。今日の分数と応援、すぐ始められるボタン">
  <img src="docs/screenshots/home-scenes.png" width="230" alt="話せる場面。会議、職場の仲間、海外の一日、趣味">
  <img src="docs/screenshots/practice.png" width="230" alt="練習の三つの方法">
</p>

## 開いたら、今日の15分

円グラフの下には、その時間だけの短い応援があります。始めるボタンは、いつ開いても同じ場所です。

流れは、シャドーイング3本、シナリオ2本、ロールプレイ1本。復習は最大5問です。

<p align="center">
  <img src="docs/screenshots/daily.png" width="260" alt="今日の15分。シャドーイングから始まる">
</p>

## 三つの練習

お手本のあとに、同じリズムで口に出します。シナリオは答えを隠したまま言い、そのあとで見ます。色の付いた語をタップすると、意味と例が開きます。

<p align="center">
  <img src="docs/screenshots/shadowing.png" width="230" alt="シャドーイング。日本語のあと、英語を声に出す">
  <img src="docs/screenshots/drill.png" width="230" alt="シナリオ練習。先に英語を口に出す">
  <img src="docs/screenshots/drill-answer.png" width="230" alt="言ったあとに模範解答を見る">
</p>

<p align="center">
  <img src="docs/screenshots/dictionary.png" width="260" alt="辞書。jitterの意味、読み、例文">
</p>

## ロールプレイ

相手のセリフに、自分の言葉で返します。詰まったときだけ、模範解答を見て声に出せます。

<p align="center">
  <img src="docs/screenshots/roleplay-list.png" width="230" alt="ロールプレイの場面一覧">
  <img src="docs/screenshots/roleplay.png" width="230" alt="相手のセリフに英語で返す">
  <img src="docs/screenshots/roleplay-model.png" width="230" alt="模範解答を見て声に出す">
</p>

場面は、技術の打ち合わせ、標準化、学会、ベンダ、客先。職場の昼ごはん、海外のカフェ、週末の会話もあります。

## 問題集と記録

気に入った文は、復習に入れられます。記録には、続いた日数と、今日どこまで口にしたかが出ます。

<p align="center">
  <img src="docs/screenshots/workbook.png" width="230" alt="問題集。全部の文を見て、復習に入れる">
  <img src="docs/screenshots/progress.png" width="230" alt="記録。7日の分数と今日の中身">
</p>

## 声は、端末の中で

聞き取りと読み上げは、端末の中で動きます。ロールプレイの相手と、ホームの応援文だけが Gemini を使います。

**Gemini の API キーはこのリポジトリに入っていません。** 使う人は [Google AI Studio](https://aistudio.google.com/apikey) で自分のキーを作り、アプリの設定に貼ります。キーが無くても、シャドーイング、シナリオ、問題集はそのまま練習できます。

## 動かし方

Android 12 以降です。Android Studio で開いて、端末かエミュレータで実行します。

```powershell
.\gradlew.bat :app:assembleDebug
```
