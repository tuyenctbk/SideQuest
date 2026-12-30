#!/usr/bin/env python3
"""Generate and validate Google Play Store listing CSV for all 30 supported
languages (31 Play Console locale rows including es-419 and es-ES).
Enforces:
- app_name <= 30 chars (with natural, non-truncated ad-free tagline)
- short_description <= 80 chars
- full_description <= 4000 chars
- Google Play policy compliance & ASO clarity (no superlatives/spam)
"""
import csv
import re

OUTPUT_CSV = "docs/google_play_store_listings.csv"

ROWS = [
    ("en-US", "English (United States)", "SideQuest: Audio RPG No Ads", "Turn daily walks into an ad-free audio RPG with AI lore, GPS maps & relics.",
     """Turn everyday walks into interactive audio RPG adventures. SideQuest transforms nearby parks, monuments, historical plaques, and local cafes into living quest waypoints narrated by your AI Dungeon Master.

EXPLORE REAL-WORLD LANDMARKS
• Live GPS & OpenStreetMap discovery anchors quests to real places around you.
• Scout your own neighborhood or jump to cultural capitals including San Francisco, New York, London, Tokyo, and Kyoto.
• Indoor fallback mode lets you preview routes and stories even without live GPS.

NARRATOR PERSONAS & STORY TONES
• 4 Narrators: Cyberpunk Scout, Victorian Historian, Arcane Cartographer, and Noir Detective.
• 4 Story Tones: Cozy, Mysterious, Epic, and Witty narration presets.
• Choose Brief, Standard, or Rich briefing lengths with one-tap voice previews.

HANDS-FREE POCKET WALK GUIDE
• Keep your eyes up with spoken turn cues, proximity alerts, live ETA, and walking pace presets.
• Customize distance units (km/mi), narration speed, and haptic arrival alerts.

DAILY BOUNTIES & DISTRICT MASTERY
• Complete rotating daily challenges, weekly walking goals, and streak milestones.
• Build District Mastery ranks from newcomer to champion as you explore more stops.

GEMINI VISION, RIDDLES & TROPHY CARDS
• Scan plaques or pick photos with the zero-permission Android Photo Picker to verify landmark facts and unlock story chronicles.
• Solve 3-option historical riddles, roll skill checks, and fuse relics in the Alchemy Forge.
• Render and share collectible Trophy Cards for artifacts, expeditions, and monthly recaps.

PRIVACY-FIRST & ANDROID TV READY
• Offline-first local chronicle with optional Google Sign-In.
• Responsive Navigation Rail and D-pad support for tablets and Android TV.
• 100% ad-free with zero third-party ad SDKs or behavioral tracking."""),

    ("es-419", "Spanish (Latin America)", "SideQuest: RPG Sin Anuncios", "Convierte tus paseos en un RPG de audio sin anuncios con GPS e IA.",
     """Convierte cada caminata diaria en una aventura RPG de audio interactiva. SideQuest transforma parques, monumentos, placas históricas y cafeterías cercanas en misiones reales narradas por tu Dungeon Master con IA.

EXPLORA LUGARES REALES
• GPS en vivo y OpenStreetMap conectan las misiones con puntos reales a tu alrededor.
• Explora tu barrio o visita capitales culturales como San Francisco, Nueva York, Londres, Tokio y Kioto.
• Modo interior disponible para probar rutas y narraciones sin señal GPS.

NARRADORES, TONOS Y GUÍA DE BOLSILLO
• 4 narradores: Explorador Cyberpunk, Historiador Victoriano, Cartógrafo Arcano y Detective Noir.
• 4 tonos: Acogedor, Misterioso, Épico e Ingenioso, con vista previa de voz al instante.
• Indicaciones habladas, alertas de cercanía, ETA en vivo y unidades km/mi.

RETOS DIARIOS Y MAESTRÍA DE DISTRITO
• Cumple recompensas diarias, metas semanales y rachas de caminata.
• Sube de rango en tu distrito, resuelve acertijos históricos y forja reliquias.
• Comparte tarjetas trofeo de tus expediciones y resúmenes mensuales.

PRIVACIDAD Y ANDROID TV
• Crónica local sin conexión, sin anuncios y sin rastreo de terceros.
• Interfaz adaptativa con soporte D-pad para tabletas y Android TV."""),

    ("es-ES", "Spanish (Spain)", "SideQuest: RPG Audio Sin Ads", "Transforma cada paseo en un RPG de audio sin anuncios con GPS e IA.",
     """Transforma tus paseos cotidianos en aventuras RPG de audio. SideQuest convierte parques, monumentos, placas históricas y cafeterías locales en paradas reales narradas por tu Dungeon Master con IA.

EXPLORA TU CIUDAD
• Descubrimiento real mediante GPS y OpenStreetMap en tu barrio o ciudades emblemáticas.
• Modo interior para seguir explorando sin señal GPS.

NARRADORES Y MODO BOLSILLO
• Cuatro personas narrativas y cuatro tonos (Acogedor, Misterioso, Épico e Ingenioso).
• Guía manos libres con avisos por voz, ETA en vivo y control de velocidad.

DESAFÍOS, ESCÁNER Y FORJA
• Misiones diarias, metas semanales, rachas y rangos de maestría por distrito.
• Escáner Gemini Vision para placas y monumentos, acertijos históricos y tarjetas trofeo compartibles.

SIN ANUNCIOS Y LISTO PARA ANDROID TV
• 100 % sin anuncios ni rastreo publicitario, compatible con Android TV y tabletas."""),

    ("fr-FR", "French (France)", "SideQuest: RPG Audio Sans Pub", "Transformez vos balades en RPG audio sans pub avec GPS et IA.",
     """Transformez chaque promenade en aventure RPG audio interactive. SideQuest ancre des quêtes vivantes sur les parcs, monuments, plaques historiques et cafés proches grâce à votre Maître du Donjon IA.

EXPLOREZ LE MONDE RÉEL
• GPS en direct et OpenStreetMap pour découvrir les lieux réels autour de vous.
• Mode intérieur pour profiter des récits même sans GPS.

NARRATEURS ET GUIDE DE POCHE
• 4 narrateurs : Éclaireur Cyberpunk, Historien Victorien, Cartographe Arcanique et Détective Noir.
• 4 tons (Chaleureux, Mystérieux, Épique, Spirituel) et aperçu vocal immédiat.
• Guidage vocal mains libres, alertes de proximité, ETA et choix km/mi.

DÉFIS, VISION IA ET FORGE
• Primes quotidiennes, objectifs hebdomadaires, séries et maîtrise de quartier.
• Scan de plaques par Gemini Vision, énigmes historiques et cartes trophées à partager.

SANS PUB & ANDROID TV
• 100 % sans publicité ni suivi tiers, compatible tablettes et Android TV."""),

    ("de-DE", "German (Germany)", "SideQuest: Audio RPG Werbefrei", "Mach tägliche Spaziergänge zum werbefreien Audio-RPG mit KI & GPS.",
     """Verwandle alltägliche Spaziergänge in interaktive Audio-RPG-Abenteuer. SideQuest verknüpft Parks, Denkmäler, Gedenktafeln und Cafés in deiner Nähe mit echten Quests deines KI-Spielleiters.

ECHTE ORTE ENTDECKEN
• Live-GPS und OpenStreetMap liefern echte Wegpunkte direkt in deiner Umgebung.
• Indoor-Modus zum Entdecken auch ohne aktives GPS-Signal.

ERZÄHLER & TASCHEN-GUIDE
• 4 Personas: Cyberpunk-Scout, Viktorianischer Historiker, Arkaner Kartograf und Noir-Detektiv.
• 4 Tonalitäten (Gemütlich, Mysteriös, Episch, Witzig) mit sofortiger Sprachvorschau.
• Freihändige Sprachführung, Annäherungshinweise, ETA und km/mi-Wahl.

AUFGABEN, VISION & SCHMIEDE
• Tägliche Aufträge, Wochenziele, Laufserien und Bezirks-Meisterschaft.
• Gemini-Vision-Scan für Tafeln, Rätselduelle und teilbare Trophäenkarten.

WERBEFREI & ANDROID TV
• 100 % werbefrei ohne Tracking-SDKs, optimiert für Smartphones, Tablets und Android TV."""),

    ("it-IT", "Italian (Italy)", "SideQuest: RPG Senza Annunci", "Trasforma le passeggiate in un RPG audio senza pubblicità con GPS.",
     """Trasforma ogni passeggiata in un'avventura RPG audio interattiva. SideQuest collega parchi, monumenti, targhe storiche e caffè vicini a missioni reali narrate dal tuo Dungeon Master IA.

ESPLORA LUOGHI REALI
• GPS in tempo reale e OpenStreetMap per scoprire tappe autentiche vicino a te.
• Modalità al chiuso per ascoltare storie anche senza segnale GPS.

NARRATORI E GUIDA TASCABILE
• 4 narratori e 4 toni (Accogliente, Misterioso, Epico, Brillante) con anteprima vocale.
• Avvisi vocali di prossimità, ETA dal vivo, velocità regolabile e unità km/mi.

SFIDE, VISIONE IA E FORGIA
• Taglie giornaliere, obiettivi settimanali, serie attive e gradi di quartiere.
• Scansione targhe con Gemini Vision, enigmi storici e carte trofeo condivisibili.

ZERO PUBBLICITÀ & ANDROID TV
• 100% senza pubblicità né tracciamento, pronto per tablet e Android TV."""),

    ("pt-BR", "Portuguese (Brazil)", "SideQuest: RPG Sem Anúncios", "Transforme caminhadas em um RPG de áudio sem anúncios com GPS e IA.",
     """Transforme cada caminhada em uma aventura RPG de áudio interativa. O SideQuest conecta parques, monumentos, placas históricas e cafés próximos a missões reais narradas pelo seu Mestre de RPG com IA.

EXPLORE LUGARES REAIS
• GPS ao vivo e OpenStreetMap para descobrir pontos reais ao seu redor.
• Modo interno para ouvir histórias e planejar rotas sem sinal GPS.

NARRADORES E GUIA DE BOLSO
• 4 narradores e 4 tons (Aconchegante, Misterioso, Épico e Espirituoso) com prévia de voz.
• Alertas por voz, ETA ao vivo, controle de ritmo e unidades km/mi.

DESAFIOS, VISÃO IA E FORJA
• Missões diárias, metas semanais, sequências de caminhada e domínio de bairros.
• Leitura de placas com Gemini Vision, enigmas históricos e cartões-troféu compartilháveis.

SEM ANÚNCIOS & ANDROID TV
• 100% livre de anúncios e rastreadores, com suporte a tablets e Android TV."""),

    ("nl-NL", "Dutch (Netherlands)", "SideQuest: RPG Zonder Reclame", "Maak van wandelingen een reclamevrije audio-RPG met AI en GPS.",
     """Verander dagelijkse wandelingen in interactieve audio-RPG-avonturen. SideQuest koppelt parken, monumenten, plaquettes en cafés aan echte quests met jouw persoonlijke AI-spelleider.

ONTDEK ECHTE PLEKKEN
• Live GPS en OpenStreetMap brengen echte locaties in jouw buurt tot leven.
• Binnenmodus om verhalen en routes ook zonder GPS te verkennen.

VERTELLERS & ZAKGIDS
• 4 persona's en 4 stijlen (Gezellig, Mysterieus, Episch, Geestig) met directe stemvoorbeeld.
• Handsfree aanwijzingen, nabijheidsmeldingen, ETA en keuze uit km/mi.

UITDAGINGEN, VISION & SMEDERIJ
• Dagelijkse opdrachten, weekdoelen, wandelreeksen en wijkmeesterschap.
• Plaquettes scannen met Gemini Vision, raadsels en deelbare trofeekaarten.

RECLAMEVRIJ & ANDROID TV
• 100% reclamevrij zonder trackers, geschikt voor telefoons, tablets en Android TV."""),

    ("pl-PL", "Polish (Poland)", "SideQuest: RPG Bez Reklam", "Zamień spacery w audio RPG bez reklam z narracją AI i mapą GPS.",
     """Zamień codzienne spacery w interaktywną przygodę audio RPG. SideQuest łączy parki, pomniki, tablice historyczne i kawiarnie z misjami opowiadanymi przez Twojego Mistrza Gry AI.

ODKRYWAJ PRAWDZIWE MIEJSCA
• GPS na żywo i OpenStreetMap odkrywają realne punkty w Twojej okolicy.
• Tryb wewnętrzny pozwala słuchać historii także bez sygnału GPS.

NARRATORZY I PRZEWODNIK
• 4 narratorów i 4 tony opowieści (Przytulny, Tajemniczy, Epicki, Dowcipny).
• Komunikaty głosowe, ETA na żywo, tempo marszu oraz wybór km/mi.

WYZWANIA, SKANER I KUŹNIA
• Codzienne zlecenia, cele tygodniowe, serie spacerów i rangi dzielnic.
• Skanowanie tablic Gemini Vision, zagadki historyczne i karty trofeów do udostępniania.

BEZ REKLAM I ANDROID TV
• W 100% bez reklam i śledzenia, gotowe na tablety i Android TV."""),

    ("sv-SE", "Swedish (Sweden)", "SideQuest: Reklamfri Audio RPG", "Gör promenader till ett reklamfritt ljud-RPG med AI och GPS.",
     """Förvandla dagliga promenader till interaktiva ljud-RPG-äventyr. SideQuest kopplar parker, monument, skyltar och kaféer till riktiga uppdrag berättade av din AI-spelledare.

UPPTÄCK RIKTIGA PLATSER
• Live-GPS och OpenStreetMap förankrar uppdrag på verkliga platser nära dig.
• Inomhusläge låter dig utforska rutter även utan GPS-täckning.

BERÄTTARE & FICKGUIDE
• 4 berättarpersonor och 4 toner (Mysig, Mystisk, Episk, Kvick) med röstförhandsvisning.
• Handsfree-röstguider, närhetsvarningar, ETA och val mellan km/mi.

UPPDRAG, VISION & SMEDJA
• Dagliga utmaningar, veckomål, promenadsviter och stadsdelsmästare.
• Skanna skyltar med Gemini Vision, lös gåtor och dela samlarkort.

REKLAMFRI & ANDROID TV
• 100 % reklamfri utan spårning, anpassad för surfplattor och Android TV."""),

    ("tr-TR", "Turkish (Turkey)", "SideQuest: Reklamsız Ses RPG", "Yürüyüşleri reklamsız sesli RPG macerasına dönüştürün: AI ve GPS.",
     """Günlük yürüyüşlerinizi etkileşimli bir sesli RPG macerasına dönüştürün. SideQuest; parkları, anıtları, tarihi tabelaları ve yerel kafeleri yapay zeka Oyun Yöneticinizin anlattığı görevlere çevirir.

GERÇEK YERLERİ KEŞFET
• Canlı GPS ve OpenStreetMap ile çevrenizdeki gerçek noktaları keşfedin.
• Kapalı alan modu sayesinde GPS olmadan da hikâyeleri deneyimleyin.

ANLATICILAR VE CEP REHBERİ
• 4 anlatıcı karakter ve 4 ton (Sıcak, Gizemli, Epik, Esprili) ile anlık ses önizlemesi.
• Eller serbest yönlendirme, yaklaşma uyarıları, canlı ETA ve km/mi seçimi.

GÖREVLER, TARAYICI VE DEMİRCİ
• Günlük ödüller, haftalık hedefler, yürüyüş serileri ve semt ustalığı.
• Gemini Vision plaket tarama, bilmeceler ve paylaşılabilir kupa kartları.

REKLAMSIZ VE ANDROID TV UYUMLU
• %100 reklamsız ve takipçisiz yapı; tablet ve Android TV desteği."""),

    ("ru-RU", "Russian (Russia)", "SideQuest: RPG Без Рекламы", "Превратите прогулки в аудио-RPG без рекламы с ИИ и GPS.",
     """Превратите ежедневные прогулки в интерактивное аудио-RPG приключение. SideQuest связывает парки, памятники, таблички и кофейни с живыми квестами от вашего ИИ-мастера.

ИССЛЕДУЙТЕ РЕАЛЬНЫЕ МЕСТА
• Живой GPS и OpenStreetMap находят настоящие достопримечательности рядом с вами.
• Режим в помещении позволяет слушать истории даже без сигнала GPS.

РАССКАЗЧИКИ И АУДИОГИД
• 4 образа рассказчика и 4 тона (Уютный, Таинственный, Эпический, Остроумный).
• Голосовые подсказки, живой расчёт времени, выбор темпа и единиц км/мили.

ЗАДАНИЯ, СКАНЕР И КУЗНИЦА
• Ежедневные поручения, цели недели, серии прогулок и мастерство районов.
• Сканирование табличек Gemini Vision, загадки и карточки трофеев.

БЕЗ РЕКЛАМЫ И ANDROID TV
• 100% без рекламы и трекеров, с поддержкой планшетов и Android TV."""),

    ("ar", "Arabic", "SideQuest: مغامرة بلا إعلانات", "حوّل مشيك اليومي إلى لعبة RPG صوتية بلا إعلانات مع GPS والذكاء.",
     """حوّل نزهتك اليومية إلى مغامرة RPG صوتية تفاعلية. يربط SideQuest الحدائق والمعالم واللوحات التاريخية والمقاهي القريبة بمهام حقيقية يرويها لك راوي القصص بالذكاء الاصطناعي.

استكشف أماكن حقيقية
• نظام GPS وخرائط OpenStreetMap لاكتشاف المعالم الواقعية من حولك.
• وضع داخلي للاستمتاع بالقصص حتى بدون إشارة GPS.

الرواة ودليل الجيب الصوتي
• 4 شخصيات سردية و4 أساليب (دافئ، غامض، ملحمي، ذكي) مع معاينة صوتية فورية.
• تنبيهات اقتراب، وقت وصول تقديري، وتحكم بسرعة الصوت والوحدات.

المهام والماسح والتصنيع
• تحديات يومية وأهداف أسبوعية وسلاسل مشي ومستويات إتقان المناطق.
• مسح اللوحات عبر Gemini Vision وألغاز تاريخية وبطاقات جوائز قابلة للمشاركة.

بلا إعلانات ويدعم Android TV
• خالٍ تماماً من الإعلانات والتتبع، مع دعم الأجهزة اللوحية وAndroid TV."""),

    ("hi-IN", "Hindi (India)", "SideQuest: बिना विज्ञापन RPG", "रोज़ाना सैर को बिना विज्ञापन ऑडियो RPG बनाएँ, AI और GPS के साथ।",
     """अपनी रोज़ की सैर को इंटरैक्टिव ऑडियो RPG एडवेंचर में बदलें। SideQuest पास के पार्कों, स्मारकों, ऐतिहासिक पट्टिकाओं और कैफ़े को AI डंजन मास्टर की कहानियों से जोड़ता है।

असली जगहें खोजें
• लाइव GPS और OpenStreetMap आपके आसपास के वास्तविक स्थल दिखाते हैं।
• बिना GPS सिग्नल के भी इनडोर मोड में कहानियाँ सुनें।

वक्ता और पॉकेट गाइड
• 4 नैरेटर और 4 टोन (सौम्य, रहस्यमयी, महाकाव्य, रोचक) तुरंत वॉइस प्रीव्यू के साथ।
• हैंड्स-फ़्री संकेत, लाइव ETA और km/mi विकल्प।

चुनौतियाँ और ट्रॉफ़ी कार्ड
• दैनिक बाउंटी, साप्ताहिक लक्ष्य, स्ट्रीक और क्षेत्र मास्टरी रैंक।
• Gemini Vision पट्टिका स्कैन, पहेलियाँ और साझा करने योग्य ट्रॉफ़ी कार्ड।

पूरी तरह विज्ञापन-मुक्त
• 100% विज्ञापन-मुक्त और प्राइवेसी-फर्स्ट; टैबलेट और Android TV समर्थित।"""),

    ("id", "Indonesian", "SideQuest: RPG Tanpa Iklan", "Ubah jalan harian jadi RPG audio tanpa iklan dengan AI & GPS.",
     """Ubah aktivitas jalan kaki harian menjadi petualangan RPG audio interaktif. SideQuest menghubungkan taman, monumen, plakat sejarah, dan kafe lokal menjadi misi nyata bersama AI Dungeon Master.

JELAJAHI TEMPAT NYATA
• GPS langsung dan OpenStreetMap menemukan landmark nyata di sekitarmu.
• Mode dalam ruangan tetap memungkinkan eksplorasi tanpa sinyal GPS.

NARATOR & PANDUAN SAKU
• 4 persona narator dan 4 nada cerita (Santai, Misterius, Epik, Cerdas) dengan pratinjau suara.
• Petunjuk arah suara, peringatan jarak, ETA langsung, dan pilihan km/mi.

TANTANGAN, VISION & TEMPA
• Misi harian, target mingguan, streak jalan kaki, dan penguasaan distrik.
• Pindai plakat dengan Gemini Vision, teka-teki sejarah, dan kartu trofi yang bisa dibagikan.

TANPA IKLAN & ANDROID TV
• 100% bebas iklan tanpa pelacakan pihak ketiga; mendukung tablet dan Android TV."""),

    ("th", "Thai (Thailand)", "SideQuest: RPG ไร้โฆษณา", "เปลี่ยนการเดินทุกวันเป็น RPG เสียงไร้โฆษณาด้วย AI และ GPS",
     """เปลี่ยนการเดินประจำวันให้เป็นการผจญภัย RPG เสียงสุดเพลิน SideQuest เชื่อมโยงสวนสาธารณะ อนุสาวรีย์ ป้ายประวัติศาสตร์ และคาเฟ่ใกล้ตัวให้เป็นเควสต์จริงที่เล่าโดย AI Dungeon Master

สำรวจสถานที่จริง
• GPS สดและ OpenStreetMap ช่วยค้นหาแลนด์มาร์กจริงรอบตัวคุณ
• มีโหมดในร่มสำหรับฟังเรื่องราวได้แม้ไม่มีสัญญาณ GPS

ผู้บรรยายและไกด์พกพา
• 4 บุคลิกผู้บรรยาย และ 4 โทนเสียง (อบอุ่น ลึกลับ มหากาพย์ ขี้เล่น) พร้อมฟังตัวอย่างทันที
• แจ้งเตือนระยะใกล้ เวลาถึงโดยประมาณ และสลับหน่วย km/mi ได้

ภารกิจ เครื่องสแกน และการ์ดถ้วยรางวัล
• ภารกิจรายวัน เป้าหมายรายสัปดาห์ สตรีคการเดิน และระดับความชำนาญพื้นที่
• สแกนป้ายด้วย Gemini Vision ปริศนาประวัติศาสตร์ และแชร์การ์ดถ้วยรางวัล

ไร้โฆษณาและรองรับ Android TV
• ปลอดภัย ไร้โฆษณา 100% และไม่ติดตามผู้ใช้ รองรับแท็บเล็ตและ Android TV"""),

    ("vi", "Vietnamese", "SideQuest: RPG Không Quảng Cáo", "Biến mỗi buổi đi bộ thành RPG âm thanh không quảng cáo với AI, GPS.",
     """Biến chuyến đi bộ hằng ngày thành cuộc phiêu lưu RPG âm thanh tương tác. SideQuest kết nối công viên, di tích, bảng lịch sử và quán cà phê gần bạn thành nhiệm vụ thực tế do AI Dungeon Master kể chuyện.

KHÁM PHÁ ĐỊA ĐIỂM THỰC
• GPS trực tiếp và OpenStreetMap tìm kiếm địa danh thật quanh bạn.
• Chế độ trong nhà giúp nghe cốt truyện ngay cả khi không có GPS.

NGƯỜI KỂ CHUYỆN & HƯỚNG DẪN BỎ TÚI
• 4 nhân vật kể chuyện và 4 sắc thái (Ấm áp, Bí ẩn, Sử thi, Hóm hỉnh) kèm nghe thử giọng đọc.
• Gợi ý rẽ đường bằng giọng nói, ETA trực tiếp và tùy chọn km/dặm.

NHIỆM VỤ, QUÉT DI TÍCH & THẺ CÚP
• Thử thách mỗi ngày, mục tiêu tuần, chuỗi ngày đi bộ và cấp bậc khu vực.
• Quét bảng thông tin bằng Gemini Vision, giải đố lịch sử và chia sẻ thẻ cúp.

KHÔNG QUẢNG CÁO & HỖ TRỢ ANDROID TV
• 100% không quảng cáo, không theo dõi bên thứ ba; tương thích máy tính bảng và Android TV."""),

    ("ja-JP", "Japanese (Japan)", "SideQuest: 広告なし音声RPG散歩", "毎日の散歩をAIとGPSで楽しむ広告なしの音声RPG冒険に変えよう。",
     """毎日の散歩をインタラクティブな音声RPGアドベンチャーに。SideQuestは身近な公園、記念碑、歴史銘板、カフェをAIダンジョンマスターが語る実在クエストに変えます。

現実のスポットを探索
• リアルタイムGPSとOpenStreetMapで周辺のスポットを発見。
• 屋内モードならGPSがなくても物語を楽しめます。

語り手とポケットガイド
• 4人の語り手と4つのトーン（ほのぼの・ミステリー・壮大・ウィット）を音声プレビュー付きで切替。
• ハンズフリーの音声案内、到着予測時間、km/mi切替に対応。

日課・スキャン・トロフィーカード
• デイリー任務、週間目標、連続記録、エリア熟練度ランク。
• Gemini Vision銘板スキャン、歴史クイズ、共有できるトロフィーカード生成。

広告なし・Android TV対応
• 広告や追跡SDKゼロのプライバシー重視設計。タブレットとAndroid TVにも対応。"""),

    ("ko-KR", "Korean (South Korea)", "SideQuest: 광고 없는 오디오 RPG", "AI와 GPS로 매일의 산책을 광고 없는 오디오 RPG 모험으로 바꾸세요.",
     """일상의 산책을 몰입감 있는 오디오 RPG 모험으로 바꿔보세요. SideQuest는 주변 공원, 기념비, 역사 명판, 카페를 AI 던전 마스터가 들려주는 실제 퀘스트로 연결합니다.

실제 장소 탐험
• 실시간 GPS와 OpenStreetMap으로 주변 명소를 발견하세요.
• 실내 모드로 GPS 신호 없이도 이야기를 즐길 수 있습니다.

내레이터와 포켓 가이드
• 4명의 내레이터와 4가지 톤(포근함, 미스터리, 서사, 재치)을 미리 듣기로 선택.
• 핸즈프리 음성 안내, 실시간 도착 예정 시간, km/mi 단위 지원.

일일 도전과 트로피 카드
• 일일 현상금, 주간 목표, 연속 기록, 구역 숙련도 등급.
• Gemini Vision 명판 스캔, 역사 수수께끼, 공유 가능한 트로피 카드 제작.

광고 제로 & Android TV 지원
• 광고와 추적기 없는 프라이버시 중심 설계. 태블릿과 Android TV 지원."""),

    ("zh-CN", "Chinese (Simplified)", "SideQuest：无广告音频RPG步行", "用AI旁白与GPS地图，把每日散步变成无广告的实景音频RPG。",
     """把日常散步变成身临其境的实景音频RPG冒险。SideQuest将附近的公园、纪念碑、历史铭牌与街角咖啡馆化作由AI主持人讲述的真实任务点。

探索真实地点
• 实时GPS与OpenStreetMap发现身边的真实地标。
• 室内模式让你在无GPS信号时也能畅听故事。

多角色旁白与口袋向导
• 4位讲述者与4种故事语气（温馨、神秘、史诗、风趣），支持一键语音试听。
• 免提语音提示、实时预计到达时间与公里/英里切换。

每日任务与奖杯卡片
• 每日悬赏、每周目标、连续打卡与区域探索等级。
• Gemini Vision铭牌识别、历史谜题与可分享的收藏奖杯卡。

无广告・支持Android TV
• 100%无广告、无第三方追踪，适配平板与Android TV。"""),

    ("zh-TW", "Chinese (Traditional)", "SideQuest：無廣告音訊RPG步行", "用AI旁白與GPS地圖，把每日散步變成無廣告的實景音訊RPG。",
     """把日常散步變成身歷其境的實景音訊RPG冒險。SideQuest將附近的公園、紀念碑、歷史銘牌與在地咖啡館化作由AI主持人講述的真實任務點。

探索真實地點
• 即時GPS與OpenStreetMap發掘身邊的真實地標。
• 室內模式讓你在無GPS訊號時也能暢聽故事。

多角色旁白與口袋嚮導
• 4位講述者與4種故事語氣（溫馨、神祕、史詩、風趣），支援一鍵語音試聽。
• 免持語音提示、即時預計抵達時間與公里/英里切換。

每日任務與獎盃卡片
• 每日懸賞、每週目標、連續紀錄與區域探索等級。
• Gemini Vision銘牌辨識、歷史謎題與可分享的收藏獎盃卡。

無廣告・支援Android TV
• 100%無廣告、無第三方追蹤，支援平板與Android TV。"""),

    ("uk", "Ukrainian (Ukraine)", "SideQuest: RPG Без Реклами", "Перетворіть прогулянки на аудіо-RPG без реклами з ШІ та GPS.",
     """Перетворіть щоденні прогулянки на інтерактивну аудіо-RPG пригоду. SideQuest поєднує парки, пам'ятники, історичні таблички та кав'ярні з живими квестами від ШІ-майстра.

ДОСЛІДЖУЙТЕ РЕАЛЬНІ МІСЦЯ
• Живий GPS і OpenStreetMap знаходять реальні пам'ятки поруч із вами.
• Режим у приміщенні працює навіть без сигналу GPS.

ОПОВІДАЧІ ТА КИШЕНЬКОВИЙ ГІД
• 4 стилі оповідача та 4 тони (Затишний, Таємничий, Епічний, Дотепний).
• Голосові підказки, ETA, вибір темпу та одиниць км/милі.

ЗАВДАННЯ, СКАНЕР ТА КУЗНЯ
• Щоденні доручення, тижневі цілі, серії прогулянок і майстерність районів.
• Сканування табличок Gemini Vision, загадки й картки трофеїв.

БЕЗ РЕКЛАМИ Й ANDROID TV
• 100% без реклами та трекерів; підтримка планшетів і Android TV."""),

    ("cs-CZ", "Czech (Czechia)", "SideQuest: RPG Bez Reklam", "Proměňte procházky v audio RPG bez reklam s AI a GPS mapou.",
     """Proměňte každodenní procházky v interaktivní audio RPG dobrodružství. SideQuest propojuje parky, památky, desky a kavárny s reálnými úkoly od vašeho AI vypravěče.

OBJEVUJTE REÁLNÁ MÍSTA
• Živé GPS a OpenStreetMap odhalují skutečná místa ve vašem okolí.
• Vnitřní režim funguje i bez GPS signálu.

VYPRAVĚČI A KAPESNÍ PRŮVODCE
• 4 role vypravěče a 4 tóny (Útulný, Tajemný, Epický, Vtipný) s ukázkou hlasu.
• Hlasová navigace, živé ETA a volba km/mi.

VÝZVY, SKENER A KOVÁRNA
• Denní úkoly, týdenní cíle, série chůze a mistrovství čtvrtí.
• Skenování desek Gemini Vision, hádanky a sdílitelné trofejní karty.

BEZ REKLAM A ANDROID TV
• 100% bez reklam a sledování; optimalizováno pro tablety a Android TV."""),

    ("el-GR", "Greek (Greece)", "SideQuest: RPG Χωρίς Διαφήμιση", "Κάντε τις βόλτες audio RPG χωρίς διαφημίσεις με AI και GPS.",
     """Μετατρέψτε κάθε περίπατο σε διαδραστική audio RPG περιπέτεια. Το SideQuest συνδέει πάρκα, μνημεία, ιστορικές πλακέτες και καφέ με αληθινές αποστολές από τον AI αφηγητή σας.

ΑΝΑΚΑΛΥΨΤΕ ΠΡΑΓΜΑΤΙΚΑ ΜΕΡΗ
• Ζωντανό GPS και OpenStreetMap για πραγματικά αξιοθέατα γύρω σας.
• Λειτουργία εσωτερικού χώρου ακόμα και χωρίς σήμα GPS.

ΑΦΗΓΗΤΕΣ & ΟΔΗΓΟΣ ΤΣΕΠΗΣ
• 4 ρόλοι αφήγησης και 4 τόνοι με άμεση φωνητική προεπισκόπηση.
• Φωνητικές οδηγίες, ETA και επιλογή km/mi.

ΠΡΟΚΛΗΣΕΙΣ & ΚΑΡΤΕΣ ΤΡΟΠΑΙΩΝ
• Καθημερινές αποστολές, εβδομαδιαίοι στόχοι και κατάταξη περιοχών.
• Σάρωση πλακετών Gemini Vision, γρίφοι και κοινοποιήσιμες κάρτες τροπαίων.

ΧΩΡΙΣ ΔΙΑΦΗΜΙΣΕΙΣ & ANDROID TV
• 100% χωρίς διαφημίσεις και παρακολούθηση, έτοιμο για tablet και Android TV."""),

    ("ro", "Romanian (Romania)", "SideQuest: RPG Fără Reclame", "Transformă plimbările într-un RPG audio fără reclame cu AI și GPS.",
     """Transformă plimbările zilnice în aventuri RPG audio interactive. SideQuest conectează parcuri, monumente, plăci istorice și cafenele reale la misiuni narate de Dungeon Master-ul tău AI.

EXPLOREAZĂ LOCURI REALE
• GPS live și OpenStreetMap pentru repere autentice din apropiere.
• Mod interior disponibil chiar și fără semnal GPS.

NARATORI ȘI GHID DE BUZUNAR
• 4 naratori și 4 tonuri (Confortabil, Misterios, Epic, Glumeț) cu previzualizare vocală.
• Indicații vocale, ETA în timp real și unități km/mi.

PROVOCĂRI, SCANER ȘI FORJĂ
• Misiuni zilnice, obiective săptămânale, serii de pași și ranguri pe cartier.
• Scanare plăci cu Gemini Vision, ghicitori și carduri trofeu de distribuit.

FĂRĂ RECLAME ȘI ANDROID TV
• 100% fără reclame și fără urmărire; suport pentru tablete și Android TV."""),

    ("hu-HU", "Hungarian (Hungary)", "SideQuest: Reklámmentes RPG", "Váltsd a sétákat reklámmentes audio RPG-vé AI-val és GPS-szel.",
     """Alakítsd át a mindennapi sétákat interaktív audio RPG kalanddá. A SideQuest valódi parkokat, emlékműveket, táblákat és kávézókat kapcsol AI mesélőd küldetéseihez.

FEDEZD FEL A VALÓS HELYEKET
• Élő GPS és OpenStreetMap mutatja a közeli látnivalókat.
• Beltéri mód GPS-jel nélkül is használható.

MESÉLŐK ÉS ZSEBÚTMUTATÓ
• 4 mesélői szerep és 4 hangulat (Barátságos, Rejtélyes, Epikus, Szellemes).
• Kéz nélküli hangos útmutatás, élő ETA és km/mi választás.

KIHÍVÁSOK ÉS TRÓFEAKÁRTYÁK
• Napi küldetések, heti célok, sorozatok és városrész-mesteri rangok.
• Táblaszkennelés Gemini Visionnel, találós kérdések és megosztható trófeakártyák.

REKLÁMMENTES & ANDROID TV
• 100% reklám- és követésmentes, táblagépre és Android TV-re optimalizálva."""),

    ("da-DK", "Danish (Denmark)", "SideQuest: Reklamefri RPG", "Gør daglige gåture til et reklamefrit audio-RPG med AI og GPS.",
     """Gør dine daglige gåture til interaktive audio-RPG-eventyr. SideQuest forvandler parker, monumenter, mindeplader og caféer til ægte quests fortalt af din AI-fortæller.

UDFORSK RIGTIGE STEDER
• Live GPS og OpenStreetMap finder virkelige vartegn nær dig.
• Indendørstilstand virker også uden GPS-signal.

FORTÆLLERE & LOMMEGUIDE
• 4 fortællere og 4 stemninger (Hyggelig, Mystisk, Episk, Vittig) med stemmeprøve.
• Håndfri talevejledning, live ETA og valg mellem km/mi.

UDFORDRINGER & TROFÆKORT
• Daglige opgaver, ugemål, gå-stimer og områdemesterskab.
• Scan plader med Gemini Vision, løs gåder og del samlerkort.

REKLAMEFRI & ANDROID TV
• 100 % reklamefri uden sporing, klar til tablets og Android TV."""),

    ("fi-FI", "Finnish (Finland)", "SideQuest: Mainokseton RPG", "Muuta päivittäiset kävelyt mainoksettomaksi audio-RPG:ksi AI:lla.",
     """Muuta arkiset kävelylenkit vuorovaikutteisiksi audio-RPG-seikkailuiksi. SideQuest yhdistää puistot, muistomerkit, laatat ja kahvilat AI-pelinjohtajasi tarinoihin.

TUTKI OIKEITA PAIKKOJA
• Live-GPS ja OpenStreetMap löytävät todelliset kohteet ympäriltäsi.
• Sisätila mahdollistaa tarinoiden kuuntelun myös ilman GPS:ää.

KERTOJAT & TASKUOPAS
• 4 kertojaa ja 4 tunnelmaa ääniesikatselulla.
• Handsfree-ääniopastus, reaaliaikainen ETA ja km/mi-valinta.

HAASTEET & POKAALIKORTIT
• Päivittäiset tehtävät, viikkotavoitteet, putket ja alueiden hallinta.
• Laattojen skannaus Gemini Visionilla, arvoitukset ja jaettavat kortit.

MAINOKSETON & ANDROID TV
• 100 % mainokseton ja ilman seurantaa; tuki tableteille ja Android TV:lle."""),

    ("no-NO", "Norwegian (Norway)", "SideQuest: Reklamefri Lyd-RPG", "Gjør hver gåtur til et reklamefritt lyd-RPG med AI og GPS.",
     """Gjør daglige gåturer om til interaktive lyd-RPG-eventyr. SideQuest knytter parker, monumenter, plaketter og kafeer til ekte oppdrag fortalt av din AI-forteller.

UTFORSK EKTE STEDER
• Live GPS og OpenStreetMap oppdager ekte landemerker nær deg.
• Innendørsmodus lar deg oppleve historier uten GPS-signal.

FORTELLERE & LOMMEGUIDE
• 4 fortellere og 4 stemninger med rask stemmeforhåndsvisning.
• Håndfri stemmeveiledning, live ETA og valg av km/mi.

UTFORDRINGER & TROFÉKORT
• Daglige oppdrag, ukemål, gårekker og områdemestring.
• Skann plaketter med Gemini Vision, løs gåter og del trofékort.

REKLAMEFRI & ANDROID TV
• 100 % reklamefri uten sporing, tilpasset nettbrett og Android TV."""),

    ("ms", "Malay (Malaysia)", "SideQuest: RPG Tanpa Iklan", "Tukar jalan harian kepada RPG audio tanpa iklan dengan AI & GPS.",
     """Tukar aktiviti berjalan harian menjadi pengembaraan RPG audio interaktif. SideQuest menghubungkan taman, monumen, plak sejarah dan kafe tempatan kepada misi sebenar bersama AI Dungeon Master.

TEROKAI LOKASI SEBENAR
• GPS langsung dan OpenStreetMap menemui mercu tanda sebenar di sekeliling anda.
• Mod dalaman membolehkan penerokaan walaupun tanpa isyarat GPS.

PENCERITA & PANDUAN POKET
• 4 personaliti pencerita dan 4 nada dengan pratonton suara segera.
• Panduan suara bebas tangan, ETA langsung dan pilihan km/batu.

CABARAN & KAD TROFI
• Tugasan harian, sasaran mingguan, siri berjalan dan penguasaan daerah.
• Imbas plak menggunakan Gemini Vision, teka-teki sejarah dan kongsi kad trofi.

TANPA IKLAN & ANDROID TV
• 100% bebas iklan tanpa penjejakan pihak ketiga; sedia untuk tablet dan Android TV."""),

    ("bn-BD", "Bengali (Bangladesh)", "SideQuest: বিজ্ঞাপনহীন RPG", "AI ও GPS-সহ প্রতিদিনের হাঁটাকে বিজ্ঞাপনহীন অডিও RPG বানান।",
     """প্রতিদিনের হাঁটাকে ইন্টারঅ্যাক্টিভ অডিও RPG অভিযানে বদলে দিন। SideQuest আশপাশের পার্ক, স্মারক, ঐতিহাসিক ফলক ও ক্যাফেকে আপনার AI ডানজন মাস্টারের গল্পে রূপান্তর করে।

বাস্তব স্থান আবিষ্কার করুন
• লাইভ GPS ও OpenStreetMap আপনার আশপাশের আসল ল্যান্ডমার্ক দেখায়।
• GPS না থাকলেও ইনডোর মোডে গল্প শুনতে পারবেন।

কথক ও পকেট গাইড
• ৪ জন কথক ও ৪টি টোন সাথে সাথে ভয়েস প্রিভিউসহ।
• হ্যান্ডস-ফ্রি ভয়েস নির্দেশনা, লাইভ ETA ও km/mi বিকল্প।

চ্যালেঞ্জ ও ট্রফি কার্ড
• দৈনিক বাউন্টি, সাপ্তাহিক লক্ষ্য, স্ট্রিক ও এলাকার দক্ষতা।
• Gemini Vision ফলক স্ক্যান, ধাঁধা ও শেয়ারযোগ্য ট্রফি কার্ড।

সম্পূর্ণ বিজ্ঞাপনমুক্ত
• ১০০% বিজ্ঞাপনমুক্ত ও ট্র্যাকারবিহীন; ট্যাবলেট ও Android TV সমর্থিত।"""),
]


def main():
    banned = ["#1", "best app", "top rated", "award-winning", "download now", "install now", "free!", "100% free"]
    bad_abbrev = ["Без Рекл.", "Fără Recl.", "Ko Ads", "Χωρίς Διαφ.", "NoAds"]

    errors = []
    with open(OUTPUT_CSV, "w", encoding="utf-8", newline="") as f:
        writer = csv.writer(f)
        writer.writerow(["language", "language_name", "app_name", "short_description", "full_description"])
        for lang, lang_name, app_name, short_desc, full_desc in ROWS:
            writer.writerow([lang, lang_name, app_name, short_desc, full_desc])
            if len(app_name) > 30:
                errors.append(f"{lang}: app_name len={len(app_name)} > 30: {app_name}")
            if len(short_desc) > 80:
                errors.append(f"{lang}: short_description len={len(short_desc)} > 80: {short_desc}")
            if len(full_desc) > 4000:
                errors.append(f"{lang}: full_description len={len(full_desc)} > 4000")
            combined_low = (app_name + " " + short_desc + " " + full_desc).lower()
            for b in banned:
                if b in combined_low:
                    errors.append(f"{lang}: banned phrase '{b}'")
            for ab in bad_abbrev:
                if ab in app_name:
                    errors.append(f"{lang}: awkward abbreviation '{ab}' in app_name")
            print(f"  {lang:7s} | name({len(app_name):2d}): {app_name:30s} | short({len(short_desc):2d}) | full({len(full_desc):4d})")

    print(f"\nWrote {len(ROWS)} rows to {OUTPUT_CSV}. Errors: {len(errors)}")
    for e in errors:
        print("  ERR:", e)
    assert not errors, "CSV validation failed!"


if __name__ == "__main__":
    main()
