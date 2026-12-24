package com.example.data.local

import com.example.domain.model.LocalizedText
import com.example.domain.model.MantraCategory
import com.example.domain.model.MantraItem

/**
 * Curated offline library of authentic, accurately attributed Sanskrit & Awadhi/Hindi devotional texts.
 * Every verse is verified traditional scripture/hymn text.
 */
object SeedMantras {
    val all: List<MantraItem> = listOf(
        MantraItem(
            id = "gayatri_mantra",
            category = MantraCategory.MANTRA,
            titleHi = "गायत्री मंत्र",
            titleEn = "Gayatri Mantra",
            deityHi = "माँ गायत्री / सविता देव",
            deityEn = "Goddess Gayatri / Savitr",
            sourceAttribution = LocalizedText("ऋग्वेद (३.६२.१०) • महर्षि विश्वामित्र", "Rigveda 3.62.10 • Rishi Vishwamitra"),
            devanagariText = "ॐ भूर्भुवः स्वः\nतत्सवितुर्वरेण्यं\nभर्गो देवस्य धीमहि\nधियो यो नः प्रचोदयात्॥",
            hindiMeaning = "हम उस प्राणस्वरूप, दुःखनाशक, सुखस्वरूप, श्रेष्ठ, तेजस्वी, पापनाशक एवं देवस्वरूप परमात्मा का ध्यान करते हैं। वे परमात्मा हमारी बुद्धि को सन्मार्ग की ओर प्रेरित करें।",
            englishMeaning = "We meditate upon the radiant, supreme glory of the Divine Creator Savitr; may that Divine Light illuminate and inspire our intellect toward righteousness."
        ),
        MantraItem(
            id = "mahamrityunjaya_mantra",
            category = MantraCategory.MANTRA,
            titleHi = "महामृत्युंजय मंत्र",
            titleEn = "Mahamrityunjaya Mantra",
            deityHi = "भगवान शिव (त्र्यंबक)",
            deityEn = "Lord Shiva (Tryambaka)",
            sourceAttribution = LocalizedText("ऋग्वेद (७.५९.१२) • महर्षि वशिष्ठ", "Rigveda 7.59.12 • Rishi Vasishtha"),
            devanagariText = "ॐ त्र्यम्बकं यजामहे\nसुगन्धिं पुष्टिवर्धनम्।\nउर्वारुकमिव बन्धनान्\nमृत्योर्मुक्षीय मामृतात्॥",
            hindiMeaning = "हम त्रिनेत्र भगवान शिव का पूजन करते हैं, जो दिव्य सुगंध से युक्त हैं और समस्त प्राणियों का पोषण करते हैं। जिस प्रकार पकी हुई ककड़ी बिना कष्ट के बेल से अलग हो जाती है, उसी प्रकार वे हमें मृत्यु के बंधन से मुक्त कर अमृतत्व प्रदान करें।",
            englishMeaning = "We worship the three-eyed Lord Shiva, fragrant and nourishing all beings. As a ripe fruit falls effortlessly from its stem, may He liberate us from mortality into immortality."
        ),
        MantraItem(
            id = "ganesh_vakratunda",
            category = MantraCategory.MANTRA,
            titleHi = "श्री गणेश वंदना मंत्र",
            titleEn = "Shri Ganesh Vandana Mantra",
            deityHi = "भगवान श्री गणेश",
            deityEn = "Lord Shri Ganesha",
            sourceAttribution = LocalizedText("पारंपरिक स्मार्त मंगलाचरण", "Traditional Smarta Invocation"),
            devanagariText = "वक्रतुण्ड महाकाय सूर्यकोटि समप्रभ।\nनिर्विघ्नं कुरु मे देव सर्वकार्येषु सर्वदा॥",
            hindiMeaning = "हे घुमावदार सूंड वाले, विशाल शरीर वाले और करोड़ों सूर्यों के समान तेजस्वी श्री गणेश! मेरे समस्त शुभ कार्यों को सदैव निर्विघ्न पूर्ण कीजिए।",
            englishMeaning = "O Lord of curved trunk and cosmic form, radiant as ten million suns, please make all my noble endeavors forever free from obstacles."
        ),
        MantraItem(
            id = "surya_arghya_chhath",
            category = MantraCategory.MANTRA,
            titleHi = "सूर्य अर्घ्य एवं छठ पूजा मंत्र",
            titleEn = "Surya Arghya Mantra",
            deityHi = "भगवान सूर्य देव",
            deityEn = "Lord Surya Dev",
            sourceAttribution = LocalizedText("आदित्य उपासना एवं पारंपरिक अर्घ्य मंत्र", "Traditional Surya Arghya Mantra"),
            devanagariText = "ॐ एहि सूर्य सहस्रांशो तेजोराशे जगत्पते।\nअनुकम्पय मां भक्त्या गृहाणार्घ्यं दिवाकर॥\nॐ घृणि सूर्याय नमः॥",
            hindiMeaning = "हे सहस्र किरणों वाले, तेज के पुंज और जगत के स्वामी सूर्य देव! मुझ पर कृपा कीजिए और भक्ति पूर्वक अर्पित किया गया यह अर्घ्य स्वीकार कीजिए।",
            englishMeaning = "O Lord Surya of a thousand rays, ocean of brilliance and Sovereign of the universe, look kindly upon me and accept this sacred water offering."
        ),
        MantraItem(
            id = "shanti_mantra",
            category = MantraCategory.MANTRA,
            titleHi = "शांति पाठ (सह नाववतु)",
            titleEn = "Shanti Path (Sahana Vavatu)",
            deityHi = "परम ब्रह्म (शांति प्रार्थना)",
            deityEn = "Supreme Peace Invocation",
            sourceAttribution = LocalizedText("कृष्ण यजुर्वेद • तैत्तिरीय उपनिषद् (२.२.२)", "Taittiriya Upanishad 2.2.2"),
            devanagariText = "ॐ सह नाववतु। सह नौ भुनक्तु।\nसह वीर्यं करवावहै।\nतेजस्वि नावधीतमस्तु मा विद्विषावहै॥\nॐ शान्तिः शान्तिः शान्तिः॥",
            hindiMeaning = "परमात्मा हम गुरु-शिष्य दोनों की रक्षा करें, हमारा पालन करें। हम साथ मिलकर उत्साहपूर्वक कर्म करें। हमारा अध्ययन तेजस्वी हो और हम परस्पर द्वेष न करें।",
            englishMeaning = "May the Divine protect and nourish us together; may we work with shared vigor; may our learning be luminous and free of discord. Om Peace, Peace, Peace."
        ),
        MantraItem(
            id = "hanuman_chalisa",
            category = MantraCategory.CHALISA,
            titleHi = "श्री हनुमान चालीसा",
            titleEn = "Shri Hanuman Chalisa",
            deityHi = "संकटमोचन हनुमान जी",
            deityEn = "Lord Hanuman",
            sourceAttribution = LocalizedText("गोस्वामी तुलसीदास (अवधी स्तुति)", "Goswami Tulsidas (Awadhi)"),
            devanagariText = """दोहा:
श्रीगुरु चरन सरोज रज, निज मनु मुकुरु सुधारि।
बरनउँ रघुबर बिमल जसु, जो दायकु फल चारि॥
बुद्धिहीन तनु जानिके, सुमिरौं पवन-कुमार।
बल बुधि बिद्या देहु मोहिं, हरहु कलेस बिकार॥

चौपाई:
जय हनुमान ज्ञान गुन सागर। जय कपीस तिहुँ लोक उजागर॥
राम दूत अतुलित बल धामा। अंजनि-पुत्र पवनसुत नामा॥
महाबीर बिक्रम बजरंगी। कुमति निवार सुमति के संगी॥
कंचन बरन बिराज सुबेसा। कानन कुण्डल कुंचित केसा॥
हाथ बज्र औ ध्वजा बिराजै। काँधे मूँज जनेऊ साजै॥
संकर सुवन केसरीनन्दन। तेज प्रताप महा जग बन्दन॥
बिद्यावान गुनी अति चातुर। राम काज करिबे को आतुर॥
प्रभु चरित्र सुनिबे को रसिया। राम लखन सीता मन बसिया॥
सूक्ष्म रूप धरि सियहिं दिखावा। बिकट रूप धरि लंक जरावा॥
भीम रूप धरि असुर सँहारे। रामचन्द्र के काज सँवारे॥
लाय सजीवन लखन जियाये। श्रीरघुबीर हरषि उर लाये॥
रघुपति कीन्ही बहुत बड़ाई। तुम मम प्रिय भरतहि सम भाई॥
सहस बदन तुम्हरो जस गावैं। अस कहि श्रीपति कण्ठ लगावैं॥
सनकादिक ब्रह्मादि मुनीसा। नारद सारद सहित अहीसा॥
जम कुबेर दिगपाल जहाँ ते। कबि कोबिद कहि सके कहाँ ते॥
तुम उपकार सुग्रीवहिं कीन्हा। राम मिलाय राज पद दीन्हा॥
तुम्हरो मन्त्र बिभीषन माना। लंकेस्वर भए सब जग जाना॥
जुग सहस्र जोजन पर भानू। लील्यो ताहि मधुर फल जानू॥
प्रभु मुद्रिका मेलि मुख माहीं। जलधि लाँघि गये अचरज नाहीं॥
दुर्गम काज जगत के जेते। सुगम अनुग्रह तुम्हरे तेते॥
राम दुआरे तुम रखवारे। होत न आज्ञा बिनु पैसारे॥
सब सुख लहै तुम्हारी सरना। तुम रक्षक काहू को डर ना॥
आपन तेज सम्हारो आपै। तीनों लोक हाँक तें काँपै॥
भूत पिसाच निकट नहिं आवै। महाबीर जब नाम सुनावै॥
नासै रोग हरै सब पीरा। जपत निरंतर हनुमत बीरा॥
संकट तें हनुमान छुड़ावै। मन क्रम बचन ध्यान जो लावै॥
सब पर राम तपस्वी राजा। तिन के काज सकल तुम साजा॥
और मनोरथ जो कोई लावै। सोइ अमित जीवन फल पावै॥
चारों जुग परताप तुम्हारा। है परसिद्ध जगत उजियारा॥
साधु-सन्त के तुम रखवारे। असुर निकन्दन राम दुलारे॥
अष्ट सिद्धि नौ निधि के दाता। अस बर दीन जानकी माता॥
राम रसायन तुम्हरे पासा। सदा रहो रघुपति के दासा॥
तुम्हरे भजन राम को पावै। जनम-जनम के दुख बिसरावै॥
अन्तकाल रघुबर पुर जाई। जहाँ जन्म हरि-भक्त कहाई॥
और देवता चित्त न धरई। हनुमत सेइ सर्ब सुख करई॥
संकट कटै मिटै सब पीरा। जो सुमिरै हनुमत बलबीरा॥
जै जै जै हनुमान गोसाईं। कृपा करहु गुरुदेव की नाईं॥
जो सत बार पाठ कर कोई। छूटहि बन्दि महा सुख होई॥
जो यह पढ़ै हनुमान चालीसा। होय सिद्धि साखी गौरीसा॥
तुलसीदास सदा हरि चेरा। कीजै नाथ हृदय महँ डेरा॥

दोहा:
पवनतनय संकट हरन, मंगल मूरति रूप।
राम लखन सीता सहित, हृदय बसहु सुर भूप॥""",
            hindiMeaning = "सद्गुरु के चरण कमलों की धूल से मन रूपी दर्पण को स्वच्छ कर गोस्वामी तुलसीदास भगवान श्रीराम के निर्मल यश का वर्णन करते हैं। यह चालीसा बुद्धि, बल, विद्या प्रदान करने वाली एवं समस्त संकट-भय को हरने वाली परम कल्याणकारी स्तुति है।",
            englishMeaning = "Composed by Goswami Tulsidas, the forty verses of Shri Hanuman Chalisa extol the wisdom, strength, and selfless devotion of Lord Hanuman to Shri Rama, removing fear and obstacles."
        ),
        MantraItem(
            id = "om_jai_jagdish_aarti",
            category = MantraCategory.AARTI,
            titleHi = "ॐ जय जगदीश हरे (आरती)",
            titleEn = "Om Jai Jagdish Hare Aarti",
            deityHi = "भगवान श्रीविष्णु",
            deityEn = "Lord Vishnu",
            sourceAttribution = LocalizedText("पं. श्रद्धाराम शर्मा (फिल्लौरी)", "Pt. Shardha Ram Sharma"),
            devanagariText = """ॐ जय जगदीश हरे, स्वामी जय जगदीश हरे।
भक्त जनों के संकट, क्षण में दूर करे॥ ॐ जय...

जो ध्यावे फल पावे, दुःख बिनसे मन का।
सुख सम्पत्ति घर आवे, कष्ट मिटे तन का॥ ॐ जय...

मात पिता तुम मेरे, शरण गहूँ मैं किसकी।
तुम बिन और न दूजा, आस करूँ जिसकी॥ ॐ जय...

तुम पूरण परमात्मा, तुम अन्तर्यामी।
पारब्रह्म परमेश्वर, तुम सबके स्वामी॥ ॐ जय...

तुम करुणा के सागर, तुम पालनकर्ता।
मैं मूरख खलकामी, कृपा करो भर्ता॥ ॐ जय...

तुम हो एक अगोचर, सबके प्राणपति।
किस विधि मिलूँ दयामय, तुमको मैं कुमति॥ ॐ जय...

दीनबन्धु दुःखहर्ता, तुम ठाकुर मेरे।
अपने हाथ उठाओ, द्वार पड़ा तेरे॥ ॐ जय...

विषय विकार मिटाओ, पाप हरो देवा।
श्रद्धा भक्ति बढ़ाओ, सन्तन की सेवा॥ ॐ जय...

तन मन धन सब है तेरा, स्वामी सब कुछ है तेरा।
तेरा तुझको अर्पण, क्या लागे मेरा॥ ॐ जय...""",
            hindiMeaning = "हे जगदीश्वर श्रीहरि! आप भक्तों के संकट पल भर में दूर करते हैं। आप माता-पिता, करुणा के सागर और घट-घट के अंतर्यामी हैं। हमारा तन-मन-धन सब आपका ही दिया हुआ है, हम इसे आपके चरणों में समर्पित करते हैं।",
            englishMeaning = "Victory to Lord Jagdish, protector of the universe, who swiftly relieves devotees' distress. All body, mind, and wealth belong to You and are humbly offered back to You."
        ),
        MantraItem(
            id = "jai_ganesh_aarti",
            category = MantraCategory.AARTI,
            titleHi = "जय गणेश जय गणेश देवा",
            titleEn = "Jai Ganesh Deva Aarti",
            deityHi = "श्री गणेश जी",
            deityEn = "Lord Ganesha",
            sourceAttribution = LocalizedText("पारंपरिक सनातन आरती", "Traditional Sanatan Aarti"),
            devanagariText = """जय गणेश जय गणेश, जय गणेश देवा।
माता जाकी पार्वती, पिता महादेवा॥

एकदन्त दयावन्त, चार भुजा धारी।
माथे सिन्दूर सोहे, मूसे की सवारी॥

अन्धन को आँख देत, कोढ़िन को काया।
बाँझन को पुत्र देत, निर्धन को माया॥

पान चढ़े फूल चढ़े, और चढ़े मेवा।
लड्डुअन का भोग लगे, सन्त करे सेवा॥

दीनन की लाज राखो, शम्भु सुतवारी।
कामना को पूर्ण करो, जाऊँ बलिहारी॥""",
            hindiMeaning = "हे माता पार्वती और भगवान महादेव के पुत्र श्री गणेश जी! आप एकदंत, दयालु और चतुर्भुज हैं। पान, पुष्प, मेवा और लड्डू का भोग स्वीकार कर दीनों की रक्षा व शुभ कामनाएं पूर्ण करें।",
            englishMeaning = "Glory to Lord Ganesha, son of Mata Parvati and Mahadeva, compassionate four-armed protector who fulfills sincere prayers and uplifts the humble."
        ),
        MantraItem(
            id = "shiva_panchakshara_stotram",
            category = MantraCategory.STOTRAM,
            titleHi = "श्री शिव पञ्चाक्षर स्तोत्रम्",
            titleEn = "Shri Shiva Panchakshara Stotram",
            deityHi = "भगवान सदाशिव",
            deityEn = "Lord Shiva",
            sourceAttribution = LocalizedText("आदि शंकराचार्य विरचित", "Composed by Adi Shankaracharya"),
            devanagariText = """नागेन्द्रहाराय त्रिलोचनाय
भस्माङ्गरागाय महेश्वराय।
नित्याय शुद्धाय दिगम्बराय
तस्मै 'न' काराय नमः शिवाय॥ १॥

मन्दाकिनीसलिलचन्दनचर्चिताय
नन्दीश्वरप्रमथनाथमहेश्वराय।
मन्दारपुष्पबहुपुष्पसुपूजिताय
तस्मै 'म' काराय नमः शिवाय॥ २॥

शिवाय गौरीवदनाब्जबृन्द-
सूर्याय दक्षाध्वरनाशकाय।
श्रीनीलकण्ठाय वृषध्वजाय
तस्मै 'शि' काराय नमः शिवाय॥ ३॥

वसिष्ठकुम्भोद्भवगौतमार्य-
मुनीन्द्रदेवार्चितशेखराय।
चन्द्रार्कवैश्वानरलोचनाय
तस्मै 'व' काराय नमः शिवाय॥ ४॥

यक्षस्वरूपाय जटाधराय
पिनाकहस्ताय सनातनाय।
दिव्याय देवाय दिगम्बराय
तस्मै 'य' काराय नमः शिवाय॥ ५॥

पञ्चाक्षरमिदं पुण्यं यः पठेच्छिवसन्निधौ।
शिवलोकमवाप्नोति शिवेन सह मोदते॥ ६॥""",
            hindiMeaning = "नागराज वासुकि को हार रूप में धारण करने वाले, त्रिनेत्र, भस्म लेपित, नित्य-शुद्ध महेश्वर के पंचाक्षर मंत्र 'न-मः-शि-वा-य' के प्रत्येक अक्षर को नमन है। इस पावन स्तोत्र का पाठ शिव कृपा प्रदान करता है।",
            englishMeaning = "Salutations to the five sacred syllables Na-Ma-Shi-Va-Ya of Lord Shiva, adorned with serpents and sacred ash, worshipped by sages and devas alike."
        )
    )
}
