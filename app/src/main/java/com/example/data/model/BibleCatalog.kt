package com.example.data.model

data class BibleBook(
    val order: Int,
    val code: String,
    val namePt: String,
    val nameOriginal: String,
    val translit: String,
    val testament: Testament,
    val section: CanonSection,
    val chapterCount: Int
)

object BibleCatalog {
    const val TOTAL_BOOKS = 152
    const val TOTAL_CHAPTERS = 2556
    const val CANONICAL_BOOKS = 66
    const val CANONICAL_CHAPTERS = 1189

    val books: List<BibleBook> = listOf(
        // Pentateuco (5)
        BibleBook(1, "GEN", "Gênesis", "בְּרֵאשִׁית", "Bereshit", Testament.OLD, CanonSection.PENTATEUCH, 50),
        BibleBook(2, "EXO", "Êxodo", "שְׁמוֹת", "Shemot", Testament.OLD, CanonSection.PENTATEUCH, 40),
        BibleBook(3, "LEV", "Levítico", "וַיִּקְרָא", "Vayiqra", Testament.OLD, CanonSection.PENTATEUCH, 27),
        BibleBook(4, "NUM", "Números", "בְּמִדְבַּר", "Bamidbar", Testament.OLD, CanonSection.PENTATEUCH, 36),
        BibleBook(5, "DEU", "Deuteronômio", "דְּבָרִים", "Devarim", Testament.OLD, CanonSection.PENTATEUCH, 34),

        // Livros Históricos (12)
        BibleBook(6, "JOS", "Josué", "יְהוֹשֻׁעַ", "Yehoshua", Testament.OLD, CanonSection.HISTORICAL_OT, 24),
        BibleBook(7, "JDG", "Juízes", "שׁוֹפְטִים", "Shoftim", Testament.OLD, CanonSection.HISTORICAL_OT, 21),
        BibleBook(8, "RUT", "Rute", "רוּת", "Rut", Testament.OLD, CanonSection.HISTORICAL_OT, 4),
        BibleBook(9, "1SA", "1 Samuel", "שְׁמוּאֵל א׳", "Shmuel Alef", Testament.OLD, CanonSection.HISTORICAL_OT, 31),
        BibleBook(10, "2SA", "2 Samuel", "שְׁמוּאֵל ב׳", "Shmuel Bet", Testament.OLD, CanonSection.HISTORICAL_OT, 24),
        BibleBook(11, "1KI", "1 Reis", "מְלָכִים א׳", "Melachim Alef", Testament.OLD, CanonSection.HISTORICAL_OT, 22),
        BibleBook(12, "2KI", "2 Reis", "מְלָכִים ב׳", "Melachim Bet", Testament.OLD, CanonSection.HISTORICAL_OT, 25),
        BibleBook(13, "1CH", "1 Crônicas", "דִּבְרֵי הַיָּמִים א׳", "Divrei Hayamim Alef", Testament.OLD, CanonSection.HISTORICAL_OT, 29),
        BibleBook(14, "2CH", "2 Crônicas", "דִּבְרֵי הַיָּמִים ב׳", "Divrei Hayamim Bet", Testament.OLD, CanonSection.HISTORICAL_OT, 36),
        BibleBook(15, "EZR", "Esdras", "עֶזְרָא", "Ezra", Testament.OLD, CanonSection.HISTORICAL_OT, 10),
        BibleBook(16, "NEH", "Neemias", "נְחֶמְיָה", "Nechemyah", Testament.OLD, CanonSection.HISTORICAL_OT, 13),
        BibleBook(17, "EST", "Ester", "אֶסְתֵּר", "Ester", Testament.OLD, CanonSection.HISTORICAL_OT, 10),

        // Poéticos e Sapienciais (5)
        BibleBook(18, "JOB", "Jó", "אִיּוֹב", "Iyov", Testament.OLD, CanonSection.POETRY, 42),
        BibleBook(19, "PSA", "Salmos", "תְּהִלִּים", "Tehillim", Testament.OLD, CanonSection.POETRY, 150),
        BibleBook(20, "PRO", "Provérbios", "מִשְׁלֵי", "Mishlei", Testament.OLD, CanonSection.POETRY, 31),
        BibleBook(21, "ECC", "Eclesiastes", "קֹהֶלֶת", "Qohelet", Testament.OLD, CanonSection.POETRY, 12),
        BibleBook(22, "SNG", "Cantares", "שִׁיר הַשִּׁירִים", "Shir Hashirim", Testament.OLD, CanonSection.POETRY, 8),

        // Profetas Maiores (5)
        BibleBook(23, "ISA", "Isaías", "יְשַׁעְיָהוּ", "Yeshayahu", Testament.OLD, CanonSection.MAJOR_PROPHETS, 66),
        BibleBook(24, "JER", "Jeremias", "יִרְמְיָהוּ", "Yirmeyahu", Testament.OLD, CanonSection.MAJOR_PROPHETS, 52),
        BibleBook(25, "LAM", "Lamentações", "אֵיכָה", "Eichah", Testament.OLD, CanonSection.MAJOR_PROPHETS, 5),
        BibleBook(26, "EZK", "Ezequiel", "יְחֶזְקֵאל", "Yechezkel", Testament.OLD, CanonSection.MAJOR_PROPHETS, 48),
        BibleBook(27, "DAN", "Daniel", "דָּנִיֵּאל", "Daniyel", Testament.OLD, CanonSection.MAJOR_PROPHETS, 12),

        // Profetas Menores (12)
        BibleBook(28, "HOS", "Oséias", "הוֹשֵׁעַ", "Hoshea", Testament.OLD, CanonSection.MINOR_PROPHETS, 14),
        BibleBook(29, "JOL", "Joel", "יוֹאֵל", "Yoel", Testament.OLD, CanonSection.MINOR_PROPHETS, 3),
        BibleBook(30, "AMO", "Amós", "עָמוֹס", "Amos", Testament.OLD, CanonSection.MINOR_PROPHETS, 9),
        BibleBook(31, "OBA", "Obadias", "עֹבַדְיָה", "Ovadyah", Testament.OLD, CanonSection.MINOR_PROPHETS, 1),
        BibleBook(32, "JON", "Jonas", "יוֹנָה", "Yonah", Testament.OLD, CanonSection.MINOR_PROPHETS, 4),
        BibleBook(33, "MIC", "Miquéias", "מִיכָה", "Michah", Testament.OLD, CanonSection.MINOR_PROPHETS, 7),
        BibleBook(34, "NAM", "Naum", "נַחוּם", "Nachum", Testament.OLD, CanonSection.MINOR_PROPHETS, 3),
        BibleBook(35, "HAB", "Habacuque", "חֲבַקּוּק", "Chavaquq", Testament.OLD, CanonSection.MINOR_PROPHETS, 3),
        BibleBook(36, "ZEP", "Sofonias", "צְפַנְיָה", "Tsefanyah", Testament.OLD, CanonSection.MINOR_PROPHETS, 3),
        BibleBook(37, "HAG", "Ageu", "חַגַּי", "Chagai", Testament.OLD, CanonSection.MINOR_PROPHETS, 2),
        BibleBook(38, "ZEC", "Zacarias", "זְכַרְיָה", "Zecharyah", Testament.OLD, CanonSection.MINOR_PROPHETS, 14),
        BibleBook(39, "MAL", "Malaquias", "מַלְאָכִי", "Mal'achi", Testament.OLD, CanonSection.MINOR_PROPHETS, 4),

        // Evangelhos (4)
        BibleBook(40, "MAT", "Mateus", "Κατὰ Ματθαῖον", "Kata Matthaion", Testament.NEW, CanonSection.GOSPELS, 28),
        BibleBook(41, "MRK", "Marcos", "Κατὰ Μᾶρκον", "Kata Markon", Testament.NEW, CanonSection.GOSPELS, 16),
        BibleBook(42, "LUK", "Lucas", "Κατὰ Λουκᾶν", "Kata Loukan", Testament.NEW, CanonSection.GOSPELS, 24),
        BibleBook(43, "JHN", "João", "Κατὰ Ἰωάννην", "Kata Iōannēn", Testament.NEW, CanonSection.GOSPELS, 21),

        // Atos (1)
        BibleBook(44, "ACT", "Atos", "Πράξεις Ἀποστόλων", "Praxeis Apostolōn", Testament.NEW, CanonSection.ACTS, 28),

        // Epístolas Paulinas (13)
        BibleBook(45, "ROM", "Romanos", "Πρὸς Ῥωμαίους", "Pros Rhōmaious", Testament.NEW, CanonSection.PAULINE_EPISTLES, 16),
        BibleBook(46, "1CO", "1 Coríntios", "Πρὸς Κορινθίους Αʹ", "Pros Korinthious A", Testament.NEW, CanonSection.PAULINE_EPISTLES, 16),
        BibleBook(47, "2CO", "2 Coríntios", "Πρὸς Κορινθίους Βʹ", "Pros Korinthious B", Testament.NEW, CanonSection.PAULINE_EPISTLES, 13),
        BibleBook(48, "GAL", "Gálatas", "Πρὸς Γαλάτας", "Pros Galatas", Testament.NEW, CanonSection.PAULINE_EPISTLES, 6),
        BibleBook(49, "EPH", "Efésios", "Πρὸς Ἐφεσίους", "Pros Ephesious", Testament.NEW, CanonSection.PAULINE_EPISTLES, 6),
        BibleBook(50, "PHP", "Filipenses", "Πρὸς Φιλιππησίους", "Pros Philippēsious", Testament.NEW, CanonSection.PAULINE_EPISTLES, 4),
        BibleBook(51, "COL", "Colossenses", "Πρὸς Κολοσσαεῖς", "Pros Kolossaeis", Testament.NEW, CanonSection.PAULINE_EPISTLES, 4),
        BibleBook(52, "1TH", "1 Tessalonicenses", "Πρὸς Θεσσαλονικεῖς Αʹ", "Pros Thessalonikeis A", Testament.NEW, CanonSection.PAULINE_EPISTLES, 5),
        BibleBook(53, "2TH", "2 Tessalonicenses", "Πρὸς Θεσσαλονικεῖς Βʹ", "Pros Thessalonikeis B", Testament.NEW, CanonSection.PAULINE_EPISTLES, 3),
        BibleBook(54, "1TI", "1 Timóteo", "Πρὸς Τιμόθεον Αʹ", "Pros Timotheon A", Testament.NEW, CanonSection.PAULINE_EPISTLES, 6),
        BibleBook(55, "2TI", "2 Timóteo", "Πρὸς Τιμόθεον Βʹ", "Pros Timotheon B", Testament.NEW, CanonSection.PAULINE_EPISTLES, 4),
        BibleBook(56, "TIT", "Tito", "Πρὸς Τίτον", "Pros Titon", Testament.NEW, CanonSection.PAULINE_EPISTLES, 3),
        BibleBook(57, "PHM", "Filemom", "Πρὸς Φιλήμονα", "Pros Philēmona", Testament.NEW, CanonSection.PAULINE_EPISTLES, 1),

        // Epístolas Gerais (8)
        BibleBook(58, "HEB", "Hebreus", "Πρὸς Ἑβραίους", "Pros Hebraious", Testament.NEW, CanonSection.GENERAL_EPISTLES, 13),
        BibleBook(59, "JAS", "Tiago", "Ἰακώβου", "Iakōbou", Testament.NEW, CanonSection.GENERAL_EPISTLES, 5),
        BibleBook(60, "1PE", "1 Pedro", "Πέτρου Αʹ", "Petrou A", Testament.NEW, CanonSection.GENERAL_EPISTLES, 5),
        BibleBook(61, "2PE", "2 Pedro", "Πέτρου Βʹ", "Petrou B", Testament.NEW, CanonSection.GENERAL_EPISTLES, 3),
        BibleBook(62, "1JN", "1 João", "Ἰωάννου Αʹ", "Iōannou A", Testament.NEW, CanonSection.GENERAL_EPISTLES, 5),
        BibleBook(63, "2JN", "2 João", "Ἰωάννου Βʹ", "Iōannou B", Testament.NEW, CanonSection.GENERAL_EPISTLES, 1),
        BibleBook(64, "3JN", "3 João", "Ἰωάννου Γʹ", "Iōannou G", Testament.NEW, CanonSection.GENERAL_EPISTLES, 1),
        BibleBook(65, "JUD", "Judas", "Ἰούδα", "Iouda", Testament.NEW, CanonSection.GENERAL_EPISTLES, 1),

        // Profético (1)
        BibleBook(66, "REV", "Apocalipse", "Ἀποκάλυψις Ἰωάννου", "Apokalypsis Iōannou", Testament.NEW, CanonSection.APOCALYPSE, 22),

        // Deuterocanônicos (11) — PT-BR Pe. Matos Soares (CC0) + Grego Swete 1930
        BibleBook(67, "TOB", "Tobias", "Τωβίτ", "Tōbit", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 14),
        BibleBook(68, "JDT", "Judite", "Ἰουδίθ", "Ioudith", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 16),
        BibleBook(69, "WIS", "Sabedoria", "Σοφία Σαλωμῶνος", "Sophia Salōmōnos", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 19),
        BibleBook(70, "SIR", "Eclesiástico", "Σοφία Σιράχ", "Sophia Sirach", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 51),
        BibleBook(71, "BAR", "Baruc", "Βαρούχ", "Barouch", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 5),
        BibleBook(72, "LJE", "Carta de Jeremias", "Ἐπιστολὴ Ἰερεμίου", "Epistolē Ieremiou", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 1),
        BibleBook(73, "1MA", "1 Macabeus", "Μακκαβαίων Αʹ", "Makkabaiōn A", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 16),
        BibleBook(74, "2MA", "2 Macabeus", "Μακκαβαίων Βʹ", "Makkabaiōn B", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 15),
        BibleBook(75, "SUS", "Susana", "Σουσάννα", "Sousanna", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 1),
        BibleBook(76, "BEL", "Bel e o Dragão", "Βὴλ καὶ Δράκων", "Bēl kai Drakōn", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 1),
        BibleBook(77, "EZG", "Adições a Ester", "Προσθῆκαι Ἐσθήρ", "Prosthēkai Esthēr", Testament.APOCRYPHA, CanonSection.DEUTEROCANONICAL, 6),

        // Apócrifos e Septuaginta (10) — Grego Swete 1930 + EN WEB/LXXE (Domínio Público)
        BibleBook(78, "1ES", "1 Esdras", "Ἔσδρας Αʹ", "Esdras A", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 9),
        BibleBook(79, "2ES", "2 Esdras (4 Esdras)", "Ἔσδρας Βʹ", "Esdras B", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 16),
        BibleBook(80, "3MA", "3 Macabeus", "Μακκαβαίων Γʹ", "Makkabaiōn G", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 7),
        BibleBook(81, "4MA", "4 Macabeus", "Μακκαβαίων Δʹ", "Makkabaiōn D", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 18),
        BibleBook(82, "S3Y", "Cântico dos 3 Jovens", "Προσευχὴ Ἀζαρίου", "Proseuchē Azariou", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 1),
        BibleBook(83, "MAN", "Oração de Manassés", "Προσευχὴ Μανασσῆ", "Proseuchē Manassē", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 1),
        BibleBook(84, "PS2", "Salmo 151", "Ψαλμὸς ΡΝΑʹ", "Psalmos 151", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 1),
        BibleBook(85, "PSS", "Salmos de Salomão", "Ψαλμοὶ Σολομῶντος", "Psalmoi Solomōntos", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 18),
        BibleBook(86, "ODE", "Odes (Septuaginta)", "Ὠδαί", "Ōdai", Testament.APOCRYPHA, CanonSection.APOCRYPHA_SEPTUAGINT, 14),

        // Pseudoepígrafos e Qumran (30)
        BibleBook(87, "1EN", "1 Enoque (Completo)", "Ἐνὼχ Αʹ", "Henoch Ethiopic", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 107),
        BibleBook(88, "2EN", "2 Enoque (Segredos)", "Βίβλος Ἐνὼχ Βʹ", "Henoch Slavonic", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 68),
        BibleBook(89, "JUB", "Livro dos Jubileus", "መጽሐፈ ኩፋሌ", "Kufale", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 50),
        BibleBook(90, "JASR", "Livro de Jasar", "סֵפֶר הַיָּשָׁר", "Sefer haYashar", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 91),
        BibleBook(91, "GNT", "Livro dos Gigantes", "ספר ענקיא", "Sefer Anaqia", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 1),
        BibleBook(92, "1AE", "1 Adão e Eva", "ገድለ አዳም", "Gadla Adam I", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 79),
        BibleBook(93, "2AE", "2 Adão e Eva", "ገድለ አዳም Βʹ", "Gadla Adam II", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 22),
        BibleBook(94, "2BA", "2 Baruque (Siríaco)", "Ἀποκάλυψις Βαρούχ", "Barouch Syriac", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 87),
        BibleBook(95, "3BA", "3 Baruque (Grego)", "Βαρούχ Γʹ", "Barouch Greek", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 17),
        BibleBook(96, "4BA", "4 Baruque (Jeremias)", "Παραλειπόμενα Ἰερεμίου", "Paraleipomena", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 9),
        BibleBook(97, "AAB", "Apocalipse de Abraão", "Ἀποκάλυψις Ἀβραάμ", "Apokal. Abraam", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 32),
        BibleBook(98, "AEL", "Apocalipse de Elias", "Ἀποκάλυψις Ἠλία", "Apokal. Elia", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 5),
        BibleBook(99, "ASE", "Apocalipse de Sedraque", "Ἀποκάλυψις Σεδράχ", "Apokal. Sedrach", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 1),
        BibleBook(100, "AJO", "Apócrifo de Josué", "Qumran 4Q378–379", "4QApocrJosh", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 23),
        BibleBook(101, "AIS", "Ascensão de Isaías", "Ἀνάβασις Ἠσαΐου", "Anabasis Esaiou", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 11),
        BibleBook(102, "AMO2", "Assunção de Moisés", "Ἀνάληψις Μωυσέως", "Analepsis Moyseos", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 12),
        BibleBook(103, "BAL", "Inscrição de Balaão", "Deir Alla", "Deir Alla", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 2),
        BibleBook(104, "NAT", "Livro do Profeta Natã", "דִּבְרֵי נָתָן", "Divrei Natan", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 3),
        BibleBook(105, "5PD", "Cinco Salmos de Davi", "Ψαλμοὶ Δαυίδ", "5 Syriac Psalms", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 5),
        BibleBook(106, "GAD", "Gade, o Vidente", "חֹזֵה גָּד", "Chozeh Gad", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 15),
        BibleBook(107, "GAP", "Apócrifo de Gênesis", "Qumran 1QapGen", "1QapGen", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 1),
        BibleBook(108, "REC", "História dos Recabitas", "Ἱστορία Ῥηχαβιτῶν", "Rechabitai", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 22),
        BibleBook(109, "JNJ", "Janes e Jambres", "Ἰαννῆς καὶ Ἰαμβρῆς", "Iannes & Iambres", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 1),
        BibleBook(110, "JNA", "José e Asenat", "Ἰωσὴφ καὶ Ἀσενέθ", "Ioseph & Aseneth", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 29),
        BibleBook(111, "LOJ", "Escada de Jacó", "Κλίμαξ Ἰακώβ", "Klimax Iakob", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 8),
        BibleBook(112, "LVP", "Vidas dos Profetas", "Βίοι Προφητῶν", "Bioi Propheton", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 23),
        BibleBook(113, "ODS", "Odes de Salomão", "Ὠδαὶ Σολομῶντος", "Odai Solomontos", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 41),
        BibleBook(114, "SSS", "Cânticos do Sábado", "Qumran 4Q400–407", "Shirot Olat haShabbat", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 20),
        BibleBook(115, "VAM", "Visões de Anrão", "Qumran 4Q543–549", "4QAmram", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 1),
        BibleBook(116, "AHI", "Sabedoria de Aicar", "Αχίκαρ", "Achikar", Testament.APOCRYPHA, CanonSection.PSEUDEPIGRAPHA, 7),

        // Testamentos dos Patriarcas (18)
        BibleBook(117, "TAB", "Testamento de Abraão", "Διαθήκη Ἀβραάμ", "Diatheke Abraam", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 20),
        BibleBook(118, "TIS", "Testamento de Isaque", "Διαθήκη Ἰσαάκ", "Diatheke Isaak", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 13),
        BibleBook(119, "TJC", "Testamento de Jacó", "Διαθήκη Ἰακώβ", "Diatheke Iakob", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 13),
        BibleBook(120, "TJB", "Testamento de Jó", "Διαθήκη Ἰώβ", "Diatheke Iob", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 12),
        BibleBook(121, "TSL", "Testamento de Salomão", "Διαθήκη Σολομῶντος", "Diatheke Solomontos", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 1),
        BibleBook(122, "TKH", "Testamento de Coate", "Qumran 4Q542", "4QTQahat", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(123, "TRE", "Testamento de Rúben", "Διαθήκη Ῥουβήν", "Diatheke Rouben", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(124, "TSI", "Testamento de Simeão", "Διαθήκη Συμεών", "Diatheke Symeon", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 3),
        BibleBook(125, "TLE", "Testamento de Levi", "Διαθήκη Λευί", "Diatheke Leui", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 5),
        BibleBook(126, "TJD", "Testamento de Judá", "Διαθήκη Ἰούδα", "Diatheke Iouda", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 4),
        BibleBook(127, "TIN", "Testamento de Issacar", "Διαθήκη Ἰσσάχαρ", "Diatheke Issachar", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(128, "TZB", "Testamento de Zebulom", "Διαθήκη Ζαβουλών", "Diatheke Zaboulon", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(129, "TDN", "Testamento de Dã", "Διαθήκη Δάν", "Diatheke Dan", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(130, "TNP", "Testamento de Naftali", "Διαθήκη Νεφθαλίμ", "Diatheke Nephthalim", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(131, "TGD", "Testamento de Gade", "Διαθήκη Γάδ", "Diatheke Gad", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(132, "TAS", "Testamento de Aser", "Διαθήκη Ἀσήρ", "Diatheke Aser", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 1),
        BibleBook(133, "TJS", "Testamento de José", "Διαθήκη Ἰωσήφ", "Diatheke Ioseph", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),
        BibleBook(134, "TBN", "Testamento de Benjamim", "Διαθήκη Βενιαμίν", "Diatheke Beniamin", Testament.APOCRYPHA, CanonSection.TESTAMENTS, 2),

        // Apócrifos do NT e Pais Apostólicos (18)
        BibleBook(135, "GNI", "Evangelho de Nicodemos", "Εὐαγγέλιον Νικοδήμου", "Acta Pilati", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 23),
        BibleBook(136, "APE", "Apocalipse de Pedro", "Ἀποκάλυψις Πέτρου", "Apokal. Petrou", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 17),
        BibleBook(137, "EBA", "Epístola de Barnabé", "Ἐπιστολὴ Βαρνάβα", "Epistole Barnaba", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 21),
        BibleBook(138, "1HE", "Pastor de Hermas: Visões", "Ποιμὴν Ἑρμᾶ Αʹ", "Hermas Vis.", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 4),
        BibleBook(139, "2HE", "Pastor de Hermas: Mand.", "Ποιμὴν Ἑρμᾶ Βʹ", "Hermas Mand.", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 12),
        BibleBook(140, "3HE", "Pastor de Hermas: Parábolas", "Ποιμὴν Ἑρμᾶ Γʹ", "Hermas Sim.", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 9),
        BibleBook(141, "GTH", "Evangelho de Tomé", "Εὐαγγέλιον κατὰ Θωμᾶν", "Nag Hammadi II,2", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 1),
        BibleBook(142, "IGJ", "Protoevangelho de Tiago", "Πρωτευαγγέλιον Ἰακώβου", "Protevangelion", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 21),
        BibleBook(143, "IGT", "Infância de Tomé", "Παιδικὰ τοῦ Κυρίου", "Infancy Thomas", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 12),
        BibleBook(144, "GPE", "Evangelho de Pedro", "Εὐαγγέλιον κατὰ Πέτρον", "Akhmim Frag.", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 4),
        BibleBook(145, "GMA", "Evangelho de Maria", "Εὐαγγέλιον κατὰ Μαριάμ", "BG 8502", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 5),
        BibleBook(146, "GPH", "Evangelho de Filipe", "Εὐαγγέλιον κατὰ Φίλιππον", "Nag Hammadi II,3", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 13),
        BibleBook(147, "GTR", "Evangelho da Verdade", "Εὐαγγέλιον τῆς Ἀληθείας", "Nag Hammadi I,3", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 8),
        BibleBook(148, "SBJ", "Livro Secreto de Tiago", "Ἀπόκρυφον Ἰακώβου", "Nag Hammadi I,2", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 7),
        BibleBook(149, "GJU", "Evangelho de Judas", "Εὐαγγέλιον Ἰούδα", "Codex Tchacos", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 9),
        BibleBook(150, "DID", "Didaquê", "Διδαχὴ τῶν δώδεκα", "Didache (ANF07)", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 16),
        BibleBook(151, "1CL", "1 Clemente", "Κλήμεντος πρὸς Κορινθίους Αʹ", "1 Clement (ANF01)", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 59),
        BibleBook(152, "IGN", "Inácio aos Esmirnenses", "Πρὸς Σμυρναίους", "Ignatius (ANF01)", Testament.APOCRYPHA, CanonSection.NT_APOCRYPHA_FATHERS, 13)
    )

    private val byOrder: Map<Int, BibleBook> = books.associateBy { it.order }

    val otBooksCount: Int = books.count { it.testament == Testament.OLD }
    val ntBooksCount: Int = books.count { it.testament == Testament.NEW }
    val apocryphaBooksCount: Int = books.count { it.testament == Testament.APOCRYPHA }
    val otChaptersCount: Int = books.filter { it.testament == Testament.OLD }.sumOf { it.chapterCount }
    val ntChaptersCount: Int = books.filter { it.testament == Testament.NEW }.sumOf { it.chapterCount }
    val apocryphaChaptersCount: Int = books.filter { it.testament == Testament.APOCRYPHA }.sumOf { it.chapterCount }

    fun getBook(order: Int): BibleBook? = byOrder[order]

    fun chapterId(bookOrder: Int, chapter: Int): String = "ch_${bookOrder}_${chapter}"

    fun parseChapterId(id: String): Pair<Int, Int>? {
        if (!id.startsWith("ch_")) return null
        val parts = id.split("_")
        if (parts.size != 3) return null
        val b = parts[1].toIntOrNull() ?: return null
        val c = parts[2].toIntOrNull() ?: return null
        return if (byOrder.containsKey(b) && c in 1..(byOrder[b]?.chapterCount ?: 0)) b to c else null
    }

    fun adjacentChapter(bookOrder: Int, chapter: Int): Pair<Pair<Int, Int>?, Pair<Int, Int>?> {
        val book = byOrder[bookOrder] ?: return null to null
        val prev = when {
            chapter > 1 -> bookOrder to (chapter - 1)
            bookOrder > 1 -> {
                val prevBook = byOrder[bookOrder - 1]
                if (prevBook != null) prevBook.order to prevBook.chapterCount else null
            }
            else -> null
        }
        val next = when {
            chapter < book.chapterCount -> bookOrder to (chapter + 1)
            bookOrder < TOTAL_BOOKS -> (bookOrder + 1) to 1
            else -> null
        }
        return prev to next
    }
}
