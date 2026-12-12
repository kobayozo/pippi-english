package com.englishtrainer.automotive.data.dict

import com.englishtrainer.automotive.domain.model.WordDetail

object WordGlossary {
    fun isDifficult(raw: String): Boolean {
        val letters = raw.filter { it.isLetter() }
        if (letters.isEmpty()) return false
        val key = letters.lowercase()
        if (key in easyWords) return false
        if (letters.length >= 2 && letters.all { it.isUpperCase() }) return true
        if (lookup(raw) != null) return true
        return key.length >= 8
    }

    fun lookup(raw: String): WordDetail? {
        val key = raw.lowercase().filter { it.isLetter() }
        if (key.isBlank()) return null
        entries[key]?.let { return it }
        val stem = when {
            key.endsWith("ies") && key.length > 4 -> key.dropLast(3) + "y"
            key.endsWith("ing") && key.length > 5 -> key.dropLast(3)
            key.endsWith("ed") && key.length > 4 -> key.dropLast(2)
            key.endsWith("es") && key.length > 4 -> key.dropLast(2)
            key.endsWith("s") && key.length > 3 -> key.dropLast(1)
            else -> null
        }
        return stem?.let { entries[it] }
    }

    private val easyWords = setOf(
        "a", "an", "the", "is", "are", "was", "were", "be", "been", "being",
        "to", "of", "in", "on", "for", "with", "at", "by", "from", "into", "about",
        "over", "after", "before", "and", "or", "but", "if", "as", "than", "then",
        "so", "because", "when", "where", "we", "you", "they", "it", "this", "that",
        "these", "those", "i", "he", "she", "have", "has", "had", "do", "does", "did",
        "not", "no", "can", "could", "will", "would", "should", "may", "might",
        "our", "your", "their", "its", "my", "what", "which", "who", "how", "there",
        "here", "also", "just", "only", "very", "more", "most", "some", "any", "each"
    )

    private fun e(
        word: String,
        pos: String,
        pron: String,
        meaning: String,
        note: String,
        example: String,
        exampleJa: String
    ) = word to WordDetail(word, pos, pron, meaning, note, example, exampleJa)

    private val entries = mapOf(
        e("latency", "名詞", "/ˈleɪtənsi/", "遅延。信号や処理が届くまでの時間。", "会議では数値と単位をセットで言います。", "We're targeting 10 ms end-to-end latency.", "エンドツーエンドで10msの遅延を目標にしています。"),
        e("interrupt", "名詞・動詞", "/ˌɪntəˈrʌpt/", "割り込み。MCUが今の処理を止めて別の処理に移ること。", "レイテンシの議論で、割り込み遅延を切り分けます。", "The interrupt latency is not in that budget.", "その予算に割り込み遅延は入っていません。"),
        e("phy", "名詞", "/faɪ/", "物理層。ケーブルや電波に一番近い通信の層。", "PHY単体の遅延と、システム全体の遅延を分けて話します。", "The PHY delay is only part of the path.", "PHYの遅延は経路の一部にすぎません。"),
        e("mcu", "名詞", "/ˌem siː ˈjuː/", "マイクロコントローラ。制御を担う小さな計算機。", "クロック、ERRATA、供給の話でよく出ます。", "Can the MCU meet that interrupt rate?", "その割り込み周期をMCUは満たせますか？"),
        e("soc", "名詞", "/ˌes oʊ ˈsiː/", "システムオンチップ。複数機能を1チップに集積したもの。", "熱、起動、アクセラレータの話と一緒に出ます。", "The SoC throttles after a long soak.", "長いソークのあと、SoCはスロットルします。"),
        e("autosar", "名詞", "/ˈɔːtoʊsɑːr/", "車載ソフトの標準アーキテクチャ。", "ClassicとAdaptiveを取り違えないように言います。", "We want to keep the Complex Driver thin.", "Complex Driverは薄く保ちたいです。"),
        e("interoperability", "名詞", "/ˌɪntərˌɒpərəˈbɪləti/", "相互運用性。別の実装同士がつながって動くこと。", "必須化に反対するときの根拠として使います。", "We still lack interoperability data.", "相互運用のデータがまだ足りません。"),
        e("mandatory", "形容詞", "ˈmændətɔːri/", "必須の。選ばせずに義務にすること。", "標準化では mandatory と optional を明示します。", "Making Option B mandatory is premature.", "Option Bの必須化は時期尚早です。"),
        e("proposal", "名詞", "/prəˈpoʊzl/", "提案。会議に出す案そのもの。", "賛否の前に、提案の範囲を確認します。", "The proposal ignores the PHY delay.", "その提案はPHY遅延を見ていません。"),
        e("baseline", "名詞", "/ˈbeɪslaɪn/", "比較の基準になる元データや実装。", "なぜその基準と比べたかを一言添えます。", "We did not use the GPU baseline.", "GPUのベースラインは使っていません。"),
        e("maturity", "名詞", "/məˈtʃʊrəti/", "成熟度。製品や規格が実用に耐える度合い。", "SOPや顧客の反対でよく聞かれます。", "It is not mature enough for SOP.", "SOPに対して成熟度が足りません。"),
        e("silicon", "名詞", "/ˈsɪlɪkən/", "実チップ。設計データではなく届いた半導体。", "AAシリコンなど、版を言ってから質問します。", "What should we clarify on AA silicon?", "AAシリコンで何を明確にしますか？"),
        e("errata", "名詞", "/eˈrɑːtə/", "正誤表。チップの既知の不具合一覧。", "回避策があるかを続けて聞きます。", "Does the errata have a workaround?", "そのERRATAに回避策はありますか？"),
        e("datasheet", "名詞", "/ˈdeɪtəʃiːt/", "データシート。仕様の数値が載った公式資料。", "ページや条件を指定すると質問が鋭くなります。", "Which datasheet condition is this number from?", "この数値はデータシートのどの条件ですか？"),
        e("throttle", "動詞・名詞", "/ˈθrɒtl/", "性能を意図的に落とすこと。熱などで周波数を下げる。", "いつ、どの条件で起きるかを聞きます。", "Does it throttle during a hot soak?", "高温ソーク中にスロットルしますか？"),
        e("requirement", "名詞", "/rɪˈkwaɪərmənt/", "要件。満たすべき条件。", "数値、条件、合否をセットにします。", "The requirement omits the interrupt path.", "その要件は割り込み経路を省いています。"),
        e("architecture", "名詞", "/ˈɑːrkɪtektʃər/", "アーキテクチャ。構成の骨格。", "提案では、なぜその構成が次のプラットフォームに合うかを言います。", "This architecture fits the next platform.", "この構成は次期プラットフォームに合います。"),
        e("objection", "名詞", "/əbˈdʒekʃn/", "反対意見。受け入れられない点の指摘。", "反対だけで終えず、代わりの一歩を添えます。", "My objection is the missing field data.", "反対の理由は、現場データがないことです。"),
        e("schedule", "名詞", "/ˈskedʒuːl/", "日程、スケジュール。", "リスクと一緒に、何が日程を押すかを言います。", "The schedule assumes silicon in June.", "この日程は6月のシリコンを前提にしています。"),
        e("pilot", "名詞・動詞", "/ˈpaɪlət/", "試験導入。全体必須の前に小さく試すこと。", "必須化を止める代替案として使います。", "Let's pilot it before making it mandatory.", "必須にする前に試験導入しましょう。"),
        e("bottleneck", "名詞", "/ˈbɒtlnek/", "ボトルネック。全体を遅くしている箇所。", "どこが律速かを主語にして言います。", "Integration is the bottleneck, not the PHY.", "律速はPHYではなく統合です。"),
        e("commit", "動詞", "/kəˈmɪt/", "確約する。数字や日程に責任を持つ。", "確約できないときは、条件を付けて言います。", "We can commit if the clock stays at 240 MHz.", "クロックが240MHzのままなら確約できます。"),
        e("clarify", "動詞", "/ˈklærəfaɪ/", "明確にする。曖昧な点を聞き返す。", "会議で止まったときの最初の一手です。", "Could you clarify the pass-fail criterion?", "合否の基準を明確にしてもらえますか？"),
        e("interface", "名詞", "/ˈɪntərfeɪs/", "インターフェース。部品同士の境界面やAPI。", "誰がどこを所有するかを続けます。", "Who owns this software interface?", "このソフトのインターフェースの担当は誰ですか？"),
        e("constraint", "名詞", "/kənˈstreɪnt/", "制約。守れない条件。", "クロック、熱、メモリなど種類を言います。", "The clock constraint comes from the MCU.", "クロック制約はMCU側から来ています。"),
        e("jitter", "名詞", "/ˈdʒɪtər/", "ゆらぎ。周期や到着時刻のばらつき。", "遅延の平均値と分けて話します。", "Average latency is fine, but jitter is not.", "平均遅延は良いですが、ジッタがダメです。"),
        e("bandwidth", "名詞", "/ˈbændwɪdθ/", "帯域。単位時間に送れる量。", "ピークと平均のどちらを言っているか確認します。", "Is that bandwidth a peak or an average?", "その帯域はピークですか、平均ですか？"),
        e("firmware", "名詞", "/ˈfɜːrmwer/", "ファームウェア。機器に載る制御ソフト。", "版番号を添えると仕様質問が具体的になります。", "Which firmware revision shows this errata?", "このERRATAが出るファームの版はどれですか？"),
        e("compliance", "名詞", "/kəmˈplaɪəns/", "適合。規格や要求を満たしていること。", "どの規格の、どの条項かを指定します。", "We need evidence of spec compliance.", "仕様適合の根拠が必要です。"),
        e("criteria", "名詞", "/kraɪˈtɪriə/", "基準。合否を分ける条件。criterion の複数。", "単数は criterion です。", "What is the acceptance criterion?", "受け入れ基準は何ですか？"),
        e("criterion", "名詞", "/kraɪˈtɪriən/", "基準。合否を分ける一つの条件。", "複数にするときは criteria。", "That criterion is not testable.", "その基準は試験できません。"),
        e("stakeholder", "名詞", "/ˈsteɪkhoʊldər/", "関係者。決定に関わる人や部署。", "次のアクションの持ち主を聞くときに使います。", "Which stakeholder can approve the waiver?", "そのwaiverを承認できる関係者は誰ですか？"),
        e("caveat", "名詞", "/ˈkæviæt/", "但し書き。同意するときの留保。", "賛成してから条件を足す型です。", "I agree, with one caveat on the schedule.", "賛成です。ただし日程に一つ条件があります。"),
        e("workaround", "名詞", "/ˈwɜːrkəraʊnd/", "回避策。不具合を別の手順で避ける方法。", "恒久対策と一時対策を分けます。", "Is the workaround acceptable for SOP?", "その回避策はSOPで許容できますか？"),
        e("soak", "名詞・動詞", "/soʊk/", "ソーク。高温などの状態を長く保つ試験。", "時間と温度を添えます。", "After a 2-hour hot soak, it throttles.", "2時間の高温ソークのあと、スロットルします。"),
        e("integration", "名詞", "/ˌɪntɪˈɡreɪʃn/", "統合。部品を組み合わせて動かすこと。", "単体性能と統合後の差を話題にします。", "The gap shows up in system integration.", "差はシステム統合で出ます。"),
        e("milestone", "名詞", "/ˈmaɪlstoʊn/", "マイルストーン。日程上の区切り。", "次に何を決めるかを結びます。", "The next milestone is the architecture freeze.", "次の区切りはアーキテクチャの凍結です。"),
        e("waiver", "名詞", "/ˈweɪvər/", "適用除外。規格や要求を一時的に免除すること。", "誰が承認するかをセットで言います。", "A waiver needs the customer's approval.", "適用除外には顧客の承認が必要です。"),
        e("dependency", "名詞", "/dɪˈpendənsi/", "依存関係。これが終わらないと次に進めないもの。", "持ち主と期限を聞きます。", "This action has a dependency on the vendor.", "この作業はベンダ待ちです。"),
        e("tradeoff", "名詞", "/ˈtreɪdɒf/", "トレードオフ。一方を取ると他方が犠牲になる関係。", "何と何を交換しているかを明示します。", "The tradeoff is cost versus schedule.", "引き換えは費用と日程です。"),
        e("specification", "名詞", "/ˌspesɪfɪˈkeɪʃn/", "仕様。守るべき文書化された条件。", "短く spec とも言います。", "Which specification ID is this row?", "この行の仕様IDは何ですか？"),
        e("spec", "名詞", "/spek/", "仕様。specification の短縮。", "IDと版を添えると質問が通ります。", "Please point me to the spec ID.", "仕様IDを示してください。"),
        e("align", "動詞", "/əˈlaɪn/", "揃える、認識を合わせる。", "合意そのものではなく、方向を合わせるときに使います。", "Let's align on the next step.", "次の一歩だけ認識を合わせましょう。"),
        e("defer", "動詞", "/dɪˈfɜːr/", "先送りする。今は決めない。", "いつ戻すかを一緒に言います。", "Can we defer this to the next sync?", "これは次の打ち合わせに回せますか？"),
        e("confirm", "動詞", "/kənˈfɜːrm/", "確認して確かなものにする。", "ベンダへの依頼でよく使います。", "Please confirm the lead time.", "リードタイムを確認してください。"),
        e("lead", "名詞", "/liːd/", "先行時間。ここでは lead time の lead。", "supply とセットで納期の話になります。", "What is the current lead time?", "今のリードタイムはどれくらいですか？"),
        e("は", "助詞", "わ", "話題を示す助詞。", "「AはB」で、Aについて述べる印です。", "The latency is the issue.", "遅延が問題です。"),
        e("を", "助詞", "お", "動作の対象を示す助詞。", "英語では目的語の位置に当たります。", "Please confirm the requirement.", "要件を確認してください。"),
        e("に", "助詞", "に", "行き先、時点、相手を示す助詞。", "期限や相手を言うときに対応します。", "We can commit to June.", "6月に確約できます。"),
        e("が", "助詞", "が", "主語や、対照の焦点を示す助詞。", "新しい情報の主語によく使います。", "The PHY delay is missing.", "PHY遅延が抜けています。"),
        e("で", "助詞", "で", "場所、手段、範囲を示す助詞。", "会議や条件の「で」に対応します。", "We decided it in the working group.", "ワーキンググループで決めました。"),
        e("の", "助詞", "の", "所属や名詞どうしのつながり。", "英語の of や複合名詞に当たることが多いです。", "the MCU clock constraint", "MCUのクロック制約"),
        e("提案", "名詞", "ていあん", "会議に出す案。proposal。", "範囲と、賛成か反対かを続けます。", "The proposal needs field data.", "提案には現場データが必要です。"),
        e("要件", "名詞", "ようけん", "満たすべき条件。requirement。", "数値と合否を添えます。", "The requirement is not testable yet.", "要件はまだ試験できる形ではありません。"),
        e("遅延", "名詞", "ちえん", "届くまでの時間。latency。", "平均、最悪、ジッタを分けます。", "Worst-case latency exceeds the budget.", "最悪遅延が予算を超えています。"),
        e("制約", "名詞", "せいやく", "外せない条件。constraint。", "種類（クロック、熱、メモリ）を言います。", "The thermal constraint is the limiter.", "熱の制約が限界です。"),
        e("仕様", "名詞", "しよう", "文書化された条件。specification。", "IDを言うと会話が具体的になります。", "Please share the spec ID.", "仕様IDを共有してください。"),
        e("確認", "名詞・動詞", "かくにん", "確かめること。confirm。", "何を、いつまでに、を残します。", "Please confirm by Friday.", "金曜までに確認してください。"),
        e("供給", "名詞", "きょうきゅう", "物を届けること。supply。", "リードタイムとセットで聞きます。", "Can you protect the supply through SOP?", "SOPまで供給を守れますか？"),
        e("リスク", "名詞", "りすく", "起きると痛い不確実さ。risk。", "影響と、次の手を一言添えます。", "The schedule risk is the silicon date.", "日程リスクはシリコンの日付です。")
    )
}
