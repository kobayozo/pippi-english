package com.englishtrainer.automotive.domain.model

fun memorizationChunks(text: String): List<String> {
    val parts = text
        .split(Regex("(?<=[.!?])\\s+(?=[A-Z])|(?<=[,;:])\\s+"))
        .flatMap { piece ->
            piece.split(Regex("\\s+(?=\\b(?:and|but|so|because|if|when)\\b)", RegexOption.IGNORE_CASE))
        }
        .map { it.trim().trim(',') }
        .filter { it.length > 1 }
    return parts.ifEmpty { listOf(text.trim()) }
}

object OpeningTranslations {
    private val byId = mapOf(
        "sc_std_oppose" to "Option Bを必須にする提案が出ています。簡易投票の前にコメントはありますか？",
        "sc_tech_latency" to "エンドツーエンドで10msを目標にしています。そちらのチームはコミットできますか？",
        "sc_conf_qa" to "なぜGPUベースのベースラインと比較しなかったのですか？",
        "sc_panel" to "前の発言者の、Adaptive AUTOSARの成熟度についての主張に、短く反応してもらえますか？",
        "sc_vendor_mcu" to "参加ありがとうございます。AAシリコンについて、何を明確にしたいですか？",
        "sc_spec_phy" to "データシートを一緒に確認できます。どこから始めますか？",
        "sc_autosar_if" to "Complex Driverは薄く保ちたいです。提案は何ですか？",
        "sc_oem_proposal" to "提案アーキテクチャが次期プラットフォームに合う理由を説明してください。",
        "sc_customer_objection" to "率直に言うと、提案は高く、SOPの時期に対して成熟度が足りないように見えます。",
        "sc_joint_review" to "こちらのRF要件と、先月コミットした内容の間にギャップがあります。",
        "sc_vendor_autosar" to "こちら側に、まだ必要な文書は何ですか？",
        "sc_oem_poc" to "興味深い提案です。今日、具体的に何を決めてほしいですか？",
        "sc_std_terminology" to "用語の不統一を指摘するメンバーがいます。どう解消しますか？",
        "sc_tech_thermal" to "ソーク試験でサーマルスロットルが出ています。緩和策は何ですか？",
        "sc_vendor_supply" to "いまリードタイムは流動的です。こちらにどんな確約が必要ですか？",
        "sc_work_lunch" to "昼、空いてる？下の店にしようかと思って。",
        "sc_work_blocked" to "割り込んでごめん。今朝からビルドが失敗している。このエラー、分かる？",
        "sc_life_cafe" to "こんにちは。ご注文はお決まりですか？",
        "sc_life_landlord" to "こんにちは。部屋に問題があるということでしたね。",
        "sc_priv_weekend" to "今週末、予定ある？街の外に出たい。",
        "sc_priv_hobby" to "仕事をしていないとき、何をしている？また走り始めた。"
    )

    fun of(scenarioId: String): String? = byId[scenarioId]
}

object ScenarioModelAnswers {
    fun of(scenarioId: String): List<Pair<String, String>> = byId[scenarioId].orEmpty()

    private val byId = mapOf(
        "sc_std_oppose" to listOf(
            "丁寧" to "I support keeping this optional until we have interoperability evidence.",
            "簡潔" to "I'd rather not make Option B mandatory without interoperability data."
        ),
        "sc_tech_latency" to listOf(
            "丁寧" to "Ten milliseconds is tight once we include MCU interrupt latency and PHY delay. Could we revisit the budget?",
            "簡潔" to "10 ms looks optimistic given the MCU and PHY delays."
        ),
        "sc_conf_qa" to listOf(
            "丁寧" to "We didn't include a GPU baseline in this study. I can follow up with that comparison after the session.",
            "簡潔" to "A GPU baseline is outside this paper. I'll follow up offline."
        ),
        "sc_panel" to listOf(
            "丁寧" to "I agree maturity has improved, with one caveat: integration effort is still high for safety-related partitions.",
            "簡潔" to "Adaptive AUTOSAR is usable, but safety integration is still heavy."
        ),
        "sc_vendor_mcu" to listOf(
            "丁寧" to "Could you confirm the clock constraints, whether this ERRATA applies to AA silicon, and the supply commitment?",
            "簡潔" to "Please confirm clock limits, the AA ERRATA, and supply."
        ),
        "sc_spec_phy" to listOf(
            "丁寧" to "The datasheet is ambiguous on the test conditions. What is guaranteed for RX sensitivity at 85C?",
            "簡潔" to "What RX sensitivity do you guarantee at 85C, and under which conditions?"
        ),
        "sc_autosar_if" to listOf(
            "丁寧" to "I propose a thin Complex Driver, with the application interface going through the RTE.",
            "簡潔" to "Keep the Complex Driver thin and pass the interface through the RTE."
        ),
        "sc_oem_proposal" to listOf(
            "丁寧" to "The value for your next platform is fewer ECU crossings and more deterministic latency.",
            "簡潔" to "This cuts ECU crossings and makes latency more deterministic."
        ),
        "sc_customer_objection" to listOf(
            "丁寧" to "I hear the cost and maturity concern. The BOM delta is offset by lower validation effort, and we can phase the work to your SOP.",
            "簡潔" to "Cost is higher, but validation savings and a phased plan fit your SOP."
        ),
        "sc_joint_review" to listOf(
            "丁寧" to "You're right, there is a gap. We can close it with an alternative RF configuration and a revised milestone.",
            "簡潔" to "We missed the RF target. Here's an alternative and a new milestone."
        ),
        "sc_vendor_autosar" to listOf(
            "丁寧" to "We still need written guidance on the Complex Driver boundary and the safety-manual section on diagnostic coverage.",
            "簡潔" to "Please send the Complex Driver boundary note and the safety-manual section."
        ),
        "sc_oem_poc" to listOf(
            "丁寧" to "Today I'd like agreement on a two-month PoC, the acceptance criteria, and the date of the next review.",
            "簡潔" to "Let's decide the PoC scope, the pass criteria, and the next review date."
        ),
        "sc_std_terminology" to listOf(
            "丁寧" to "I suggest we align the draft with the existing ISO definition and note the remaining open term.",
            "簡潔" to "Use the ISO definition, and flag the term that is still open."
        ),
        "sc_tech_thermal" to listOf(
            "丁寧" to "Could we confirm the soak conditions? We can cap the peak load or improve the thermal path.",
            "簡潔" to "What were the soak conditions? We can reduce peak load or improve cooling."
        ),
        "sc_vendor_supply" to listOf(
            "丁寧" to "We need a firm lead-time commitment, and an alternate part if that date slips.",
            "簡潔" to "Please commit to a lead time, and name an alternate if it slips."
        ),
        "sc_work_lunch" to listOf(
            "丁寧" to "I'm free after stand-up. Let's eat downstairs, and I'll keep the afternoon topic short.",
            "簡潔" to "Lunch downstairs works. I'll mention the afternoon work briefly."
        ),
        "sc_work_blocked" to listOf(
            "丁寧" to "I can look for fifteen minutes now. If it isn't fixed, let's pick it up this afternoon.",
            "簡潔" to "I have fifteen minutes. We can continue this afternoon if it stays broken."
        ),
        "sc_life_cafe" to listOf(
            "丁寧" to "A hot coffee, please, and something small that isn't too sweet.",
            "簡潔" to "Hot coffee, and a small thing that isn't very sweet."
        ),
        "sc_life_landlord" to listOf(
            "丁寧" to "The heater isn't working, and tonight will be cold. Could you look at it today?",
            "簡潔" to "The heater is out. Please come today, tonight is cold."
        ),
        "sc_priv_weekend" to listOf(
            "丁寧" to "Saturday morning is taken. I'm happy to go on Saturday afternoon or Sunday.",
            "簡潔" to "Saturday morning is busy. Afternoon or Sunday works."
        ),
        "sc_priv_hobby" to listOf(
            "丁寧" to "I take photos on weekends. I'm not very good yet, but I enjoy walking around with a camera.",
            "簡潔" to "Weekend photos. I'm still learning, and I like walking with a camera."
        )
    )
}
