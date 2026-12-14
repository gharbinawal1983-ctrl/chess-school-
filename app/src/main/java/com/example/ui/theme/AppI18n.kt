package com.example.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

enum class AppLanguage(val code: String, val labelArabic: String, val nativeLabel: String) {
    AUTO("auto", "تلقائي (حسب الجهاز)", "Auto"),
    AR("ar", "العربية (RTL)", "العربية"),
    EN("en", "English (LTR)", "English"),
    FR("fr", "Français (LTR)", "Français")
}

object AppI18n {
    fun resolveEffectiveLanguage(preference: AppLanguage, systemLocale: Locale = Locale.getDefault()): AppLanguage {
        return when (preference) {
            AppLanguage.AR, AppLanguage.EN, AppLanguage.FR -> preference
            AppLanguage.AUTO -> when (systemLocale.language.lowercase()) {
                "en" -> AppLanguage.EN
                "fr" -> AppLanguage.FR
                else -> AppLanguage.AR
            }
        }
    }

    fun layoutDirectionFor(lang: AppLanguage): LayoutDirection {
        val resolved = resolveEffectiveLanguage(lang)
        return if (resolved == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    }

    fun t(lang: AppLanguage, key: String): String {
        val resolved = resolveEffectiveLanguage(lang)
        val table = when (resolved) {
            AppLanguage.EN -> enStrings
            AppLanguage.FR -> frStrings
            AppLanguage.AR, AppLanguage.AUTO -> arStrings
        }
        return table[key] ?: arStrings[key] ?: key
    }

    private val arStrings = mapOf(
        "app_title" to "مدرسة الشطرنج",
        "app_subtitle" to "أكاديميتك العربية المتكاملة للشطرنج",
        "tab_home" to "الرئيسية",
        "tab_analysis" to "التحليل",
        "tab_openings" to "الافتتاحيات",
        "tab_training" to "التدريب",
        "tab_puzzles" to "الألغاز",
        "nav_variants" to "التنويعات (960+)",
        "nav_eco" to "موسوعة ECO",
        "nav_psych_report" to "النفسي والتقرير",
        "nav_ecosystem_lang" to "اللغة والأوفلاين",
        "nav_support" to "ادعمنا",
        "footer_support_link" to "☕ ادعم الموقع",
        "nav_rooms" to "الغرف",
        "nav_repertoire" to "Repertoire شخصي",
        "nav_lessons" to "الدروس",
        "nav_chat_coach" to "Chat Coach",
        "nav_my_stats" to "إحصاءاتي",
        "nav_settings" to "الإعدادات",
        "advanced_section_header" to "الميزات المتقدمة",
        "comp_section_header" to "المنافسة والتدريب المتقدم",
        "offline_banner" to "وضع عدم الاتصال — تتوفر الميزات المحلية والمحرك والتحليلات المحفوظة",
        "variants_title" to "تنويعات الشطرنج",
        "eco_title" to "موسوعة ECO الشاملة (500+ افتتاحية)",
        "psych_title" to "التحليل النفسي والتقرير الأسبوعي",
        "ecosystem_title" to "اللغة والتطبيق والعمل دون اتصال",
        "support_title" to "ادعم «مدرسة الشطرنج»"
    )

    private val enStrings = mapOf(
        "app_title" to "Chess School",
        "app_subtitle" to "Your Complete Free Chess Learning Academy",
        "tab_home" to "Home",
        "tab_analysis" to "Analysis",
        "tab_openings" to "Openings",
        "tab_training" to "Training",
        "tab_puzzles" to "Puzzles",
        "nav_variants" to "Variants (960+)",
        "nav_eco" to "ECO Encyclopedia",
        "nav_psych_report" to "Style & Digest",
        "nav_ecosystem_lang" to "Languages & Offline",
        "nav_support" to "Support Us",
        "footer_support_link" to "☕ Support Chess School",
        "nav_rooms" to "Rooms",
        "nav_repertoire" to "Personal Repertoire",
        "nav_lessons" to "Lessons",
        "nav_chat_coach" to "Chat Coach",
        "nav_my_stats" to "My Stats",
        "nav_settings" to "Settings",
        "advanced_section_header" to "Advanced Features",
        "comp_section_header" to "Competition & Training",
        "offline_banner" to "Offline Mode — Local Engine & Saved Analyses Available",
        "variants_title" to "Chess Variants (960, KotH, 3-Check, Antichess)",
        "eco_title" to "Full ECO Encyclopedia (500+ Openings)",
        "psych_title" to "Psychological Style & Weekly Digest",
        "ecosystem_title" to "Languages, Mobile & Offline",
        "support_title" to "Support Chess School"
    )

    private val frStrings = mapOf(
        "app_title" to "École d'Échecs",
        "app_subtitle" to "Votre académie gratuite d'apprentissage des échecs",
        "tab_home" to "Accueil",
        "tab_analysis" to "Analyse",
        "tab_openings" to "Ouvertures",
        "tab_training" to "Entraînement",
        "tab_puzzles" to "Problèmes",
        "nav_variants" to "Variantes (960+)",
        "nav_eco" to "Encyclopédie ECO",
        "nav_psych_report" to "Profil & Rapport",
        "nav_ecosystem_lang" to "Langues & Hors Ligne",
        "nav_support" to "Nous soutenir",
        "footer_support_link" to "☕ Soutenir le site",
        "nav_rooms" to "Salles",
        "nav_repertoire" to "Répertoire",
        "nav_lessons" to "Leçons",
        "nav_chat_coach" to "Chat Coach",
        "nav_my_stats" to "Statistiques",
        "nav_settings" to "Paramètres",
        "advanced_section_header" to "Fonctionnalités Avancées",
        "comp_section_header" to "Compétition & Entraînement",
        "offline_banner" to "Mode Hors Ligne — Moteur local & analyses enregistrées disponibles",
        "variants_title" to "Variantes d'Échecs (960, KotH, 3-Échecs, Antichess)",
        "eco_title" to "Encyclopédie ECO complète (500+ ouvertures)",
        "psych_title" to "Profil Psychologique & Bilan Hebdo",
        "ecosystem_title" to "Langues, Mobile & Hors Ligne",
        "support_title" to "Soutenir École d'Échecs"
    )
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.AR }
