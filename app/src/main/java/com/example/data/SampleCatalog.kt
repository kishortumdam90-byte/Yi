package com.example.data

object SampleCatalog {

    val supportedLanguages = listOf(
        "All", "Hindi", "Marathi", "Punjabi", "Tamil", "Telugu",
        "Kannada", "Malayalam", "Bengali", "Gujarati", "Bhojpuri"
    )

    val studioPresets = listOf(
        VocalEffectsConfig("Studio Hall", echoAmount = 0.28f, reverbAmount = 0.45f, autoTuneStrength = 0.50f, noiseReduction = 0.65f, bassGain = 0.54f, trebleGain = 0.58f, voiceEnhancement = 0.68f),
        VocalEffectsConfig("Mehfil Warm", echoAmount = 0.35f, reverbAmount = 0.58f, autoTuneStrength = 0.35f, noiseReduction = 0.55f, bassGain = 0.68f, trebleGain = 0.48f, voiceEnhancement = 0.72f),
        VocalEffectsConfig("Concert Arena", echoAmount = 0.48f, reverbAmount = 0.72f, autoTuneStrength = 0.62f, noiseReduction = 0.60f, bassGain = 0.60f, trebleGain = 0.65f, voiceEnhancement = 0.78f),
        VocalEffectsConfig("Dry Classical", echoAmount = 0.08f, reverbAmount = 0.20f, autoTuneStrength = 0.15f, noiseReduction = 0.75f, bassGain = 0.52f, trebleGain = 0.60f, voiceEnhancement = 0.50f),
        VocalEffectsConfig("Auto-Pop", echoAmount = 0.32f, reverbAmount = 0.38f, autoTuneStrength = 0.90f, noiseReduction = 0.72f, bassGain = 0.56f, trebleGain = 0.70f, voiceEnhancement = 0.82f)
    )

    val gifts = listOf(
        GiftItem("diya", "Golden Diya", 10L, "Diya"),
        GiftItem("rose", "Velvet Rose", 25L, "Rose"),
        GiftItem("tabla", "Taal Beat", 50L, "Tabla"),
        GiftItem("sitar", "Royal Sitar", 120L, "Sitar"),
        GiftItem("crown", "Swar Crown", 250L, "Crown")
    )

    val reelBackdrops = listOf(
        ReelBackdrop("royal", "Royal Stage", "Golden Warmth", 0xFF2B124C, 0xFFFF6B2C),
        ReelBackdrop("mehfil", "Midnight Mehfil", "Amber Glow", 0xFF0E1D34, 0xFF18C9B5),
        ReelBackdrop("rose", "Rose Spotlight", "Cinema Velvet", 0xFF3A0D2E, 0xFFE91E79),
        ReelBackdrop("monsoon", "Monsoon Teal", "Soft Mist", 0xFF08242B, 0xFF42A5F5)
    )

    val competitions = listOf(
        CompetitionItem("comp_daily", "Daily Sur Challenge", "Daily", "Hindi", "2,500 Coins + Badge", "1.4k singers", "6h 18m left", "song_kesar"),
        CompetitionItem("comp_weekly", "Classical Raga Showdown", "Weekly", "All", "12,000 Coins + Certificate", "3.8k singers", "3d 12h left", "song_baadal"),
        CompetitionItem("comp_monthly", "Grand Indian Karaoke Cup", "Monthly", "All", "50,000 Coins + Verified Star", "18.2k singers", "14d left", "song_dhol"),
        CompetitionItem("comp_battle", "Sufi vs Pop Duet Battle", "Battle", "Punjabi", "5,000 Coins + Duet Crown", "640 duets", "18h left", "song_rabba")
    )

    val songs: List<KaraokeSong> = listOf(
        KaraokeSong(
            id = "song_kesar",
            title = "Kesar Saanjh",
            artist = "Swar Originals",
            language = "Hindi",
            category = "Romantic",
            ragaName = "Raag Yaman",
            baseFreqHz = 261.63f,
            scaleSemitones = listOf(0, 2, 4, 6, 7, 9, 11, 12),
            bpm = 84,
            durationSec = 96,
            trending = true,
            newRelease = true,
            accentHex = 0xFFFF9F2E,
            lyrics = listOf(
                LyricLine(0f, "केसरिया साँझ ढली, दिल की धड़कन जगी", "Kesariya saanjh dhali, dil ki dhadkan jagi", "Both"),
                LyricLine(8f, "धीमे स्वर में गूँजे, तेरे नाम की रागिनी", "Dheeme swar mein goonje, tere naam ki raagini", "Male"),
                LyricLine(16f, "चाँदनी ओढ़ के आई, ख़्वाबों की ये हवा", "Chaandni odh ke aayi, khwaabon ki ye hawa", "Female"),
                LyricLine(24f, "तेरे संग हर सुर मेरा, बन जाए नई दुआ", "Tere sang har sur mera, ban jaaye nayi dua", "Both"),
                LyricLine(32f, "ओ हमसफ़र, रुक जा ज़रा, ये पल न खो जाए", "O humsafar, ruk ja zara, ye pal na kho jaaye", "Male"),
                LyricLine(40f, "तेरी हँसी की रोशनी में, रात संवर जाए", "Teri hansi ki roshni mein, raat sanwar jaaye", "Female"),
                LyricLine(48f, "सा रे गा मा पा, गाए ये समाँ", "Sa Re Ga Ma Pa, gaaye ye samaa", "Both"),
                LyricLine(56f, "दिल से दिल तक पहुँचे, प्यार का कारवाँ", "Dil se dil tak pahunche, pyaar ka kaarvaan", "Both"),
                LyricLine(64f, "धूप छांव जैसी तेरी मेरी ये कहानी है", "Dhoop chhaaon jaisi teri meri ye kahaani hai", "Male"),
                LyricLine(72f, "हर साँस में बसी हुई, तू ही ज़िंदगानी है", "Har saans mein basi hui, tu hi zindagaani hai", "Female"),
                LyricLine(80f, "केसरिया साँझ ढली, फिर से मुस्काए दिल", "Kesariya saanjh dhali, phir se muskaaye dil", "Both"),
                LyricLine(88f, "तेरे बिना अधूरी थी, अब पूरी हुई मंज़िल", "Tere bina adhoori thi, ab poori hui manzil", "Both")
            )
        ),
        KaraokeSong(
            id = "song_baadal",
            title = "Baadal Raag",
            artist = "Aarohi Ensemble",
            language = "Hindi",
            category = "Classical",
            ragaName = "Raag Desh",
            baseFreqHz = 246.94f,
            scaleSemitones = listOf(0, 2, 5, 7, 11, 12),
            bpm = 76,
            durationSec = 92,
            trending = true,
            accentHex = 0xFF18C9B5,
            lyrics = listOf(
                LyricLine(0f, "बरसे रे कारे बदरा, झूमे रे मन मेरा", "Barse re kaare badra, jhoome re man mera", "Both"),
                LyricLine(10f, "पपीहा पुकारे वन में, आया सावन सवेरा", "Papeeha pukaare van mein, aaya saawan savera", "Female"),
                LyricLine(20f, "मिट्टी की ख़ुशबू में, जागे पुरानी याद", "Mitti ki khushboo mein, jaage puraani yaad", "Male"),
                LyricLine(30f, "छम छम पायल बोले, सुन ले दिल की फ़रियाद", "Chham chham paayal bole, sun le dil ki fariyaad", "Both"),
                LyricLine(40f, "सा नि धा पा मा गा रे सा, तान छेड़ दे", "Sa Ni Dha Pa Ma Ga Re Sa, taan chhed de", "Both"),
                LyricLine(50f, "भीगे हुए आँगन में, ख़ुशियाँ बिखेर दे", "Bheege hue aangan mein, khushiyaan bikher de", "Female"),
                LyricLine(62f, "रिमझिम ये बूँदें गाएँ, मिलन का गीत सुहाना", "Rimjhim ye boondein gaayein, milan ka geet suhaana", "Male"),
                LyricLine(76f, "बरसे रे कारे बदरा, रंगे रे जग सारा", "Barse re kaare badra, range re jag saara", "Both")
            )
        ),
        KaraokeSong(
            id = "song_dhol",
            title = "Dhol Jashn",
            artist = "Desi Pulse Collective",
            language = "Punjabi",
            category = "Bhangra",
            ragaName = "Raag Khamaj",
            baseFreqHz = 293.66f,
            scaleSemitones = listOf(0, 2, 4, 5, 7, 9, 10, 12),
            bpm = 122,
            durationSec = 84,
            trending = true,
            newRelease = true,
            accentHex = 0xFFE91E79,
            lyrics = listOf(
                LyricLine(0f, "ਵੱਜੇ ਢੋਲ ਨਗਾਰੇ, ਨੱਚੇ ਸਾਰਾ ਪਿੰਡ ਵੇ", "Wajje dhol nagaare, nacche saara pind ve", "Both"),
                LyricLine(7f, "ਰੌਣਕਾਂ ਨੇ ਲੱਗੀਆਂ, ਖਿੜਿਆ ਏ ਹਿੰਦ ਵੇ", "Raunaqaan ne laggiyaan, khidiya ae hind ve", "Male"),
                LyricLine(14f, "ਚਮਕਦੇ ਤਾਰੇ ਰਾਤ ਦੇ, ਸੁਰਮਾ ਅੱਖੀਆਂ ਪਾ ਕੇ", "Chamakde taare raat de, surma akhiyaan paa ke", "Female"),
                LyricLine(21f, "ਆਜਾ ਭੰਗੜਾ ਪਾਈਏ, ਸਾਰੇ ਗ਼ਮ ਭੁਲਾ ਕੇ", "Aaja bhangra paaiye, saare gham bhulaa ke", "Both"),
                LyricLine(29f, "ਬੱਲੇ ਬੱਲੇ ਸ਼ਾਵਾ ਸ਼ਾਵਾ, ਗੂੰਜੇ ਆਵਾਜ਼ ਵੇ", "Balle balle shaava shaava, goonje aawaaz ve", "Both"),
                LyricLine(38f, "ਦਿਲ ਦੀ ਧੜਕਣ ਉੱਤੇ, ਨੱਚੇ ਸਾਜ਼ ਵੇ", "Dil di dhadkan utte, nacche saaz ve", "Male"),
                LyricLine(48f, "ਚੂਰੀ ਵਾਂਗੂੰ ਮਿੱਠੇ ਬੋਲ, ਪਿਆਰਾਂ ਦੀ ਬਹਾਰ ਏ", "Choori vaangu mitthe bol, pyaaraan di bahaar ae", "Female"),
                LyricLine(60f, "ਨੱਚ ਲੈ ਜੀ ਭਰ ਕੇ, ਖ਼ੁਸ਼ੀਆਂ ਦਾ ਤਿਉਹਾਰ ਏ", "Nach lai jee bhar ke, khushiyaan da tyohaar ae", "Both"),
                LyricLine(72f, "ਵੱਜੇ ਢੋਲ ਨਗਾਰੇ, ਸੁਰਾਂ ਦੀ ਜਿੱਤ ਹੋਈ", "Wajje dhol nagaare, suraan di jitt hoyi", "Both")
            )
        ),
        KaraokeSong(
            id = "song_rabba",
            title = "Rabba Ishq Da",
            artist = "Noor & Kabir",
            language = "Punjabi",
            category = "Sufi",
            ragaName = "Raag Shivaranjani",
            baseFreqHz = 220.0f,
            scaleSemitones = listOf(0, 2, 3, 7, 9, 12),
            bpm = 78,
            durationSec = 90,
            trending = true,
            accentHex = 0xFFFFCA58,
            lyrics = listOf(
                LyricLine(0f, "ਰੱਬਾ ਇਸ਼ਕ ਦਾ ਰੰਗ ਨਿਰਾਲਾ, ਰੂਹ ਨੂੰ ਮਹਿਕਾਵੇ", "Rabba ishq da rang niraala, rooh nu mehkaave", "Both"),
                LyricLine(10f, "ਅੱਖੀਆਂ ਵਿੱਚੋਂ ਨੂਰ ਵਹੇ, ਦਿਲ ਤੈਨੂੰ ਬੁਲਾਵੇ", "Akhiyaan vichon noor vahe, dil tainu bulaave", "Male"),
                LyricLine(20f, "ਸੂਫ਼ੀਆਨਾ ਰਾਤ ਐ, ਜਗਮਗ ਦੀਵੇ ਜਲਦੇ", "Sufiyaana raat ae, jagmag deeve jalde", "Female"),
                LyricLine(32f, "ਤੇਰੇ ਨਾਮ ਦੇ ਤਾਰੇ, ਸਦਾ ਸਾਡੇ ਨਾਲ ਚੱਲਦੇ", "Tere naam de taare, sada saade naal chalde", "Both"),
                LyricLine(44f, "ਓ ਮੌਲਾ ਸੁਣ ਲੈ ਦੁਆ, ਸੁਰ ਮੇਰੇ ਸੱਚੇ ਹੋਣ", "O Maula sun lai dua, sur mere sacche hon", "Male"),
                LyricLine(58f, "ਮੁਹੱਬਤ ਦੇ ਦਰਿਆ ਵਿੱਚ, ਸਾਰੇ ਗ਼ਮ ਧੋਣ", "Mohabbat de dariya vich, saare gham dhon", "Female"),
                LyricLine(72f, "ਰੱਬਾ ਇਸ਼ਕ ਦਾ ਰੰਗ, ਕਦੇ ਫਿੱਕਾ ਨਾ ਪਵੇ", "Rabba ishq da rang, kade phikka na pave", "Both")
            )
        ),
        KaraokeSong(
            id = "song_pahadi_marathi",
            title = "Sahyadri Pahate",
            artist = "Swara Kulkarni",
            language = "Marathi",
            category = "Devotional & Folk",
            ragaName = "Raag Bhupali",
            baseFreqHz = 261.63f,
            scaleSemitones = listOf(0, 2, 4, 7, 9, 12),
            bpm = 88,
            durationSec = 86,
            newRelease = true,
            accentHex = 0xFFFF6B2C,
            lyrics = listOf(
                LyricLine(0f, "सह्याद्रीच्या कुशीमध्ये, उगवे सोनेरी पहाट", "Sahyadrichya kushimadhye, ugave soneri pahaat", "Both"),
                LyricLine(11f, "तुझ्या स्वरांचा सुगंध, दरवळतो दिशा दाट", "Tujhya swarancha sugandh, darvalto disha daat", "Female"),
                LyricLine(22f, "पाखरे ही गाती गीत, आनंदाची नवी लाट", "Paakhare hi gaati geet, aanandachi navi laat", "Male"),
                LyricLine(33f, "सूर जुळू दे मनाशी, उजळू दे आपली वाट", "Soor julu de manaashi, ujalu de aapli vaat", "Both"),
                LyricLine(45f, "वारी चालली पंढरीला, टाळ मृदुंगाचा नाद", "Vaari chaalali Pandharila, taal mrudungacha naad", "Both"),
                LyricLine(58f, "मराठी मातीचा अभिमान, हृदयाचा हा संवाद", "Marathi maaticha abhimaan, hrudayacha ha samvaad", "Male"),
                LyricLine(72f, "सह्याद्रीच्या कुशीमध्ये, गाऊया प्रेमाचे गाणे", "Sahyadrichya kushimadhye, gaauya premache gaane", "Both")
            )
        ),
        KaraokeSong(
            id = "song_tamil_nilavu",
            title = "Nilavu Isai",
            artist = "Madurai Keys",
            language = "Tamil",
            category = "Melody",
            ragaName = "Mohanam (Bhupali)",
            baseFreqHz = 293.66f,
            scaleSemitones = listOf(0, 2, 4, 7, 9, 12),
            bpm = 86,
            durationSec = 88,
            trending = true,
            accentHex = 0xFF18C9B5,
            lyrics = listOf(
                LyricLine(0f, "நிலவு ஒளியில் இசை மலரும், மனது மகிழும்", "Nilavu oliyil isai malarum, manadhu magizhum", "Both"),
                LyricLine(12f, "தென்றல் வீசும் நேரத்தில், காதல் பாடும்", "Thendral veesum nerathil, kaadhal paadum", "Male"),
                LyricLine(24f, "அலைகள் சொல்லும் ராகத்தை, கேட்போம் ஒன்றாக", "Alaigal sollum raagathai, ketpom ondraaga", "Female"),
                LyricLine(36f, "உன் குரல் கேட்கும்போது, உலகம் அழகாகும்", "Un kural ketkumpodhu, ulagam azhagaagum", "Both"),
                LyricLine(48f, "ஸ ரி க ப த ஸ, இனிமையான சங்கீதம்", "Sa Ri Ga Pa Dha Sa, inimaiyaana sangeetham", "Both"),
                LyricLine(60f, "என் இதயம் பாடும், அழியாத கீதம்", "En idhayam paadum, azhiyaadha geetham", "Female"),
                LyricLine(74f, "நிலவு ஒளியில் இசை மலரும், என்றும் வாழும்", "Nilavu oliyil isai malarum, endrum vaazhum", "Both")
            )
        ),
        KaraokeSong(
            id = "song_telugu_vennela",
            title = "Vennela Swaram",
            artist = "Deccan Melodies",
            language = "Telugu",
            category = "Melody",
            ragaName = "Hamsadhwani",
            baseFreqHz = 277.18f,
            scaleSemitones = listOf(0, 2, 4, 7, 11, 12),
            bpm = 90,
            durationSec = 82,
            accentHex = 0xFF7B61FF,
            lyrics = listOf(
                LyricLine(0f, "వెన్నెల రాత్రిలో స్వరం విరిసే, హృదయం మురిసే", "Vennela raathrilo swaram virise, hrudayam murise", "Both"),
                LyricLine(12f, "మనసు పాడే మధుర గీతం, నింగిని తాకే", "Manasu paade madhura geetham, ningini thaake", "Male"),
                LyricLine(24f, "చిరునవ్వుల పూలతోటలో, ప్రేమ వికసించే", "Chirunavvula poolathotalo, prema vikasinche", "Female"),
                LyricLine(38f, "నీ గొంతులో ప్రతి రాగం, నాకు ప్రాణమాయే", "Nee gonthulo prathi raagam, naaku praanamaaye", "Both"),
                LyricLine(52f, "సంగీతమే మన స్నేహ బంధం, శాశ్వత ఆనందం", "Sangeethame mana sneha bandham, shaashwatha aanandam", "Both"),
                LyricLine(66f, "వెన్నెల రాత్రిలో స్వరం విరిసే, కలలు నిజమాయే", "Vennela raathrilo swaram virise, kalalu nijamaaye", "Both")
            )
        ),
        KaraokeSong(
            id = "song_kannada_beladingalu",
            title = "Beladingalu Haadu",
            artist = "Cauvery Acoustic",
            language = "Kannada",
            category = "Romantic",
            ragaName = "Raag Pahadi",
            baseFreqHz = 261.63f,
            scaleSemitones = listOf(0, 2, 4, 7, 9, 12),
            bpm = 82,
            durationSec = 80,
            accentHex = 0xFFFFCA58,
            lyrics = listOf(
                LyricLine(0f, "ಬೆಳದಿಂಗಳ ರಾತ್ರಿಯಲಿ, ಹಾಡೊಂದು ಹುಟ್ಟಿತು", "Beladingala raathriyali, haadondu huttithu", "Both"),
                LyricLine(14f, "ಮಲೆಯಾಳಿ ಗಾಳಿಯಲಿ, ಮನಸೊಂದು ಕುಣಿಯಿತು", "Malenaada gaaliyali, manasondu kuniyithu", "Male"),
                LyricLine(28f, "ನಿನ್ನ ನಗುವಿನ ಬೆಳಕಲಿ, ಹಾದಿ ಬೆಳಗಿತು", "Ninna naguvina belakali, haadi belagithu", "Female"),
                LyricLine(44f, "ಸ್ವರಗಳ ಸಂಗಮದಲ್ಲಿ, ಪ್ರೀತಿ ಅರಳಿತು", "Swaragala sangamadalli, preethi aralithu", "Both"),
                LyricLine(62f, "ಬೆಳದಿಂಗಳ ರಾತ್ರಿಯಲಿ, ಸದಾ ನಿನ್ನ ನೆನಪು", "Beladingala raathriyali, sadaa ninna nenapu", "Both")
            )
        ),
        KaraokeSong(
            id = "song_malayalam_mazha",
            title = "Mazha Paattu",
            artist = "Backwater Notes",
            language = "Malayalam",
            category = "Acoustic",
            ragaName = "Raag Kafi",
            baseFreqHz = 246.94f,
            scaleSemitones = listOf(0, 2, 3, 5, 7, 9, 10, 12),
            bpm = 78,
            durationSec = 80,
            newRelease = true,
            accentHex = 0xFF22E59B,
            lyrics = listOf(
                LyricLine(0f, "മഴത്തുള്ളി പാടും രാഗം, മനസ്സിൽ നിറയുന്നു", "Mazhathulli paadum raagam, manassil nirayunnu", "Both"),
                LyricLine(16f, "കായലോരത്തെ കാറ്റിൽ, സ്വപ്നം ഒഴുകുന്നു", "Kaayalorathe kaattil, swapnam ozhukunnu", "Female"),
                LyricLine(32f, "നിന്റെ പാട്ടിന്റെ താളത്തിൽ, ജീവൻ ഉണരുന്നു", "Ninte paattinte thaalathil, jeevan unarunnu", "Male"),
                LyricLine(48f, "സംഗീതം പോലെ മധുരമായി, സ്നേഹം പടരുന്നു", "Sangeetham pole madhuramaayi, sneham padarunnu", "Both"),
                LyricLine(64f, "മഴത്തുള്ളി പാടും രാഗം, എന്നും കേൾക്കാൻ ആശ", "Mazhathulli paadum raagam, ennum kelkkaan aasha", "Both")
            )
        ),
        KaraokeSong(
            id = "song_bengali_sharat",
            title = "Sharat Gaan",
            artist = "Hooghly Strings",
            language = "Bengali",
            category = "Rabindra Folk",
            ragaName = "Raag Bhairavi",
            baseFreqHz = 233.08f,
            scaleSemitones = listOf(0, 1, 3, 5, 7, 8, 10, 12),
            bpm = 80,
            durationSec = 84,
            accentHex = 0xFFE91E79,
            lyrics = listOf(
                LyricLine(0f, "শরতের আকাশে ভাসে, সাদা মেঘের ভেলা", "Sharater aakaashe bhaashe, saada megher bhela", "Both"),
                LyricLine(14f, "শিউলি ফুলের গন্ধে ভরে, আজকের সকালবেলা", "Shiuli phuler gandhe bhore, aajker sakaalbela", "Female"),
                LyricLine(28f, "সুরের বাঁশি বাজে দূরে, মন যে উতলা", "Surer baanshi baaje doore, mon je utalaa", "Male"),
                LyricLine(44f, "তোমার গানে জেগে ওঠে, খুশির রঙিন খেলা", "Tomaar gaane jege othe, khushir rongeen khela", "Both"),
                LyricLine(62f, "ভালোবাসার এই সুরে, মিলে যাক সব বেলা", "Bhaalobaasaar ei sure, mile jaak sab bela", "Both")
            )
        ),
        KaraokeSong(
            id = "song_gujarati_garba",
            title = "Ratrani Garba",
            artist = "Sabarmati Beats",
            language = "Gujarati",
            category = "Garba",
            ragaName = "Raag Bilawal",
            baseFreqHz = 293.66f,
            scaleSemitones = listOf(0, 2, 4, 5, 7, 9, 11, 12),
            bpm = 114,
            durationSec = 78,
            trending = true,
            accentHex = 0xFFFF9F2E,
            lyrics = listOf(
                LyricLine(0f, "રાતરાણી મહકે ને, ગરબે ઘૂમે ગામ રે", "Ratrani mahake ne, garbe ghoome gaam re", "Both"),
                LyricLine(12f, "ઢોલના તાલે નાચે, સહુને મળ્યું આરામ રે", "Dholna taale naache, sahune malyun aaraam re", "Male"),
                LyricLine(24f, "રંગબેરંગી ચણિયાચોળી, ઝળકે તારાં નામ રે", "Rangberangi chaniyacholi, jhalke taaraan naam re", "Female"),
                LyricLine(38f, "તાલી પાડો જોરથી, ગાઓ હૈયે હામ રે", "Taali paado jorthi, gaao haiye haam re", "Both"),
                LyricLine(56f, "રાતરાણી મહકે ને, ખીલે નવરાત્રિની રાત", "Ratrani mahake ne, kheele navratri ni raat", "Both")
            )
        ),
        KaraokeSong(
            id = "song_bhojpuri_ganga",
            title = "Ganga Kinare Sur",
            artist = "Purvanchal Beats",
            language = "Bhojpuri",
            category = "Folk Pop",
            ragaName = "Raag Desh",
            baseFreqHz = 261.63f,
            scaleSemitones = listOf(0, 2, 5, 7, 9, 12),
            bpm = 104,
            durationSec = 76,
            accentHex = 0xFFFF6B2C,
            lyrics = listOf(
                LyricLine(0f, "गंगा किनारे भोर भइल, बाजे मीठा बंसुरिया", "Ganga kinaare bhor bhail, baaje meetha bansuriya", "Both"),
                LyricLine(14f, "माटी के सुगंध महके, झूमे सगरी नगरिया", "Maati ke sugandh mahake, jhoome sagari nagariya", "Male"),
                LyricLine(28f, "दिल के तार जुड़ गइल, तोहरा सुर के संग", "Dil ke taar jud gail, tohra sur ke sang", "Female"),
                LyricLine(44f, "छठ के गीत जस लागे, खुशियन के ई उमंग", "Chhath ke geet jas laage, khushiyan ke ee umang", "Both"),
                LyricLine(60f, "गंगा किनारे गूंजेला, हमार ई मधुर गीत", "Ganga kinaare goonjela, hamaar ee madhur geet", "Both")
            )
        )
    )

    fun byId(id: String): KaraokeSong = songs.firstOrNull { it.id == id } ?: songs.first()
}
