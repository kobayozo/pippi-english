#!/usr/bin/env python3
"""Generate MVP seed content for Automotive English Trainer."""
import json
from pathlib import Path

LANES = [
    "TECHNICAL_MEETING",
    "STANDARDIZATION",
    "CONFERENCE",
    "VENDOR_SPEC",
    "OEM_CUSTOMER",
]

DOMAINS = ["V2X", "MCU", "SoC", "PHY", "AUTOSAR", "Quality"]

CHUNK_BANK = {
    "TECHNICAL_MEETING": [
        ("From an RF perspective, the interference margin looks tight.", "RFの観点では干渉マージンが厳しいです。", "CLARIFY", ["PHY", "V2X"]),
        ("What's the end-to-end latency budget for this use case?", "このユースケースのE2Eレイテンシ予算は何ですか？", "CLARIFY", ["V2X", "Quality"]),
        ("I'd like to raise a concern about interrupt latency on the MCU.", "MCUの割込みレイテンシについて懸念があります。", "CHALLENGE", ["MCU"]),
        ("Can we align on the thermal envelope for the SoC under peak load?", "ピーク負荷時のSoC熱エンベロープを揃えられますか？", "PROPOSE", ["SoC"]),
        ("If we keep the current DMA configuration, we may miss the deadline.", "現状のDMA設定だと期限を逃す可能性があります。", "CHALLENGE", ["MCU"]),
        ("Let's park the diagnostics topic and close the timing first.", "診断は一旦保留して、まずタイミングを閉じましょう。", "TIME_BOX", ["Quality", "AUTOSAR"]),
        ("From the AUTOSAR COM perspective, the PDU mapping needs revisiting.", "AUTOSAR COMの観点ではPDUマッピングの見直しが必要です。", "PROPOSE", ["AUTOSAR"]),
        ("Could you walk us through the boot sequence dependencies?", "ブートシーケンスの依存関係を説明してもらえますか？", "CLARIFY", ["SoC"]),
        ("We should quantify packet error rate under congestion.", "輻輳時のパケットエラー率を定量化すべきです。", "PROPOSE", ["V2X", "PHY"]),
        ("I agree with the direction, with one caveat on functional safety.", "方向性には賛成ですが、機能安全に一点留保があります。", "AGREE_WITH_CAVEAT", ["Quality"]),
        ("Is the watchdog recovery path covered in the FMEA?", "ウォッチドッグ復旧経路はFMEAに含まれていますか？", "CLARIFY", ["MCU", "Quality"]),
        ("Let's separate the PHY issue from the stack scheduling issue.", "PHYの問題とスタックのスケジューリング問題を分けましょう。", "TIME_BOX", ["PHY", "AUTOSAR"]),
    ],
    "STANDARDIZATION": [
        ("I support Option B with one caveat on backward compatibility.", "後方互換に一点留保つきでOption Bを支持します。", "AGREE_WITH_CAVEAT", ["V2X"]),
        ("Could we park this for liaison with the RAN group?", "RANグループへのリエゾン用に一旦保留できますか？", "TIME_BOX", ["V2X"]),
        ("The normative text is ambiguous regarding the measurement condition.", "測定条件に関する規定文が曖昧です。", "SPEC_PROBE", ["PHY", "Quality"]),
        ("I'd like to propose an informative annex for implementation notes.", "実装ノート用の参考附属書を提案したいです。", "PROPOSE", ["AUTOSAR"]),
        ("We object to making this mandatory without interoperability evidence.", "相互運用の証拠なしに必須化することに反対します。", "CHALLENGE", ["V2X"]),
        ("Can we align terminology with the existing ISO definition?", "既存のISO定義と用語を揃えられますか？", "CLARIFY", ["Quality"]),
        ("Please clarify whether this applies to Classic or Adaptive AUTOSAR.", "ClassicとAdaptiveのどちらに適用か明確にしてください。", "CLARIFY", ["AUTOSAR"]),
        ("I suggest we add a shall statement for the minimum TX power.", "最小TX電力のshall文追加を提案します。", "PROPOSE", ["PHY"]),
        ("The current draft conflicts with the earlier contribution on latency.", "現行ドラフトは以前のレイテンシ寄稿と矛盾しています。", "CHALLENGE", ["V2X", "Quality"]),
        ("Let's capture this as a change request with clear acceptance criteria.", "明確な受入基準付きの変更要求として記録しましょう。", "PROPOSE", ["Quality"]),
        ("Is this intended as a profile or a core requirement?", "これはプロファイル想定ですか、コア要件ですか？", "CLARIFY", ["SoC", "V2X"]),
        ("We can live with Option A if the editor notes the open issue.", "編集者が未決事項を注記するならOption Aでも構いません。", "AGREE_WITH_CAVEAT", ["V2X"]),
    ],
    "CONFERENCE": [
        ("The key takeaway is the measured latency under urban congestion.", "要点は都市部輻輳下で測定したレイテンシです。", "VALUE_PITCH", ["V2X"]),
        ("That's outside this slide, but briefly: we used on-device profiling.", "本スライド外ですが簡潔に言うと、端末内プロファイリングを使いました。", "QA_DEFLECT", ["SoC", "MCU"]),
        ("Thank you for the question. We validated this on two PHY boards.", "ご質問ありがとうございます。2種のPHYボードで検証しました。", "CLARIFY", ["PHY"]),
        ("Due to time, I'll skip the appendix and jump to results.", "時間の都合で付録を飛ばし、結果に進みます。", "TIME_BOX", ["Quality"]),
        ("Our contribution focuses on AUTOSAR integration effort, not the RF front-end.", "本発表はRFフロントエンドではなくAUTOSAR統合工数に焦点があります。", "CLARIFY", ["AUTOSAR"]),
        ("I don't have the exact number here, but I can follow up after the session.", "正確な数値は手元にありませんが、会後にフォローします。", "QA_DEFLECT", ["Quality"]),
        ("Compared with prior art, we reduce interrupt jitter by about 30%.", "先行研究と比べ割込みジッタを約30%削減しました。", "VALUE_PITCH", ["MCU"]),
        ("The limitation of this study is the single-antenna configuration.", "本研究の限界はシングルアンテナ構成である点です。", "CLARIFY", ["PHY"]),
        ("I'd welcome offline discussion on the scheduling policy.", "スケジューリング方針はオフラインで議論できれば幸いです。", "NEXT_STEP_CLOSE", ["AUTOSAR"]),
        ("Let me rephrase the claim more carefully.", "主張をもう少し慎重に言い直します。", "CLARIFY", ["Quality"]),
        ("We will release the dataset after internal clearance.", "社内クリアランス後にデータセットを公開します。", "NEXT_STEP_CLOSE", ["V2X"]),
        ("Great question. The SoC thermal throttle did affect the long runs.", "良い質問です。長時間走行ではSoC熱スロットルの影響がありました。", "CLARIFY", ["SoC"]),
    ],
    "VENDOR_SPEC": [
        ("Could you clarify the timing constraint on the SPI chip-select setup?", "SPIチップセレクトのセットアップ時間制約を明確にできますか？", "SPEC_PROBE", ["MCU"]),
        ("We need a firm commitment on sample availability in Q2.", "Q2のサンプル供給について確約が必要です。", "VENDOR_REQUEST", ["SoC"]),
        ("The datasheet is ambiguous on RX sensitivity at 85C.", "85℃時のRX感度についてデータシートが曖昧です。", "SPEC_PROBE", ["PHY"]),
        ("Is this ERRATA applicable to the AA silicon we currently have?", "このERRATAは現行AAシリコンに適用されますか？", "SPEC_PROBE", ["SoC", "MCU"]),
        ("Please confirm min/typ/max for interrupt latency with DMA active.", "DMA動作時の割込みレイテンシのmin/typ/maxを確認してください。", "SPEC_PROBE", ["MCU"]),
        ("We require written guidance for AUTOSAR Complex Driver boundaries.", "AUTOSAR Complex Driver境界の文書化された指針が必要です。", "VENDOR_REQUEST", ["AUTOSAR"]),
        ("Can you share the test conditions behind the TX power figure?", "TX電力値の背景にある試験条件を共有できますか？", "SPEC_PROBE", ["PHY"]),
        ("We need an alternative part recommendation if lead time slips.", "リードタイムがずれた場合の代替品推奨が必要です。", "VENDOR_REQUEST", ["SoC"]),
        ("Does the watchdog support windowed mode in stop mode?", "ストップモードでウォッチドッグのウィンドウモードは使えますか？", "SPEC_PROBE", ["MCU"]),
        ("Please provide a timeline for the next silicon stepping.", "次のシリコンステッピングの日程を提示してください。", "VENDOR_REQUEST", ["SoC"]),
        ("Is coexistence with Wi-Fi 6 validated, or only simulated?", "Wi-Fi 6共存は実測ですか、シミュレーションのみですか？", "SPEC_PROBE", ["PHY", "V2X"]),
        ("We need the safety manual section covering diagnostic coverage.", "診断カバレッジを扱うセーフティマニュアル節が必要です。", "VENDOR_REQUEST", ["Quality", "AUTOSAR"]),
    ],
    "OEM_CUSTOMER": [
        ("If I understand correctly, your priority is deterministic latency.", "理解が正しければ、優先事項は決定的レイテンシです。", "CLARIFY", ["V2X", "Quality"]),
        ("The value for your architecture is fewer ECU crossings.", "御社アーキへの価値はECUまたぎの削減です。", "VALUE_PITCH", ["SoC", "AUTOSAR"]),
        ("Compared with Option A, we reduce integration effort by one BSW layer.", "Option Aと比べBSW層を一つ減らし統合工数を下げます。", "VALUE_PITCH", ["AUTOSAR"]),
        ("I hear the cost concern. The BOM delta is offset by validation savings.", "コスト懸念は理解します。BOM差分は検証コスト削減で相殺されます。", "OBJECTION_HANDLE", ["Quality"]),
        ("We can start with a two-month PoC on one vehicle platform.", "車両1プラットフォームで2か月のPoCから始められます。", "NEXT_STEP_CLOSE", ["V2X"]),
        ("Regarding ASIL, we propose ASIL-B for the communication path.", "ASILについては通信経路をASIL-Bで提案します。", "VALUE_PITCH", ["Quality", "AUTOSAR"]),
        ("Supply risk is mitigated by dual-source on the PHY.", "供給リスクはPHYのデュアルソースで緩和します。", "OBJECTION_HANDLE", ["PHY"]),
        ("Your current MCU headroom may be insufficient under peak V2X load.", "現行MCUの余力はピークV2X負荷では不足する可能性があります。", "CHALLENGE", ["MCU", "V2X"]),
        ("Let's agree on acceptance criteria before we scope the SoW.", "SoWを切る前に受入基準を合意しましょう。", "NEXT_STEP_CLOSE", ["Quality"]),
        ("We can map this onto your existing Adaptive AUTOSAR partition.", "既存のAdaptive AUTOSARパーティションに載せられます。", "VALUE_PITCH", ["AUTOSAR", "SoC"]),
        ("If schedule is the blocker, we can phase RF certification later.", "日程が障壁ならRF認証は後工程にフェーズ分けできます。", "OBJECTION_HANDLE", ["PHY"]),
        ("The next step is a joint architecture workshop next week.", "次のステップは来週の共同アーキワークショップです。", "NEXT_STEP_CLOSE", ["SoC"]),
    ],
}

SHADOW_EXTRA = [
    "We should close the open issue before the next WG call.",
    "Let me restate the requirement in measurable terms.",
    "Please correct me if I misunderstood the constraint.",
    "I'll take an action to provide the measurement data.",
    "This impacts both the PHY calibration and the stack timing.",
]


def model_answers(english_high: str, english_neutral: str):
    return [
        {"politeness": "High", "english": english_high, "noteJa": "丁寧で会議向き"},
        {"politeness": "Neutral", "english": english_neutral, "noteJa": "簡潔で実務向き"},
    ]


SCENARIOS = [
    {
        "id": "sc_std_oppose",
        "title": "Standards WG: constructive objection",
        "situationJa": "標準化WGで競合寄稿の必須化提案が出ている。",
        "userStanceJa": "相互運用データ不足を理由に建設的に反対する。",
        "persona": "WG chair (native English)",
        "lane": "STANDARDIZATION",
        "domainTags": ["V2X", "Quality"],
        "openingLineEn": "We've heard the proposal to make Option B mandatory. Any comments before we move to straw poll?",
    },
    {
        "id": "sc_tech_latency",
        "title": "Tech sync: push back on latency",
        "situationJa": "システム要件のレイテンシがMCU割込みとPHY遅延を無視している。",
        "userStanceJa": "技術根拠を示して押し戻し、現実的な予算を提案する。",
        "persona": "System architect from partner company",
        "lane": "TECHNICAL_MEETING",
        "domainTags": ["MCU", "PHY", "V2X"],
        "openingLineEn": "We're targeting 10 ms end-to-end. Can your team commit to that?",
    },
    {
        "id": "sc_conf_qa",
        "title": "Conference Q&A surprise",
        "situationJa": "学会発表後、想定外の手法比較を聞かれた。",
        "userStanceJa": "60秒で誠実に答え、詳細は会後に回す。",
        "persona": "Conference attendee asking a sharp question",
        "lane": "CONFERENCE",
        "domainTags": ["SoC", "V2X"],
        "openingLineEn": "Why didn't you compare against a GPU-based baseline?",
    },
    {
        "id": "sc_panel",
        "title": "Panel: short comment",
        "situationJa": "パネルで他発表者の主張に短くコメントを求められた。",
        "userStanceJa": "賛同点と懸念を一つずつ述べる。",
        "persona": "Panel moderator",
        "lane": "CONFERENCE",
        "domainTags": ["AUTOSAR", "Quality"],
        "openingLineEn": "What's your quick reaction to the previous speaker's claim on Adaptive AUTOSAR maturity?",
    },
    {
        "id": "sc_vendor_mcu",
        "title": "Vendor call: MCU constraints",
        "situationJa": "MCUベンダにクロック制約・ERRATA・供給を確認する。",
        "userStanceJa": "曖昧さを残さず文書回答を求める。",
        "persona": "Vendor FAE",
        "lane": "VENDOR_SPEC",
        "domainTags": ["MCU", "SoC"],
        "openingLineEn": "Thanks for joining. What would you like to clarify about the AA silicon?",
    },
    {
        "id": "sc_spec_phy",
        "title": "Spec review: PHY datasheet",
        "situationJa": "PHYデータシートの測定条件が不明で保証範囲が読めない。",
        "userStanceJa": "条件を突き、保証可否を明確化させる。",
        "persona": "Vendor applications engineer",
        "lane": "VENDOR_SPEC",
        "domainTags": ["PHY"],
        "openingLineEn": "I can walk you through the datasheet. Where shall we start?",
    },
    {
        "id": "sc_autosar_if",
        "title": "AUTOSAR IF negotiation",
        "situationJa": "BSWとComplex Driverの境界、RTE経由IFで対立している。",
        "userStanceJa": "安全と保守性を軸に合意案を出す。",
        "persona": "Platform software lead",
        "lane": "TECHNICAL_MEETING",
        "domainTags": ["AUTOSAR", "Quality"],
        "openingLineEn": "We prefer keeping the Complex Driver thin. What's your proposal?",
    },
    {
        "id": "sc_oem_proposal",
        "title": "OEM tech proposal",
        "situationJa": "OEMにV2X/MCU/SoC構成を提案する技術会議。",
        "userStanceJa": "要件適合と差別化を明確に説明する。",
        "persona": "OEM technical manager",
        "lane": "OEM_CUSTOMER",
        "domainTags": ["V2X", "MCU", "SoC"],
        "openingLineEn": "Walk me through why your proposed architecture fits our next platform.",
    },
    {
        "id": "sc_customer_objection",
        "title": "Customer objection handling",
        "situationJa": "顧客がコスト・成熟度・AUTOSAR適合を懸念している。",
        "userStanceJa": "懸念を受け止め、根拠と代替で切り返す。",
        "persona": "Customer architecture / purchasing stakeholder",
        "lane": "OEM_CUSTOMER",
        "domainTags": ["AUTOSAR", "Quality"],
        "openingLineEn": "Frankly, your proposal looks expensive and not mature enough for our SOP date.",
    },
    {
        "id": "sc_joint_review",
        "title": "Joint review with customer",
        "situationJa": "仕様ギャップが判明した共同レビュー。",
        "userStanceJa": "ギャップを認め、代替案とマイルストーンを提示する。",
        "persona": "Customer systems engineer",
        "lane": "OEM_CUSTOMER",
        "domainTags": ["PHY", "V2X", "Quality"],
        "openingLineEn": "There's a gap between our RF requirement and what you committed last month.",
    },
    {
        "id": "sc_vendor_autosar",
        "title": "Vendor: AUTOSAR guidance request",
        "situationJa": "ベンダにComplex Driverとセーフティマニュアルの案内を求める。",
        "userStanceJa": "必要成果物と期限を明確に依頼する。",
        "persona": "Vendor product manager",
        "lane": "VENDOR_SPEC",
        "domainTags": ["AUTOSAR", "Quality"],
        "openingLineEn": "What documentation do you still need from our side?",
    },
    {
        "id": "sc_oem_poc",
        "title": "OEM: close a PoC plan",
        "situationJa": "OEMとの提案会議で次アクションが曖昧。",
        "userStanceJa": "PoC範囲・成功基準・日程を合意して閉じる。",
        "persona": "OEM project lead",
        "lane": "OEM_CUSTOMER",
        "domainTags": ["SoC", "V2X"],
        "openingLineEn": "Interesting proposal. What exactly do you want us to decide today?",
    },
    {
        "id": "sc_std_terminology",
        "title": "Standards: terminology alignment",
        "situationJa": "用語が既存ISOとずれているドラフト議論。",
        "userStanceJa": "定義の揃え方を提案する。",
        "persona": "Document editor",
        "lane": "STANDARDIZATION",
        "domainTags": ["Quality", "V2X"],
        "openingLineEn": "Some members flagged inconsistent terminology. How should we resolve it?",
    },
    {
        "id": "sc_tech_thermal",
        "title": "Tech sync: SoC thermal",
        "situationJa": "ピーク負荷時の熱で性能低下が懸念されている。",
        "userStanceJa": "測定条件を確認し、緩和策を提案する。",
        "persona": "Hardware lead",
        "lane": "TECHNICAL_MEETING",
        "domainTags": ["SoC", "Quality"],
        "openingLineEn": "We're seeing thermal throttle in soak tests. What's your mitigation?",
    },
    {
        "id": "sc_vendor_supply",
        "title": "Vendor: supply commitment",
        "situationJa": "量産供給のリードタイムが不透明。",
        "userStanceJa": "確約と代替プランを引き出す。",
        "persona": "Vendor FAE / supply chain contact",
        "lane": "VENDOR_SPEC",
        "domainTags": ["SoC", "PHY"],
        "openingLineEn": "Lead times are fluid right now. What commitment do you need from us?",
    },
]


def build_chunks():
    chunks = []
    for lane, rows in CHUNK_BANK.items():
        for i, (en, ja, move, tags) in enumerate(rows, 1):
            chunks.append(
                {
                    "id": f"chunk_{lane.lower()}_{i:02d}",
                    "english": en,
                    "japanese": ja,
                    "lane": lane,
                    "domainTags": tags,
                    "move": move,
                }
            )
    return chunks


def build_shadowing(chunks):
    items = []
    idx = 1
    # Use chunk English as shadowing core for consistency, then extras.
    for ch in chunks:
        if idx > 40:
            break
        items.append(
            {
                "id": f"shadow_{idx:02d}",
                "text": ch["english"],
                "japanese": ch["japanese"],
                "lane": ch["lane"],
                "domainTags": ch["domainTags"],
            }
        )
        idx += 1
    for text in SHADOW_EXTRA:
        items.append(
            {
                "id": f"shadow_{idx:02d}",
                "text": text,
                "japanese": "会議で使えるつなぎ表現。",
                "lane": "TECHNICAL_MEETING",
                "domainTags": ["Quality"],
            }
        )
        idx += 1
    return items[:45]


def build_drills(chunks):
    drills = []
    # One drill per scenario-like situation from first chunk of each lane + more from banks
    templates = [
        (
            "TECHNICAL_MEETING",
            "進捗会議で相手が楽観的なレイテンシを主張している。",
            "Push back using MCU interrupt and PHY delay.",
            "CHALLENGE",
            ["MCU", "PHY"],
            "I'd like to raise a concern about interrupt latency and PHY delay under peak load.",
            "The latency budget seems optimistic given MCU interrupt and PHY delay.",
        ),
        (
            "TECHNICAL_MEETING",
            "熱問題とスケジューリング問題が混線している。",
            "Separate topics and propose an order.",
            "TIME_BOX",
            ["SoC", "AUTOSAR"],
            "Could we separate the thermal topic from scheduling and close thermal first?",
            "Let's split thermal and scheduling, then time-box thermal.",
        ),
        (
            "STANDARDIZATION",
            "Option B必須化の提案が出た。",
            "Support with a caveat or object constructively.",
            "AGREE_WITH_CAVEAT",
            ["V2X"],
            "I can support Option B with one caveat on interoperability evidence.",
            "Support Option B, with a caveat on interoperability data.",
        ),
        (
            "STANDARDIZATION",
            "測定条件の規定が曖昧。",
            "Probe the normative text.",
            "SPEC_PROBE",
            ["PHY", "Quality"],
            "The normative text is ambiguous regarding the measurement condition. Could we clarify it?",
            "The measurement condition in the draft is ambiguous. Please clarify.",
        ),
        (
            "CONFERENCE",
            "発表時間を超過しそう。",
            "Skip appendix and hit results.",
            "TIME_BOX",
            ["Quality"],
            "Due to time, I'll skip the appendix and jump to the results.",
            "I'll skip the appendix and go to results.",
        ),
        (
            "CONFERENCE",
            "詳細データを即答できない質問が来た。",
            "Deflect politely and offer follow-up.",
            "QA_DEFLECT",
            ["SoC"],
            "I don't have the exact number here, but I can follow up after the session.",
            "I don't have the exact figure now; I'll follow up offline.",
        ),
        (
            "VENDOR_SPEC",
            "データシートの85C感度が不明。",
            "Ask for conditions and guarantee.",
            "SPEC_PROBE",
            ["PHY"],
            "The datasheet is ambiguous on RX sensitivity at 85C. What is guaranteed?",
            "RX sensitivity at 85C is unclear. What do you guarantee?",
        ),
        (
            "VENDOR_SPEC",
            "Q2サンプルが必要。",
            "Request a firm commitment.",
            "VENDOR_REQUEST",
            ["SoC"],
            "We need a firm commitment on sample availability in Q2.",
            "Please commit to Q2 sample availability.",
        ),
        (
            "VENDOR_SPEC",
            "Complex Driver境界の文書が欲しい。",
            "Request AUTOSAR guidance.",
            "VENDOR_REQUEST",
            ["AUTOSAR"],
            "We require written guidance for AUTOSAR Complex Driver boundaries.",
            "Please provide written AUTOSAR Complex Driver boundary guidance.",
        ),
        (
            "VENDOR_SPEC",
            "ERRATA適用範囲が不明。",
            "Probe silicon applicability.",
            "SPEC_PROBE",
            ["MCU", "SoC"],
            "Is this ERRATA applicable to the AA silicon we currently have?",
            "Does this ERRATA apply to our AA silicon?",
        ),
        (
            "OEM_CUSTOMER",
            "OEMに構成提案を説明する。",
            "Pitch value clearly.",
            "VALUE_PITCH",
            ["V2X", "SoC"],
            "The value for your architecture is fewer ECU crossings and more deterministic latency.",
            "This reduces ECU crossings and improves deterministic latency.",
        ),
        (
            "OEM_CUSTOMER",
            "コストが高いと言われた。",
            "Handle the objection.",
            "OBJECTION_HANDLE",
            ["Quality"],
            "I hear the cost concern. The BOM delta is offset by validation savings.",
            "Cost is higher, but validation savings offset the BOM delta.",
        ),
        (
            "OEM_CUSTOMER",
            "提案会議の終わりが曖昧。",
            "Close with next steps.",
            "NEXT_STEP_CLOSE",
            ["SoC", "V2X"],
            "The next step is a joint architecture workshop next week with clear PoC criteria.",
            "Let's close with a workshop next week and PoC acceptance criteria.",
        ),
        (
            "OEM_CUSTOMER",
            "顧客課題の優先順位が不明。",
            "Clarify the customer's priority.",
            "CLARIFY",
            ["Quality", "V2X"],
            "If I understand correctly, your priority is deterministic latency over peak throughput.",
            "Is deterministic latency your top priority versus peak throughput?",
        ),
        (
            "TECHNICAL_MEETING",
            "AUTOSAR COMのPDU割付が怪しい。",
            "Propose revisiting mapping.",
            "PROPOSE",
            ["AUTOSAR"],
            "From the AUTOSAR COM perspective, I propose we revisit the PDU mapping.",
            "We should revisit the AUTOSAR COM PDU mapping.",
        ),
    ]

    for i, (lane, sit, prompt, move, tags, high, neutral) in enumerate(templates, 1):
        drills.append(
            {
                "id": f"drill_{i:02d}",
                "situationJa": sit,
                "promptEn": prompt,
                "lane": lane,
                "domainTags": tags,
                "expectedMove": move,
                "modelAnswers": model_answers(high, neutral),
            }
        )
    return drills


def main():
    chunks = build_chunks()
    shadowing = build_shadowing(chunks)
    drills = build_drills(chunks)
    scenarios = SCENARIOS

    assert len(chunks) == 60, len(chunks)
    assert len(shadowing) == 45, len(shadowing)
    assert len(drills) == 15, len(drills)
    assert len(scenarios) == 15, len(scenarios)
    vendor = sum(1 for s in scenarios if s["lane"] == "VENDOR_SPEC")
    oem = sum(1 for s in scenarios if s["lane"] == "OEM_CUSTOMER")
    assert vendor >= 4 and oem >= 4, (vendor, oem)

    out = {
        "chunks": chunks,
        "shadowing": shadowing,
        "drills": drills,
        "scenarios": scenarios,
    }
    path = Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "assets" / "content" / "seed.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Wrote {path}")
    print(f"chunks={len(chunks)} shadowing={len(shadowing)} drills={len(drills)} scenarios={len(scenarios)}")


if __name__ == "__main__":
    main()
