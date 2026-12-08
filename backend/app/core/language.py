import re
from dataclasses import dataclass


@dataclass(frozen=True)
class LanguageSpec:
    code: str
    display_name: str
    response_instruction: str


SUPPORTED_LANGUAGES = {
    "english": LanguageSpec(
        code="english",
        display_name="English",
        response_instruction="Reply clearly in simple, friendly Indian English.",
    ),
    "marathi": LanguageSpec(
        code="marathi",
        display_name="Marathi (मराठी)",
        response_instruction="Reply in natural, clear Marathi using Devanagari script (मराठी).",
    ),
    "hindi": LanguageSpec(
        code="hindi",
        display_name="Hindi (हिंदी)",
        response_instruction="Reply in natural, clear Hindi using Devanagari script (हिंदी).",
    ),
    "roman_marathi": LanguageSpec(
        code="roman_marathi",
        display_name="Roman Marathi",
        response_instruction=(
            "The user typed Marathi in Latin/Roman script. Reply naturally in conversational Roman Marathi "
            "(Marathi words written clearly in English/Latin letters) so it is easy to read."
        ),
    ),
    "roman_hindi": LanguageSpec(
        code="roman_hindi",
        display_name="Roman Hindi (Hinglish)",
        response_instruction=(
            "The user typed Hindi in Latin/Roman script. Reply naturally in simple Roman Hindi / Hinglish "
            "(Hindi written clearly in English/Latin letters) so it is easy to read."
        ),
    ),
}

MARATHI_DEVANAGARI_HINTS = (
    "माझ्या", "माझी", "मला", "आहे", "आहेत", "सांगा", "कसा", "कशी", "कसे",
    "तुमच्या", "तुम्ही", "कागदपत्रे", "शेतकरी", "शेतकऱ्यां", "शिष्यवृत्ती",
    "अर्ज", "मिळेल", "हवी", "कोणत्या", "माहिती", "पाहिजे", "शिक्षणासाठी", "नाही",
)

HINDI_DEVANAGARI_HINTS = (
    "मुझे", "मेरी", "मेरा", "किसान", "किसानों", "छात्रवृत्ति", "बताएं", "बताइए",
    "कैसे", "के लिए", "हूँ", "है", "हैं", "करें", "करना", "दस्तावेज़",
    "दस्तावेज", "आवेदन", "जांचें", "मिलेगी", "योजनाएँ", "योजनाओं", "नहीं",
)

ROMAN_MARATHI_TOKENS = {
    "mala", "majha", "majhi", "majhya", "shetkari", "shishyavritti", "kagazpatre",
    "kashi", "kasa", "kase", "pahije", "ahe", "aahe", "sanga", "sang", "shikshan",
    "arj", "kontya", "milte", "miltat", "tumhi", "nako", "naahi",
}

ROMAN_HINDI_TOKENS = {
    "mujhe", "meri", "mera", "kisan", "chhatravritti", "kaise", "kaisa", "aavedan",
    "dastavez", "bataiye", "batao", "hai", "hain", "nahi", "chahiye", "kaunse",
    "kaunsi", "kya", "milegi", "milega", "aap", "mera", "yojanaon",
}

LANGUAGE_ALIASES = {
    "en": "english",
    "en-in": "english",
    "english": "english",
    "mr": "marathi",
    "mr-in": "marathi",
    "marathi": "marathi",
    "hi": "hindi",
    "hi-in": "hindi",
    "hindi": "hindi",
    "roman_mr": "roman_marathi",
    "roman_marathi": "roman_marathi",
    "roman_hi": "roman_hindi",
    "roman_hindi": "roman_hindi",
    "hinglish": "roman_hindi",
}


def detect_query_language(text: str, preferred_language: str = "auto") -> LanguageSpec:
    normalized_pref = (preferred_language or "auto").strip().lower()
    if normalized_pref != "auto" and normalized_pref in LANGUAGE_ALIASES:
        return SUPPORTED_LANGUAGES[LANGUAGE_ALIASES[normalized_pref]]

    content = (text or "").strip()
    has_devanagari = any("\u0900" <= ch <= "\u097f" for ch in content)
    if has_devanagari:
        mr_score = sum(1 for hint in MARATHI_DEVANAGARI_HINTS if hint in content)
        hi_score = sum(1 for hint in HINDI_DEVANAGARI_HINTS if hint in content)
        if mr_score >= hi_score:
            return SUPPORTED_LANGUAGES["marathi"]
        return SUPPORTED_LANGUAGES["hindi"]

    tokens = set(re.findall(r"[a-z0-9]+", content.lower()))
    roman_mr_score = len(tokens & ROMAN_MARATHI_TOKENS)
    roman_hi_score = len(tokens & ROMAN_HINDI_TOKENS)

    if roman_mr_score > 0 and roman_mr_score >= roman_hi_score:
        return SUPPORTED_LANGUAGES["roman_marathi"]
    if roman_hi_score > roman_mr_score:
        return SUPPORTED_LANGUAGES["roman_hindi"]

    return SUPPORTED_LANGUAGES["english"]
