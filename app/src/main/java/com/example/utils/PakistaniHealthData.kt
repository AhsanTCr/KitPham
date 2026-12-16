package com.example.utils

data class EmergencyContact(
    val name: String,
    val nameUr: String,
    val city: String,
    val phone: String,
    val category: String
)

data class HealthTip(
    val id: String,
    val tag: String,
    val titleEn: String,
    val titleUr: String,
    val bodyEn: String,
    val bodyUr: String,
    val readTime: String
)

object PakistaniHealthData {
    val emergencyContacts = listOf(
        EmergencyContact("Rescue 1122 Ambulance & ER", "ریسکیو 1122 ایمرجنسی", "Nationwide (Punjab / KP / GB)", "1122", "National"),
        EmergencyContact("Edhi Ambulance Service", "ایدھی ایمبولینس سروس", "All Pakistan", "115", "National"),
        EmergencyContact("Chhipa Welfare Ambulance", "چھیپا ایمبولینس", "Karachi / Sindh", "1020", "Ambulance"),
        EmergencyContact("National Poison Control (JPMC)", "قومی زہر کنٹرول سینٹر", "Karachi", "021-99201300", "Poison Control"),
        EmergencyContact("Aga Khan University Hospital ER", "آغا خان یونیورسٹی ہسپتال", "Karachi", "021-111-911-911", "Hospital"),
        EmergencyContact("PIMS Hospital Emergency", "پمز ہسپتال ایمرجنسی", "Islamabad", "051-9261170", "Hospital"),
        EmergencyContact("Shifa International Hospital ER", "شفا انٹرنیشنل ہسپتال", "Islamabad", "051-8464646", "Hospital"),
        EmergencyContact("Mayo Hospital Emergency", "میو ہسپتال ایمرجنسی", "Lahore", "042-99211127", "Hospital"),
        EmergencyContact("Shaukat Khanum Cancer Helpline", "شوکت خانم ہیلپ لائن", "Lahore / Peshawar", "042-35905000", "Specialty"),
        EmergencyContact("Lady Reading Hospital ER", "لیڈی ریڈنگ ہسپتال", "Peshawar", "091-9211430", "Hospital"),
        EmergencyContact("Civil / Sandeman Hospital ER", "سول ہسپتال ایمرجنسی", "Quetta", "081-9202018", "Hospital"),
        EmergencyContact("Sehat Tahaffuz Helpline", "صحت تحفظ ہیلپ لائن", "Ministry of Health PK", "1166", "Helpline")
    )

    val healthTips = listOf(
        HealthTip(
            id = "tip_1",
            tag = "Dengue & Fever Safety",
            titleEn = "Never Take Brufen or Aspirin in Suspected Dengue Fever",
            titleUr = "ڈینگی بخار کے شبہے میں بروفین یا اسپرین ہرگز نہ لیں",
            bodyEn = "During Pakistan's post-monsoon dengue season, NSAIDs like Brufen, Ponstan, and Aspirin increase internal bleeding risk. Use plain Paracetamol (Panadol) and hydrate with ORS until platelets are checked.",
            bodyUr = "ڈینگی کے موسم میں بروفین، پونسٹان یا اسپرین خون بہنے کا خطرہ بڑھا سکتی ہیں۔ پلیٹلیٹس ٹیسٹ تک صرف سادہ پیناڈول اور نمکول (ORS) استعمال کریں۔",
            readTime = "2 min read"
        ),
        HealthTip(
            id = "tip_2",
            tag = "Antibiotic Stewardship",
            titleEn = "Stop Self-Medicating Augmentin & Azomax for Viral Colds",
            titleUr = "وائرل نزلہ زکام میں اینٹی بائیوٹکس کا بے جا استعمال روکیں",
            bodyEn = "Over 80% of seasonal sore throats and colds are viral. Unnecessary Augmentin or Azomax drives severe antibiotic resistance in Pakistan and harms gut flora.",
            bodyUr = "موسمی نزلہ زکام اور گلے کی خراش زیادہ تر وائرل ہوتی ہے۔ بلا ضرورت آگمینٹن یا ایزومیکس لینے سے جراثیم میں مزاحمت پیدا ہوتی ہے۔",
            readTime = "3 min read"
        ),
        HealthTip(
            id = "tip_3",
            tag = "Summer & Storage",
            titleEn = "Protect Insulin & Antibiotics from 45°C Pakistani Heat",
            titleUr = "پاکستان کی شدید گرمی میں انسولین اور شربت خراب ہونے سے بچائیں",
            bodyEn = "Never leave insulin pens, Angised, or reconstituted antibiotic syrups in cars or warm kitchens. Unopened insulin must stay at 2–8°C (fridge door shelf, never freezer).",
            bodyUr = "انسولین، اینجیسڈ اور اینٹی بائیوٹک شربت کو دھوپ یا گرم کمرے میں نہ رکھیں۔ بند انسولین کو فریج (2 سے 8 ڈگری) میں رکھیں، فریزر میں ہرگز نہ جمائیں۔",
            readTime = "2 min read"
        ),
        HealthTip(
            id = "tip_4",
            tag = "Cardiac Safety",
            titleEn = "Taking Plavix (Clopidogrel)? Avoid Risek/Nexum!",
            titleUr = "دل کی دوا پلیکس (Clopidogrel) کے ساتھ رائزک یا نیکسوم نہ لیں",
            bodyEn = "Omeprazole (Risek) and Esomeprazole (Nexum) block liver activation of Clopidogrel, raising stent clot risk. Ask your cardiologist about Pantoprazole or Famotidine instead.",
            bodyUr = "رائزک اور نیکسوم پلیکس کے اثر کو کم کر سکتی ہیں۔ دل کے مریض معدے کے لیے ڈاکٹر کے مشورے سے پینٹوپرازول یا فیموٹڈین استعمال کریں۔",
            readTime = "2 min read"
        ),
        HealthTip(
            id = "tip_5",
            tag = "Hydration & Heatstroke",
            titleEn = "Mix Nimkol (ORS) in Exactly 1 Liter of Clean Water",
            titleUr = "نمکول (ORS) ہمیشہ پورے ایک لیٹر صاف پانی میں گھولیں",
            bodyEn = "Using less water makes ORS overly salty and dangerous for children. Discard any leftover ORS solution after 24 hours and pair with Zincat syrup during pediatric diarrhea.",
            bodyUr = "کم پانی میں نمکول گھولنے سے نمکیات کی زیادتی ہو سکتی ہے۔ 24 گھنٹے بعد بچا ہوا محلول ضائع کر دیں۔",
            readTime = "2 min read"
        ),
        HealthTip(
            id = "tip_6",
            tag = "Medication Timing",
            titleEn = "Separate Thyroxine, Iron & CaC-1000 by 4 Hours",
            titleUr = "تھائیرائیڈ، آئرن اور کیلشیم کی گولیوں میں 4 گھنٹے کا وقفہ رکھیں",
            bodyEn = "Calcium (CaC-1000) and Iron (Sangobion) bind Levothyroxine in the stomach and block absorption. Take Thyroxine first thing with plain water 45 mins before breakfast.",
            bodyUr = "کیلشیم اور آئرن تھائیرائیڈ کی دوا کو جذب ہونے سے روکتے ہیں۔ تھائیروکسن صبح نہار منہ سادے پانی کے ساتھ لیں۔",
            readTime = "2 min read"
        )
    )
}
