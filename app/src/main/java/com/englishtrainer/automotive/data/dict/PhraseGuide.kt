package com.englishtrainer.automotive.data.dict

data class PhraseNote(
    val phrase: String,
    val translationJa: String,
    val stockJa: String,
    val whyJa: String,
    val exampleEn: String,
    val exampleJa: String
)

object PhraseGuide {
    fun spans(text: String): List<Pair<IntRange, PhraseNote>> {
        val used = BooleanArray(text.length)
        val found = mutableListOf<Pair<IntRange, PhraseNote>>()
        notes.sortedByDescending { it.phrase.length }.forEach { note ->
            var from = 0
            while (from < text.length) {
                val index = text.indexOf(note.phrase, from, ignoreCase = true)
                if (index < 0) break
                val end = index + note.phrase.length
                if ((index until end).all { !used[it] }) {
                    for (i in index until end) used[i] = true
                    found += (index until end) to note
                }
                from = index + note.phrase.length
            }
        }
        return found.sortedBy { it.first.first }
    }

    private fun n(
        phrase: String,
        translationJa: String,
        stockJa: String,
        whyJa: String,
        exampleEn: String,
        exampleJa: String
    ) = PhraseNote(phrase, translationJa, stockJa, whyJa, exampleEn, exampleJa)

    private val notes = listOf(
        n(
            "If I understand correctly",
            "理解が正しければ",
            "定番の確認です。",
            "相手の優先を、こちらの言葉で言い直して確認する型です。断定しないので、相手は yes か訂正だけで返せます。優先が不明なときに、空の What is your priority? より先に進みます。",
            "If I understand correctly, your priority is schedule over new features.",
            "理解が正しければ、新機能より日程のほうが優先です。"
        ),
        n(
            "your priority is",
            "あなたの優先は",
            "通例の言い方です。",
            "priority is の後ろに、上に置くものを置きます。相手の課題をこちらの推測として言えるので、優先順位の確認に使います。",
            "If I understand correctly, your priority is safety over cost.",
            "理解が正しければ、費用より安全のほうが優先です。"
        ),
        n(
            "over peak throughput",
            "ピークスループットよりも",
            "定番の比較です。",
            "A over B は、A を B より上に置く通例です。over の後ろが、優先しない側です。versus や rather than も同じ働きをします。",
            "Your priority is deterministic latency over peak throughput.",
            "優先は、ピークスループットより、遅れがぶれないことです。"
        ),
        n(
            "top priority versus",
            "と比べて最優先",
            "定番の比較です。",
            "top priority versus は、二つを並べてどちらが上かを聞く型です。versus の後ろが、比較の相手です。",
            "Is deterministic latency your top priority versus peak throughput?",
            "決定的な遅延は、ピークスループットと比べて最優先ですか？"
        ),
        n(
            "rather than",
            "ではなく",
            "通例の比較です。",
            "rather than の後ろが、優先しない側です。over や versus と同じく、選ぶものと捨てるものを一文に置けます。",
            "Should we optimize for latency rather than peak throughput?",
            "ピークスループットではなく、遅延のほうを優先しますか？"
        ),
        n(
            "Just to confirm",
            "確認ですが",
            "定番の前置きです。",
            "決める直前に、優先をもう一度固定するときに置きます。新しい話題ではなく、今の理解の確認だと伝わります。",
            "Just to confirm, is schedule the top priority?",
            "確認ですが、日程が最優先ですか？"
        ),
        n(
            "I'd like to raise a concern",
            "懸念を出したいです",
            "定番の切り出しです。",
            "相手の数字を頭ごなしに否定せず、懸念として場に出します。I'd like to があるので、反対ではなく確認の申し出に聞こえます。",
            "I'd like to raise a concern about the thermal margin.",
            "熱の余裕について、懸念を出したいです。"
        ),
        n(
            "under peak load",
            "ピーク負荷のときに",
            "通例の条件です。",
            "問題が出る条件を後ろに置きます。常にダメだと言わず、ピークのときに限ると切れます。",
            "The delay shows up under peak load.",
            "その遅延は、ピーク負荷のときに出ます。"
        ),
        n(
            "seems optimistic",
            "楽観的に見えます",
            "定番の柔らかい反対です。",
            "見積もりが甘すぎる、を seems で推測にします。wrong と言わずに、根拠を given の後ろへ続けられます。",
            "The schedule seems optimistic given the silicon date.",
            "シリコンの日付を考えると、その日程は楽観的に見えます。"
        ),
        n(
            "Could we separate",
            "分けてよいですか",
            "定番の議題整理です。",
            "混ざった話題を分ける依頼です。Could we は命令ではなく提案なので、会議の途中で先に言えます。",
            "Could we separate cost from schedule?",
            "費用と日程を分けてよいですか？"
        ),
        n(
            "time-box",
            "時間を区切って終える",
            "会議の定番語です。",
            "議論に制限時間を付けて、その場で閉じるという意味です。話題を分けたあと、どちらから終えるかを言えます。",
            "Let's time-box the thermal topic to ten minutes.",
            "熱の話題は10分で区切って閉じましょう。"
        ),
        n(
            "with one caveat",
            "ただし一つ条件があります",
            "定番の条件付き賛成です。",
            "支持したうえで、留保を一つだけ残します。caveat は反対ではなく、ただし、です。",
            "I can support the proposal with one caveat on the test data.",
            "試験データについて一つ条件を付けて、その提案は支持できます。"
        ),
        n(
            "with a caveat",
            "条件を一つ付けて",
            "定番の条件付き賛成です。",
            "with a caveat on の後ろに、留保の中身を置きます。賛成だけが議事に残るのを防げます。",
            "We can accept it, with a caveat on the schedule.",
            "日程に一つ条件を付けて、受け入れられます。"
        ),
        n(
            "normative text",
            "規格の本文",
            "規格の通例語です。",
            "守らなければならない本文を指します。説明や注記とは分けて言います。曖昧なときは regarding の後ろに箇所を置きます。",
            "The normative text is ambiguous regarding the test temperature.",
            "試験温度について、規格本文が曖昧です。"
        ),
        n(
            "Due to time",
            "時間の都合で",
            "発表の定番です。",
            "時間が押したときの宣言です。謝って終わらせず、skip と jump to で次に話すことを自分で切ります。",
            "Due to time, I'll skip the backup slides and jump to the results.",
            "時間の都合で、補足は飛ばして結果に進みます。"
        ),
        n(
            "I don't have the exact",
            "正確な値は今ありません",
            "質疑の定番です。",
            "即答できないときに、その場で数字を作りません。後ろに follow up を続けると、いつ返すかまで言えます。",
            "I don't have the exact number here, but I can follow up tomorrow.",
            "正確な数値は今ここにありません。明日追って返します。"
        ),
        n(
            "follow up",
            "あとで返す",
            "定番の持ち帰りです。",
            "この場では答えず、後で個別に返すという約束です。offline が付けば、会場の外で対応する、という意味になります。",
            "I'll follow up with the measurement data.",
            "測定データはあとで返します。"
        ),
        n(
            "What is guaranteed",
            "保証される値は何ですか",
            "仕様質問の定番です。",
            "曖昧な表を、典型値ではなく保証値があるか、に変換します。データシートの読み違いを避けられます。",
            "The table is ambiguous. What is guaranteed at 85C?",
            "表が曖昧です。85℃で保証される値は何ですか？"
        ),
        n(
            "What do you guarantee",
            "何を保証しますか",
            "仕様質問の定番です。",
            "相手に、保証の有無を言わせる短い形です。What is guaranteed と同じ働きです。",
            "What do you guarantee for the supply through SOP?",
            "SOPまでの供給について、何を保証しますか？"
        ),
        n(
            "firm commitment",
            "確約",
            "依頼の定番です。",
            "見込みや予定ではなく、責任を持った確約を求めます。firm があるので、口頭の希望と区別されます。",
            "We need a firm commitment on the sample date.",
            "サンプルの日付について、確約が必要です。"
        ),
        n(
            "written guidance",
            "文書での案内",
            "依頼の定番です。",
            "口頭の説明では受け取らず、文書を求めます。written があるので、会議メモと公式案内を分けられます。",
            "Please provide written guidance on the interface boundary.",
            "インターフェースの境界について、文書で案内してください。"
        ),
        n(
            "applicable to",
            "に適用される",
            "適用範囲の定番です。",
            "不具合や例外が、どの版に効くかを聞きます。the silicon we currently have を続けると、手元の版に限れます。",
            "Is this errata applicable to the silicon we currently have?",
            "このERRATAは、今あるシリコンに適用されますか？"
        ),
        n(
            "The value for your architecture",
            "そちらの構成にとっての価値",
            "提案の定番です。",
            "機能の自慢ではなく、相手の構成にとっての得を主語にします。your があるので、相手の課題の話になります。",
            "The value for your architecture is fewer ECU crossings.",
            "そちらの構成にとっての価値は、ECUをまたぐ回数が減ることです。"
        ),
        n(
            "I hear the cost concern",
            "費用の懸念は受け取りました",
            "反対対応の定番です。",
            "反論の前に、相手の反対を一度受け止めます。そのあとで、相殺や条件を続けます。",
            "I hear the cost concern. The delta is offset by a shorter validation.",
            "費用の懸念は受け取りました。増分は、検証が短くなることで相殺されます。"
        ),
        n(
            "offset by",
            "で相殺される",
            "費用の通例です。",
            "増えた費用が、別の削減とつりあうと言います。高い、を認めたあとに続けると、言い訳に聞こえにくくなります。",
            "The BOM delta is offset by validation savings.",
            "部品費の増分は、検証の削減で相殺されます。"
        ),
        n(
            "The next step is",
            "次の一歩は",
            "締めの定番です。",
            "会議の終わりに、次の行動を主語にします。感想ではなく、次に集まる場と判定条件を置きます。",
            "The next step is a workshop next week with a pass-fail criterion.",
            "次の一歩は、来週、合否条件を付けた検討会です。"
        ),
        n(
            "I propose we revisit",
            "見直すことを提案します",
            "提案の定番です。",
            "今の割り当てを捨てると言わず、もう一度見る、と提案します。revisit はやり直しの通例語です。",
            "I propose we revisit the signal mapping.",
            "信号の割り当てを見直すことを提案します。"
        ),
        n(
            "From the AUTOSAR COM perspective",
            "AUTOSAR COMの観点では",
            "観点を宣言する定番です。",
            "今どの立場で話しているかを先に言います。観点が先にあると、提案がその層の話だと伝わります。",
            "From the AUTOSAR COM perspective, the PDU mapping is inconsistent.",
            "AUTOSAR COMの観点では、PDUの割り当てが一貫していません。"
        ),
        n(
            "Could you say that again",
            "もう一度言ってもらえますか",
            "聞き返しの定番です。",
            "聞き取れなかったことを自分で言わず、もう一度と速さをお願いします。a little more slowly を続けると、急かさずに下ります。",
            "Could you say that again a little more slowly?",
            "もう少しゆっくり、もう一度言ってもらえますか？"
        ),
        n(
            "I can stay until",
            "その時刻まで残れます",
            "条件付きの引き受けの定番です。",
            "残れる時間を先に言います。そのあとで、帰る前の引き継ぎを足せます。",
            "I can stay until six, and I'll write up the handoff before I leave.",
            "6時までは残れます。帰る前に引き継ぎを書いておきます。"
        ),
        n(
            "Could we move to",
            "移ってもよいですか",
            "依頼の定番です。",
            "不満を自分で言ってから、移動をお願いします。自分で頼りの形にすると、相手が断りやすくなります。",
            "The room is quite noisy. Could we move to a quieter room?",
            "部屋がかなり騒がしいです。静かな部屋に移ってもよいですか？"
        )
    )
}
