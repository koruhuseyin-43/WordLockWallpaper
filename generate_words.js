const fs = require('fs');
const path = 'C:\\Users\\HÜSEYİN KORU\\.gemini\\antigravity\\scratch\\WordLockWallpaper\\app\\src\\main\\assets\\oxford_words.json';

const words = [
  // A1 - A2
  {
    english: "ability",
    turkish: "yetenek, kabiliyet",
    phonetic: "/əˈbɪl.ə.ti/",
    partOfSpeech: "noun",
    exampleEn: "She has the ability to speak four languages fluently.",
    exampleTr: "Dört dili akıcı bir şekilde konuşma yeteneğine sahip.",
    level: "A2",
    imageKeyword: "talent skill art painting"
  },
  {
    english: "courage",
    turkish: "cesaret, yüreklilik",
    phonetic: "/ˈkʌr.ɪdʒ/",
    partOfSpeech: "noun",
    exampleEn: "It takes courage to stand up and speak your mind.",
    exampleTr: "Ayağa kalkıp fikrini söylemek cesaret ister.",
    level: "A2",
    imageKeyword: "cliff edge sunrise lion brave"
  },
  {
    english: "achieve",
    turkish: "başarmak, elde etmek",
    phonetic: "/əˈtʃiːv/",
    partOfSpeech: "verb",
    exampleEn: "You can achieve anything with dedication and hard work.",
    exampleTr: "Özveri ve sıkı çalışmayla her şeyi başarabilirsin.",
    level: "A2",
    imageKeyword: "trophy success mountain summit"
  },
  {
    english: "advice",
    turkish: "tavsiye, öğüt",
    phonetic: "/ədˈvaɪs/",
    partOfSpeech: "noun",
    exampleEn: "My teacher gave me some valuable advice about my career.",
    exampleTr: "Öğretmenim kariyerim hakkında bana çok değerli tavsiyeler verdi.",
    level: "A1",
    imageKeyword: "wisdom mentor guide compass"
  },
  {
    english: "belong",
    turkish: "ait olmak",
    phonetic: "/bɪˈlɒŋ/",
    partOfSpeech: "verb",
    exampleEn: "This ancient manuscript belongs in a museum.",
    exampleTr: "Bu antik el yazması bir müzeye ait.",
    level: "A2",
    imageKeyword: "family home comfort belonging"
  },
  {
    english: "discover",
    turkish: "keşfetmek, bulmak",
    phonetic: "/dɪˈskʌv.ər/",
    partOfSpeech: "verb",
    exampleEn: "Scientists continue to discover new species in deep oceans.",
    exampleTr: "Bilim insanları derin okyanuslarda yeni türler keşfetmeye devam ediyor.",
    level: "A2",
    imageKeyword: "telescope explorer space ocean"
  },
  {
    english: "encourage",
    turkish: "cesaretlendirmek, teşvik etmek",
    phonetic: "/ɪnˈkʌr.ɪdʒ/",
    partOfSpeech: "verb",
    exampleEn: "Parents should encourage their children to read books.",
    exampleTr: "Ebeveynler çocuklarını kitap okumaya teşvik etmelidir.",
    level: "A2",
    imageKeyword: "applause cheer support coach"
  },
  {
    english: "forgive",
    turkish: "affetmek, bağışlamak",
    phonetic: "/fəˈɡɪv/",
    partOfSpeech: "verb",
    exampleEn: "It is not always easy to forgive someone who hurt you.",
    exampleTr: "Seni inciten birini affetmek her zaman kolay değildir.",
    level: "A2",
    imageKeyword: "peace hug hands sunset calm"
  },
  {
    english: "imagine",
    turkish: "hayal etmek, tasavvur etmek",
    phonetic: "/ɪˈmædʒ.ɪn/",
    partOfSpeech: "verb",
    exampleEn: "Imagine a world where renewable energy powers every home.",
    exampleTr: "Yenilenebilir enerjinin her eve güç sağladığı bir dünya hayal edin.",
    level: "A1",
    imageKeyword: "dream stars galaxy universe imagination"
  },
  {
    english: "journey",
    turkish: "seyahat, yolculuk",
    phonetic: "/ˈdʒɜː.ni/",
    partOfSpeech: "noun",
    exampleEn: "Life is a long journey full of valuable lessons.",
    exampleTr: "Hayat, değerli derslerle dolu uzun bir yolculuktur.",
    level: "A2",
    imageKeyword: "open road highway mountains scenic"
  },

  // B1
  {
    english: "curious",
    turkish: "meraklı, ilginç",
    phonetic: "/ˈkjʊə.ri.əs/",
    partOfSpeech: "adjective",
    exampleEn: "Babies are curious about everything around them.",
    exampleTr: "Bebekler etraflarındaki her şey hakkında meraklıdır.",
    level: "B1",
    imageKeyword: "curious cat eye explore"
  },
  {
    english: "efficient",
    turkish: "verimli, etkili",
    phonetic: "/ɪˈfɪʃ.ənt/",
    partOfSpeech: "adjective",
    exampleEn: "Solar energy is becoming more efficient every year.",
    exampleTr: "Güneş enerjisi her geçen yıl daha verimli hale geliyor.",
    level: "B1",
    imageKeyword: "solar panel technology modern"
  },
  {
    english: "hesitate",
    turkish: "tereddüt etmek, duraksamak",
    phonetic: "/ˈhez.ɪ.teɪt/",
    partOfSpeech: "verb",
    exampleEn: "Do not hesitate to ask if you need any help.",
    exampleTr: "Bir yardıma ihtiyacın olursa sormaktan tereddüt etme.",
    level: "B1",
    imageKeyword: "crossroads decision pathway"
  },
  {
    english: "magnificent",
    turkish: "muhteşem, görkemli",
    phonetic: "/mæɡˈnɪf.ɪ.sənt/",
    partOfSpeech: "adjective",
    exampleEn: "The view from the mountain summit was magnificent.",
    exampleTr: "Dağın zirvesinden görünen manzara muhteşemdi.",
    level: "B1",
    imageKeyword: "mountain summit stars night sky"
  },
  {
    english: "obstacle",
    turkish: "engel, mani",
    phonetic: "/ˈɒb.stə.kəl/",
    partOfSpeech: "noun",
    exampleEn: "Perseverance helps you overcome every obstacle.",
    exampleTr: "Azim, her engeli aşmanıza yardımcı olur.",
    level: "B1",
    imageKeyword: "mountain climbing rock obstacle"
  },
  {
    english: "wander",
    turkish: "amaçsızca dolaşmak, gezinmek",
    phonetic: "/ˈwɒn.dər/",
    partOfSpeech: "verb",
    exampleEn: "We loved to wander through the quiet forest trails.",
    exampleTr: "Sessiz orman patikalarında gezinmeyi çok severdik.",
    level: "B1",
    imageKeyword: "misty forest trail fog pathway"
  },
  {
    english: "accurate",
    turkish: "doğru, kesin, tam",
    phonetic: "/ˈæk.jə.rət/",
    partOfSpeech: "adjective",
    exampleEn: "The GPS provided accurate directions to our destination.",
    exampleTr: "GPS, hedefimize giden kesin ve doğru yol tarifini sağladı.",
    level: "B1",
    imageKeyword: "target archery arrow bullseye"
  },
  {
    english: "benefit",
    turkish: "fayda, yarar, kazanç",
    phonetic: "/ˈben.ɪ.fɪt/",
    partOfSpeech: "noun",
    exampleEn: "Regular exercise brings enormous benefits to health.",
    exampleTr: "Düzenli egzersiz sağlığa çok büyük faydalar getirir.",
    level: "B1",
    imageKeyword: "healthy food nature running"
  },
  {
    english: "challenge",
    turkish: "meydan okuma, zorluk",
    phonetic: "/ˈtʃæl.ɪndʒ/",
    partOfSpeech: "noun",
    exampleEn: "Learning a new language is a great mental challenge.",
    exampleTr: "Yeni bir dil öğrenmek harika bir zihinsel meydan okumadır.",
    level: "B1",
    imageKeyword: "climbing peak rock mountain"
  },
  {
    english: "determine",
    turkish: "belirlemek, azmetmek",
    phonetic: "/dɪˈtɜː.mɪn/",
    partOfSpeech: "verb",
    exampleEn: "Your attitude will determine your altitude in life.",
    exampleTr: "Tutkunuz ve tavrınız hayattaki yüksekliğinizi belirler.",
    level: "B1",
    imageKeyword: "determination focus eyes athlete"
  },
  {
    english: "essential",
    turkish: "temel, vazgeçilmez, hayati",
    phonetic: "/ɪˈsen.ʃəl/",
    partOfSpeech: "adjective",
    exampleEn: "Water and clean air are essential for all living creatures.",
    exampleTr: "Su ve temiz hava tüm canlılar için hayati öneme sahiptir.",
    level: "B1",
    imageKeyword: "water drop leaf nature pure"
  },
  {
    english: "frequent",
    turkish: "sık, sık sık olan",
    phonetic: "/ˈfriː.kwənt/",
    partOfSpeech: "adjective",
    exampleEn: "Trains make frequent stops along the suburban line.",
    exampleTr: "Trenler banliyö hattı boyunca sık duruşlar yapar.",
    level: "B1",
    imageKeyword: "train railway motion blur clock"
  },
  {
    english: "guarantee",
    turkish: "garanti etmek, temin etmek",
    phonetic: "/ˌɡær.ənˈtiː/",
    partOfSpeech: "verb",
    exampleEn: "Hard work does not always guarantee quick wealth, but it builds character.",
    exampleTr: "Çok çalışmak her zaman hızlı zenginliği garanti etmez ama karakter inşa eder.",
    level: "B1",
    imageKeyword: "shield lock security vault"
  },
  {
    english: "inspire",
    turkish: "ilham vermek, esinlendirmek",
    phonetic: "/ɪnˈspaɪər/",
    partOfSpeech: "verb",
    exampleEn: "Her speech inspired thousands of young scientists.",
    exampleTr: "Konuşması binlerce genç bilim insanına ilham verdi.",
    level: "B1",
    imageKeyword: "lightbulb idea brainstorm neon"
  },
  {
    english: "maintain",
    turkish: "sürdürmek, korumak, bakım yapmak",
    phonetic: "/meɪnˈteɪn/",
    partOfSpeech: "verb",
    exampleEn: "It takes daily effort to maintain good habits.",
    exampleTr: "İyi alışkanlıkları sürdürmek günlük çaba gerektirir.",
    level: "B1",
    imageKeyword: "garden balance zen stones"
  },
  {
    english: "opportunity",
    turkish: "fırsat, olanak",
    phonetic: "/ˌɒp.əˈtʃuː.nə.ti/",
    partOfSpeech: "noun",
    exampleEn: "Every difficulty hides an opportunity for growth.",
    exampleTr: "Her zorluk, gelişim için bir fırsat saklar.",
    level: "B1",
    imageKeyword: "open door sunrise pathway future"
  },
  {
    english: "patience",
    turkish: "sabır, tahammül",
    phonetic: "/ˈpeɪ.ʃəns/",
    partOfSpeech: "noun",
    exampleEn: "Patience and persistence will overcome all hurdles.",
    exampleTr: "Sabır ve ısrar tüm engellerin üstesinden gelecektir.",
    level: "B1",
    imageKeyword: "hourglass sand time calm lake"
  },
  {
    english: "reliable",
    turkish: "güvenilir, itimat edilir",
    phonetic: "/rɪˈlaɪ.ə.bəl/",
    partOfSpeech: "adjective",
    exampleEn: "He is a reliable friend who always keeps his promises.",
    exampleTr: "Her zaman sözünü tutan güvenilir bir arkadaştır.",
    level: "B1",
    imageKeyword: "lighthouse ocean storm beacon"
  },
  {
    english: "significant",
    turkish: "önemli, kayda değer",
    phonetic: "/sɪɡˈnɪf.ɪ.kənt/",
    partOfSpeech: "adjective",
    exampleEn: "The discovery marked a significant milestone in medicine.",
    exampleTr: "Bu keşif, tıpta kayda değer bir kilometre taşı oldu.",
    level: "B1",
    imageKeyword: "milestone marker historical monument"
  },
  {
    english: "valuable",
    turkish: "değerli, kıymetli",
    phonetic: "/ˈvæl.jə.bəl/",
    partOfSpeech: "adjective",
    exampleEn: "Time is our most valuable and non-renewable resource.",
    exampleTr: "Zaman, en değerli ve yenilenemez kaynağımızdır.",
    level: "B1",
    imageKeyword: "diamond golden pocket watch antique"
  },

  // B2
  {
    english: "abandon",
    turkish: "terk etmek, vazgeçmek",
    phonetic: "/əˈbæn.dən/",
    partOfSpeech: "verb",
    exampleEn: "They had to abandon the car in the deep snow.",
    exampleTr: "Arabayı derin karda terk etmek zorunda kaldılar.",
    level: "B2",
    imageKeyword: "abandoned house misty winter"
  },
  {
    english: "deliberate",
    turkish: "kasıtlı, planlı, ölçülü",
    phonetic: "/dɪˈlɪb.ər.ət/",
    partOfSpeech: "adjective",
    exampleEn: "It was a deliberate decision to leave the busy city.",
    exampleTr: "Kalabalık şehirden ayrılmak kasıtlı ve planlı bir karardı.",
    level: "B2",
    imageKeyword: "chess move deliberate strategy"
  },
  {
    english: "gratitude",
    turkish: "minnettarlık, şükran",
    phonetic: "/ˈɡræt.ɪ.tʃuːd/",
    partOfSpeech: "noun",
    exampleEn: "She expressed her deep gratitude for all the support.",
    exampleTr: "Tüm destek için derin şükranlarını dile getirdi.",
    level: "B2",
    imageKeyword: "sunrise calm gratitude peace"
  },
  {
    english: "inevitable",
    turkish: "kaçınılmaz, çaresiz",
    phonetic: "/ɪnˈev.ɪ.tə.bəl/",
    partOfSpeech: "adjective",
    exampleEn: "Change is an inevitable part of life.",
    exampleTr: "Değişim hayatın kaçınılmaz bir parçasıdır.",
    level: "B2",
    imageKeyword: "autumn leaves falling change"
  },
  {
    english: "negotiate",
    turkish: "müzakere etmek, anlaşmaya varmak",
    phonetic: "/nəˈɡəʊ.ʃi.eɪt/",
    partOfSpeech: "verb",
    exampleEn: "They managed to negotiate a fair agreement.",
    exampleTr: "Adil bir anlaşma için müzakere etmeyi başardılar.",
    level: "B2",
    imageKeyword: "handshake meeting partnership"
  },
  {
    english: "pioneer",
    turkish: "öncü, yol açan kimse",
    phonetic: "/ˌpaɪəˈnɪər/",
    partOfSpeech: "noun",
    exampleEn: "She was a pioneer in the field of space research.",
    exampleTr: "Uzay araştırmaları alanında bir öncüydü.",
    level: "B2",
    imageKeyword: "astronaut space galaxy pioneer"
  },
  {
    english: "tranquil",
    turkish: "huzurlu, sakin, dingin",
    phonetic: "/ˈtræŋ.kwɪl/",
    partOfSpeech: "adjective",
    exampleEn: "The lake was so tranquil that the mountains reflected like a mirror.",
    exampleTr: "Göl o kadar dingindi ki dağlar ayna gibi yansıyordu.",
    level: "B2",
    imageKeyword: "lake reflection mountain calm"
  },
  {
    english: "vulnerable",
    turkish: "savunmasız, hassas",
    phonetic: "/ˈvʌl.nər.ə.bəl/",
    partOfSpeech: "adjective",
    exampleEn: "Small chicks are extremely vulnerable without their mother.",
    exampleTr: "Yavru kuşlar anneleri olmadan son derece savunmasızdır.",
    level: "B2",
    imageKeyword: "nest tiny bird nature"
  },
  {
    english: "anticipate",
    turkish: "önceden tahmin etmek, beklemek",
    phonetic: "/ænˈtɪs.ɪ.peɪt/",
    partOfSpeech: "verb",
    exampleEn: "Good planners anticipate potential roadblocks.",
    exampleTr: "İyi planlamacılar olası engelleri önceden tahmin eder.",
    level: "B2",
    imageKeyword: "storm clouds horizon anticipation"
  },
  {
    english: "comprehend",
    turkish: "kavramak, idrak etmek",
    phonetic: "/ˌkɒm.prɪˈhend/",
    partOfSpeech: "verb",
    exampleEn: "The child could not comprehend the scale of the universe.",
    exampleTr: "Çocuk evrenin büyüklüğünü kavrayamadı.",
    level: "B2",
    imageKeyword: "astronomy night sky wonder think"
  },
  {
    english: "distinguish",
    turkish: "ayırt etmek, farkını görmek",
    phonetic: "/dɪˈstɪŋ.ɡwɪʃ/",
    partOfSpeech: "verb",
    exampleEn: "It is important to distinguish fact from opinion.",
    exampleTr: "Olguyu fikirden ayırt etmek önemlidir.",
    level: "B2",
    imageKeyword: "magnifying glass inspection detail"
  },
  {
    english: "emphasize",
    turkish: "vurgulamak, önemini belirtmek",
    phonetic: "/ˈem.fə.saɪz/",
    partOfSpeech: "verb",
    exampleEn: "The doctor emphasized the need for adequate sleep.",
    exampleTr: "Doktor yeterli uykunun önemini vurguladı.",
    level: "B2",
    imageKeyword: "highlighter marker focus book"
  },
  {
    english: "fluctuate",
    turkish: "dalgalanmak, iniş çıkış göstermek",
    phonetic: "/ˈflʌk.tʃu.eɪt/",
    partOfSpeech: "verb",
    exampleEn: "Vegetable prices fluctuate depending on the season.",
    exampleTr: "Sebze fiyatları mevsime bağlı olarak dalgalanır.",
    level: "B2",
    imageKeyword: "ocean waves chart graph tide"
  },
  {
    english: "generate",
    turkish: "üretmek, oluşturmak",
    phonetic: "/ˈdʒen.ə.reɪt/",
    partOfSpeech: "verb",
    exampleEn: "Wind turbines generate clean electricity.",
    exampleTr: "Rüzgâr türbinleri temiz elektrik üretir.",
    level: "B2",
    imageKeyword: "wind turbine renewable energy green"
  },
  {
    english: "indispensable",
    turkish: "vazgeçilmez, elzem",
    phonetic: "/ˌɪn.dɪˈspen.sə.bəl/",
    partOfSpeech: "adjective",
    exampleEn: "A smartphone has become indispensable in modern daily life.",
    exampleTr: "Akıllı telefon modern günlük yaşamda vazgeçilmez hale geldi.",
    level: "B2",
    imageKeyword: "swiss knife tools indispensable"
  },
  {
    english: "justify",
    turkish: "haklı çıkarmak, gerekçelendirmek",
    phonetic: "/ˈdʒʌs.tɪ.faɪ/",
    partOfSpeech: "verb",
    exampleEn: "The results did not justify the high expense.",
    exampleTr: "Sonuçlar bu kadar yüksek masrafı haklı çıkarmadı.",
    level: "B2",
    imageKeyword: "scales justice balance law"
  },
  {
    english: "legitimate",
    turkish: "meşru, yasal, haklı",
    phonetic: "/ləˈdʒɪt.ə.mət/",
    partOfSpeech: "adjective",
    exampleEn: "Customers have a legitimate reason to complain about late delivery.",
    exampleTr: "Müşterilerin geç teslimat konusunda şikayet etmek için haklı bir sebebi var.",
    level: "B2",
    imageKeyword: "gavel courthouse legal document"
  },
  {
    english: "moderate",
    turkish: "ılımlı, ölçülü, orta düzeyde",
    phonetic: "/ˈmɒd.ər.ət/",
    partOfSpeech: "adjective",
    exampleEn: "Even moderate exercise can significantly improve mental health.",
    exampleTr: "Ilımlı bir egzersiz bile ruh sağlığını önemli ölçüde iyileştirebilir.",
    level: "B2",
    imageKeyword: "peaceful walk morning path park"
  },
  {
    english: "prosperous",
    turkish: "müreffeh, zengin, başarılı",
    phonetic: "/ˈprɒs.pər.əs/",
    partOfSpeech: "adjective",
    exampleEn: "The port city became prosperous through international trade.",
    exampleTr: "Liman kenti uluslararası ticaret yoluyla müreffeh hale geldi.",
    level: "B2",
    imageKeyword: "city skyline golden hour thriving"
  },
  {
    english: "reinforce",
    turkish: "güçlendirmek, pekiştirmek",
    phonetic: "/ˌriː.ɪnˈfɔːs/",
    partOfSpeech: "verb",
    exampleEn: "Daily flashcard review reinforces memory retention.",
    exampleTr: "Günlük kelime kartı tekrarı hafızada kalıcılığı pekiştirir.",
    level: "B2",
    imageKeyword: "bridge steel architecture strong"
  },
  {
    english: "spontaneous",
    turkish: "kendiliğinden olan, anlık, doğal",
    phonetic: "/spɒnˈteɪ.ni.əs/",
    partOfSpeech: "adjective",
    exampleEn: "We took a spontaneous road trip over the weekend.",
    exampleTr: "Hafta sonu anlık gelişen bir yolculuğa çıktık.",
    level: "B2",
    imageKeyword: "laughing friends campfire guitar"
  },
  {
    english: "undermine",
    turkish: "baltalamak, zayıflatmak",
    phonetic: "/ˌʌn.dəˈmaɪn/",
    partOfSpeech: "verb",
    exampleEn: "Lack of sleep will gradually undermine your immune system.",
    exampleTr: "Uykusuzluk bağışıklık sisteminizi zamanla zayıflatır.",
    level: "B2",
    imageKeyword: "cracked ice crumbling erosion"
  },

  // C1
  {
    english: "resilience",
    turkish: "direnç, zorlukları aşma gücü",
    phonetic: "/rɪˈzɪl.jəns/",
    partOfSpeech: "noun",
    exampleEn: "The plant showed great resilience against harsh weather.",
    exampleTr: "Bitki sert hava koşullarına karşı büyük bir direnç gösterdi.",
    level: "C1",
    imageKeyword: "nature plant sprout rock"
  },
  {
    english: "legacy",
    turkish: "miras, kalıt",
    phonetic: "/ˈleɡ.ə.si/",
    partOfSpeech: "noun",
    exampleEn: "The ancient philosopher left behind an inspiring legacy.",
    exampleTr: "Antik filozof geride ilham verici bir miras bıraktı.",
    level: "C1",
    imageKeyword: "ancient monument library heritage"
  },
  {
    english: "persevere",
    turkish: "azimle devam etmek, yılmamak",
    phonetic: "/ˌpɜː.sɪˈvɪər/",
    partOfSpeech: "verb",
    exampleEn: "If you persevere through the difficulties, you will succeed.",
    exampleTr: "Zorluklara karşı yılmadan devam ederseniz başarılı olursunuz.",
    level: "C1",
    imageKeyword: "running marathon runner silhouette"
  },
  {
    english: "serendipity",
    turkish: "tatlı tesadüf, şans eseri güzellik bulma",
    phonetic: "/ˌser.ənˈdɪp.ə.ti/",
    partOfSpeech: "noun",
    exampleEn: "Meeting my best friend at that train station was pure serendipity.",
    exampleTr: "En iyi arkadaşımla o tren istasyonunda karşılaşmam tam bir tatlı tesadüftü.",
    level: "C1",
    imageKeyword: "train station light golden hour"
  },
  {
    english: "zeal",
    turkish: "şevk, gayret, coşku",
    phonetic: "/ziːl/",
    partOfSpeech: "noun",
    exampleEn: "He approached his new coding project with great zeal.",
    exampleTr: "Yeni kodlama projesine büyük bir şevkle yaklaştı.",
    level: "C1",
    imageKeyword: "bonfire fire spark energy night"
  },
  {
    english: "ambiguous",
    turkish: "belirsiz, çok anlamlı, muğlak",
    phonetic: "/æmˈbɪɡ.ju.əs/",
    partOfSpeech: "adjective",
    exampleEn: "The contract contained ambiguous phrasing that caused disputes.",
    exampleTr: "Sözleşme anlaşmazlıklara yol açan muğlak ifadeler içeriyordu.",
    level: "C1",
    imageKeyword: "foggy road silhouette mystery"
  },
  {
    english: "benevolent",
    turkish: "hayırsever, yardımsever, müşfik",
    phonetic: "/bəˈnev.əl.ənt/",
    partOfSpeech: "adjective",
    exampleEn: "The benevolent donor funded scholarships for hundreds of students.",
    exampleTr: "Hayırsever bağışçı yüzlerce öğrenci için burs sağladı.",
    level: "C1",
    imageKeyword: "giving hand caring sunlight kindness"
  },
  {
    english: "candid",
    turkish: "içten, samimi, dobra",
    phonetic: "/ˈkæn.dɪd/",
    partOfSpeech: "adjective",
    exampleEn: "I appreciate your candid opinion on this critical issue.",
    exampleTr: "Bu kritik meseledeki samimi ve dobra fikrinizi takdir ediyorum.",
    level: "C1",
    imageKeyword: "candid smile portrait genuine"
  },
  {
    english: "ephemeral",
    turkish: "kısa ömürlü, gelip geçici, fani",
    phonetic: "/ɪˈfem.ər.əl/",
    partOfSpeech: "adjective",
    exampleEn: "The beauty of cherry blossoms is poetic yet ephemeral.",
    exampleTr: "Kiraz çiçeklerinin güzelliği şiirsel ama bir o kadar da gelip geçicidir.",
    level: "C1",
    imageKeyword: "cherry blossom petals falling wind"
  },
  {
    english: "lucid",
    turkish: "berrak, açık seçik, anlaşılır",
    phonetic: "/ˈluː.sɪd/",
    partOfSpeech: "adjective",
    exampleEn: "She gave a remarkably lucid explanation of the complex theorem.",
    exampleTr: "Karmaşık teoremin son derece berrak ve anlaşılır bir açıklamasını yaptı.",
    level: "C1",
    imageKeyword: "crystal clear water mountain stream"
  },
  {
    english: "meticulous",
    turkish: "titiz, kılı kırk yaran, özenli",
    phonetic: "/məˈtɪk.jə.ləs/",
    partOfSpeech: "adjective",
    exampleEn: "The craftsman showed meticulous attention to every tiny joint.",
    exampleTr: "Usta, her küçük ek yerine titiz bir özen gösterdi.",
    level: "C1",
    imageKeyword: "watchmaker artisan precision tools"
  },
  {
    english: "pragmatic",
    turkish: "faydacı, pratik, uygulamacı",
    phonetic: "/præɡˈmæt.ɪk/",
    partOfSpeech: "adjective",
    exampleEn: "We need a pragmatic solution rather than theoretical debates.",
    exampleTr: "Teorik tartışmalardan ziyade pratik bir çözüme ihtiyacımız var.",
    level: "C1",
    imageKeyword: "architect blueprint workspace practical"
  },
  {
    english: "scrutinize",
    turkish: "dikkatle incelemek, didik didik etmek",
    phonetic: "/ˈskruː.tɪ.naɪz/",
    partOfSpeech: "verb",
    exampleEn: "Inspectors thoroughly scrutinize all safety equipment.",
    exampleTr: "Müfettişler tüm güvenlik ekipmanlarını dikkatle inceler.",
    level: "C1",
    imageKeyword: "microscope laboratory science research"
  },
  {
    english: "tenacious",
    turkish: "inatçı, azimli, vazgeçmeyen",
    phonetic: "/təˈneɪ.ʃəs/",
    partOfSpeech: "adjective",
    exampleEn: "Her tenacious personality helped her climb to the very top.",
    exampleTr: "Azimli ve pes etmeyen kişiliği en tepeye tırmanmasına yardımcı oldu.",
    level: "C1",
    imageKeyword: "rock climbing overhang climber grip"
  },
  {
    english: "ubiquitous",
    turkish: "her yerde bulunan, yaygın",
    phonetic: "/juːˈbɪk.wɪ.təs/",
    partOfSpeech: "adjective",
    exampleEn: "Artificial intelligence is becoming ubiquitous across modern industries.",
    exampleTr: "Yapay zekâ modern sektörlerin tamamında her yerde bulunur hale geliyor.",
    level: "C1",
    imageKeyword: "network connections world digital nodes"
  }
];

fs.writeFileSync(path, JSON.stringify(words, null, 2), 'utf-8');
console.log(`Successfully generated ${words.length} Oxford words into ${path}`);
