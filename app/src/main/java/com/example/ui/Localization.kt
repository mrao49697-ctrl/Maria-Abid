package com.example.ui

enum class Language {
    URDU, ENGLISH
}

object Trans {
    private val en = mapOf(
        "app_title" to "Flp Tracker",
        "app_sub_title" to "FLP Team CRM",
        "dashboard" to "Dashboard",
        "leads_tracker" to "Leads Tracker",
        "daily_logs" to "Daily Logs",
        "summary_today" to "Today's Summary",
        "total_calls" to "Total Calls",
        "total_trainings" to "Trainings",
        "total_interviews" to "Interviews",
        "total_closings" to "Closings",
        "total_time" to "Total Time",
        "hours" to "hrs",
        "add_lead" to "Add New Lead",
        "edit_lead" to "Edit Lead",
        "name" to "Name",
        "phone" to "Phone Number",
        "status" to "Status",
        "notes" to "Notes (Training progress / completed)",
        "save" to "Save",
        "cancel" to "Cancel",
        "delete" to "Delete",
        "search_hint" to "Search leads by name or number...",
        "no_leads" to "No leads added yet.",
        "no_logs" to "No daily logs added yet.",
        "log_today" to "Log Work for Today",
        "select_date" to "Select Date",
        "time_spent" to "Time Spent (Hours)",
        "interviews" to "Interviews Conducted",
        "trainings" to "Trainings Attended",
        "closings" to "Closings Achieved",
        "calls_made" to "Calls Made Today",
        "save_log" to "Save Daily Log",
        "delete_confirm" to "Are you sure you want to delete this lead?",
        "lead_saved" to "Lead saved successfully!",
        "log_saved" to "Log saved successfully!",
        "called" to "Called",
        "no_response" to "No Response",
        "training_in_progress" to "Training In-Progress",
        "closed" to "Closed",
        "stats_all_time" to "All-Time Stats",
        "today" to "Today",
        "lead_status_changed" to "Status changed!",
        "lang_toggle" to "اردو",
        "not_provided" to "Not provided"
    )

    private val ur = mapOf(
        "app_title" to "ایف ایل پی ٹریکر",
        "app_sub_title" to "ایف ایل پی ٹیم سی آر ایم",
        "dashboard" to "ڈیش بورڈ",
        "leads_tracker" to "لیڈز ٹریکر",
        "daily_logs" to "ڈیلی لاگ",
        "summary_today" to "آج کا خلاصہ",
        "total_calls" to "کل کالز",
        "total_trainings" to "ٹریننگز",
        "total_interviews" to "انٹرویوز",
        "total_closings" to "کلوزنگز",
        "total_time" to "کل ٹائم",
        "hours" to "گھنٹے",
        "add_lead" to "نئی لیڈ شامل کریں",
        "edit_lead" to "لیڈ تبدیل کریں",
        "name" to "نام",
        "phone" to "فون نمبر",
        "status" to "اسٹیٹس",
        "notes" to "نوٹس (ٹریننگ کہاں تک پہنچی)",
        "save" to "محفوظ کریں",
        "cancel" to "کینسل",
        "delete" to "حذف کریں",
        "search_hint" to "نام یا نمبر سے تلاش کریں...",
        "no_leads" to "ابھی تک کوئی لیڈ شامل نہیں کی گئی۔",
        "no_logs" to "ابھی تک کوئی ڈیلی لاگ شامل نہیں کیا گا۔",
        "log_today" to "آج کا کام درج کریں",
        "select_date" to "تاریخ منتخب کریں",
        "time_spent" to "کتنا وقت دیا (گھنٹے)",
        "interviews" to "لیے گئے انٹرویوز",
        "trainings" to "اٹینڈ کی گئی ٹریننگز",
        "closings" to "ہونے والی کلوزنگز",
        "calls_made" to "آج کی گئی کالز",
        "save_log" to "ڈیلی لاگ محفوظ کریں",
        "delete_confirm" to "کیا آپ واقعی اس لیڈ کو حذف کرنا چاہتے ہیں؟",
        "lead_saved" to "لیڈ محفوظ ہو گئی ہے!",
        "log_saved" to "ڈیلی لاگ محفوظ ہو گیا ہے!",
        "called" to "کال کی گئی",
        "no_response" to "کوئی جواب نہیں ملا",
        "training_in_progress" to "ٹریننگ جاری ہے",
        "closed" to "کلوز ہو گیا",
        "stats_all_time" to "مکمل ریکارڈ کا خلاصہ",
        "today" to "آج",
        "lead_status_changed" to "اسٹیٹس تبدیل ہو گیا!",
        "lang_toggle" to "English",
        "not_provided" to "درج نہیں"
    )

    fun get(key: String, lang: Language): String {
        return if (lang == Language.URDU) {
            ur[key] ?: en[key] ?: key
        } else {
            en[key] ?: key
        }
    }
}
