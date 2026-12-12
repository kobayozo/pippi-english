# ピッピ英語

15分、声に出す。会議の前も、昼休みも、海外の夜も。

車の仕事と毎日の暮らしで使う英語を、口が覚えるまで繰り返すアプリです。単語を眺める時間ではなく、今日口に出す文から始めます。

## ホームに、今日の全体がある

開くと、今日どれだけ声に出したかと、このあとの順番が見えます。シャドーイング3本、シナリオ2本、ロールプレイ1本、復習は最大5問です。

<p align="center">
  <img src="docs/screenshots/home.png" width="260" alt="ホーム。今日の進みと、15分の順番">
</p>

話せる相手は会議だけではありません。職場の仲間、海外の一日、趣味やプライベートも、同じ場所から選べます。

<p align="center">
  <img src="docs/screenshots/home-scenes.png" width="260" alt="話せる場面。会議、職場、海外、趣味">
</p>

分数の下には、その時間だけの短い応援が一言添わります。

## 練習は、三つの入り方

お手本に重ねる。答えを隠して言う。相手のセリフに、自分の言葉で返す。場面は、入ったあとに絞り込めます。

<p align="center">
  <img src="docs/screenshots/practice.png" width="260" alt="練習。シャドーイング、シナリオ、ロールプレイ">
</p>

## 今日の15分は、短い文から

セットはシャドーイングから始まります。日本語を見て、英語を同じリズムで口に出します。色の付いた語だけ、タップして辞書を開きます。

<p align="center">
  <img src="docs/screenshots/daily.png" width="230" alt="今日の15分。シャドーイングから始まる">
  <img src="docs/screenshots/shadowing.png" width="230" alt="シャドーイング。日本語のあと英語を声に出す">
  <img src="docs/screenshots/dictionary.png" width="230" alt="辞書。語の意味と例">
</p>

## 先に言って、あとで見る

シナリオは、英語を口にしてから模範を見ます。文には MCU、SoC、PHY、AUTOSAR の技術領域が付いています。

<p align="center">
  <img src="docs/screenshots/drill.png" width="230" alt="シナリオ練習。答えを隠して先に言う">
  <img src="docs/screenshots/drill-answer.png" width="230" alt="言ったあとに模範解答を見る">
</p>

## 相手がいる会話

ロールプレイは、標準化や客先だけでなく、職場や海外の会話も選べます。詰まった切り返しだけ、模範を見て声に出せます。

<p align="center">
  <img src="docs/screenshots/roleplay-list.png" width="230" alt="ロールプレイの場面と技術領域">
  <img src="docs/screenshots/roleplay.png" width="230" alt="相手のセリフに英語で返す">
  <img src="docs/screenshots/roleplay-model.png" width="230" alt="模範解答を見て声に出す">
</p>

## 残す文と、続いた日

問題集で、復習に入れる文を選びます。記録では、続いた日数と、今日の練習が全体のどこまで進んだかを見ます。

<p align="center">
  <img src="docs/screenshots/workbook.png" width="230" alt="問題集。文を復習に入れる">
  <img src="docs/screenshots/progress.png" width="230" alt="記録。7日と今日の中身">
</p>

## 声は、端末の中で

聞き取りと読み上げは、端末の中で動きます。ロールプレイの相手と、ホームの応援文だけが Gemini を使います。

**Gemini の API キーはこのリポジトリに入っていません。** 使う人は [Google AI Studio](https://aistudio.google.com/apikey) で自分のキーを作り、アプリの設定に貼ります。キーが無くても、シャドーイング、シナリオ、問題集はそのまま練習できます。

## 動かし方

Android 12 以降です。Android Studio で開いて、端末かエミュレータで実行します。

```powershell
.\gradlew.bat :app:assembleDebug
```
