package com.example.data

import com.example.model.AdhkarCategory
import com.example.model.DhikrItem
import com.example.model.TasbeehPhrase

object AdhkarCatalog {

    val tasbeehPhrases: List<TasbeehPhrase> = listOf(
        TasbeehPhrase("subhanallah", "سبحان الله", 33),
        TasbeehPhrase("alhamdulillah", "الحمد لله", 33),
        TasbeehPhrase("allahuakbar", "الله أكبر", 34),
        TasbeehPhrase("lailahaillallah", "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", 10),
        TasbeehPhrase("istighfar", "أستغفر الله العظيم وأتوب إليه", 100),
        TasbeehPhrase("hawqalah", "لا حول ولا قوة إلا بالله", 33),
        TasbeehPhrase("salawat", "اللهم صلِّ وسلم على نبينا محمد", 10),
        TasbeehPhrase("tasbeeh_azim", "سبحان الله وبحمده، سبحان الله العظيم", 100)
    )

    val adhkarItems: List<DhikrItem> = listOf(
        // أذكار الصباح
        DhikrItem(
            id = "m1",
            category = AdhkarCategory.MORNING,
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            reference = "رواه مسلم",
            repeatCount = 1
        ),
        DhikrItem(
            id = "m2",
            category = AdhkarCategory.MORNING,
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            reference = "سيد الاستغفار • رواه البخاري",
            repeatCount = 1
        ),
        DhikrItem(
            id = "m3",
            category = AdhkarCategory.MORNING,
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            reference = "رواه أبو داود والترمذي",
            repeatCount = 3
        ),
        DhikrItem(
            id = "m4",
            category = AdhkarCategory.MORNING,
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            reference = "رواه أحمد وأبو داود",
            repeatCount = 3
        ),
        DhikrItem(
            id = "m5",
            category = AdhkarCategory.MORNING,
            text = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            reference = "تُقال سبع مرات",
            repeatCount = 7
        ),

        // أذكار المساء
        DhikrItem(
            id = "e1",
            category = AdhkarCategory.EVENING,
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            reference = "رواه مسلم",
            repeatCount = 1
        ),
        DhikrItem(
            id = "e2",
            category = AdhkarCategory.EVENING,
            text = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            reference = "رواه الترمذي",
            repeatCount = 1
        ),
        DhikrItem(
            id = "e3",
            category = AdhkarCategory.EVENING,
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            reference = "رواه مسلم",
            repeatCount = 3
        ),
        DhikrItem(
            id = "e4",
            category = AdhkarCategory.EVENING,
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي.",
            reference = "رواه أبو داود وابن ماجه",
            repeatCount = 1
        ),

        // بعد الصلاة
        DhikrItem(
            id = "p1",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            reference = "رواه مسلم",
            repeatCount = 1
        ),
        DhikrItem(
            id = "p2",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ.",
            reference = "متفق عليه",
            repeatCount = 1
        ),
        DhikrItem(
            id = "p3",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَاللَّهُ أَكْبَرُ (ثلاثاً وثلاثين).",
            reference = "رواه مسلم",
            repeatCount = 33
        ),
        DhikrItem(
            id = "p4",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ.",
            reference = "رواه أبو داود والنسائي",
            repeatCount = 1
        ),

        // أذكار النوم
        DhikrItem(
            id = "s1",
            category = AdhkarCategory.SLEEP,
            text = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            reference = "رواه البخاري",
            repeatCount = 1
        ),
        DhikrItem(
            id = "s2",
            category = AdhkarCategory.SLEEP,
            text = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            reference = "رواه أبو داود والترمذي",
            repeatCount = 3
        ),
        DhikrItem(
            id = "s3",
            category = AdhkarCategory.SLEEP,
            text = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            reference = "متفق عليه",
            repeatCount = 1
        ),

        // عند الأذان
        DhikrItem(
            id = "a1",
            category = AdhkarCategory.ADHAN,
            text = "أقول مثل ما يقول المؤذن، وعند حي على الصلاة وحي على الفلاح أقول: لا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            reference = "متفق عليه",
            repeatCount = 1
        ),
        DhikrItem(
            id = "a2",
            category = AdhkarCategory.ADHAN,
            text = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ.",
            reference = "دعاء بعد الأذان • رواه البخاري",
            repeatCount = 1
        )
    )
}
