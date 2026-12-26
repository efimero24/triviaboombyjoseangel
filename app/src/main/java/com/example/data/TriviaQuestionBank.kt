package com.example.data

import android.content.Context
import com.example.model.TriviaCategory
import com.example.model.TriviaQuestion
import kotlin.random.Random

object TriviaQuestionBank {
    private const val PREFS_NAME = "triviaboom_question_history"
    private var appPrefs: android.content.SharedPreferences? = null

    private val sessionRecentByCat = mutableMapOf<String, MutableList<String>>()
    private val lastFirstByCat = mutableMapOf<String, String>()
    private val lastEndByCat = mutableMapOf<String, String>()
    private val rng = Random(System.nanoTime())

    fun initHistory(context: Context) {
        if (appPrefs == null) {
            appPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    val allQuestions: List<TriviaQuestion> = listOf(
        // ==================== MÚSICA (36) — Incluye Cher, Madonna y canciones de Michael Jackson ====================
        TriviaQuestion(
            id = "mus_01",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué banda británica grabó el icónico álbum 'Abbey Road' en 1969?",
            options = listOf("The Rolling Stones", "The Beatles", "Pink Floyd", "Queen"),
            correctIndex = 1,
            fact = "La foto del paso peatonal de Abbey Road se tomó en solo 10 minutos.",
            badgeEmoji = "🎸"
        ),
        TriviaQuestion(
            id = "mus_02",
            category = TriviaCategory.MUSICA,
            prompt = "¿Quién es conocida mundialmente como la 'Reina del Pop'?",
            options = listOf("Britney Spears", "Lady Gaga", "Madonna", "Whitney Houston"),
            correctIndex = 2,
            fact = "Madonna ha vendido más de 300 millones de discos en todo el mundo.",
            badgeEmoji = "👑"
        ),
        TriviaQuestion(
            id = "mus_03",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué instrumento tiene 88 teclas entre blancas y negras?",
            options = listOf("Acordeón", "Órgano de mano", "Piano", "Clave"),
            correctIndex = 2,
            fact = "El piano moderno alcanzó las 88 teclas a finales del siglo XIX.",
            badgeEmoji = "🎹"
        ),
        TriviaQuestion(
            id = "mus_04",
            category = TriviaCategory.MUSICA,
            prompt = "¿De qué país es originaria la legendaria cantante Celia Cruz?",
            options = listOf("Puerto Rico", "Cuba", "Colombia", "República Dominicana"),
            correctIndex = 1,
            fact = "Su famoso grito '¡Azúcar!' nació como una broma en un restaurante de Miami.",
            badgeEmoji = "💃"
        ),
        TriviaQuestion(
            id = "mus_05",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué canción de Queen incluye la frase 'Galileo, Figaro, Magnifico'?",
            options = listOf("Don't Stop Me Now", "Bohemian Rhapsody", "Radio Ga Ga", "We Are the Champions"),
            correctIndex = 1,
            fact = "Bohemian Rhapsody dura casi 6 minutos y no tiene un estribillo tradicional.",
            badgeEmoji = "👑"
        ),
        TriviaQuestion(
            id = "mus_06",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué artista pop popularizó el paso de baile 'Moonwalk'?",
            options = listOf("Prince", "Michael Jackson", "Bruno Mars", "Usher"),
            correctIndex = 1,
            fact = "Michael Jackson lo mostró en televisión en 1983 cantando 'Billie Jean'.",
            badgeEmoji = "🕺"
        ),
        TriviaQuestion(
            id = "mus_07",
            category = TriviaCategory.MUSICA,
            prompt = "¿Cuántas cuerdas tiene una guitarra acústica clásica estándar?",
            options = listOf("4", "5", "6", "8"),
            correctIndex = 2,
            fact = "Tradicionalmente se afinan en Mi, La, Re, Sol, Si y Mi.",
            badgeEmoji = "🎶"
        ),
        TriviaQuestion(
            id = "mus_08",
            category = TriviaCategory.MUSICA,
            prompt = "¿De qué ciudad argentina surgió la icónica banda Soda Stereo?",
            options = listOf("Córdoba", "Rosario", "Buenos Aires", "Mendoza"),
            correctIndex = 2,
            fact = "Gustavo Cerati, Zeta Bosio y Charly Alberti formaron el trío en 1982.",
            badgeEmoji = "⚡"
        ),
        TriviaQuestion(
            id = "mus_09",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué compositor sordo escribió la famosa Novena Sinfonía?",
            options = listOf("Mozart", "Bach", "Beethoven", "Vivaldi"),
            correctIndex = 2,
            fact = "Beethoven ya estaba completamente sordo cuando estrenó la Novena en 1824.",
            badgeEmoji = "🎼"
        ),
        TriviaQuestion(
            id = "mus_10",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué cantante colombiana interpretó 'Waka Waka' en el Mundial de 2010?",
            options = listOf("Karol G", "Shakira", "Fanny Lu", "Greeicy"),
            correctIndex = 1,
            fact = "El tema está inspirado en una canción militar camerunesa de 1986.",
            badgeEmoji = "⚽"
        ),
        TriviaQuestion(
            id = "mus_11",
            category = TriviaCategory.MUSICA,
            prompt = "¿Cuál de estos géneros nació en Jamaica?",
            options = listOf("Samba", "Reggae", "Flamenco", "Jazz"),
            correctIndex = 1,
            fact = "Bob Marley llevó el reggae desde Kingston a todos los continentes.",
            badgeEmoji = "🎧"
        ),
        TriviaQuestion(
            id = "mus_12",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué grupo sueco triunfó en los 70 con 'Dancing Queen'?",
            options = listOf("Roxette", "ABBA", "Ace of Base", "Europe"),
            correctIndex = 1,
            fact = "El nombre ABBA forma las iniciales de sus cuatro integrantes.",
            badgeEmoji = "🪩"
        ),
        TriviaQuestion(
            id = "mus_13",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué éxito de Luis Fonsi y Daddy Yankee batió récords en YouTube?",
            options = listOf("Gasolina", "Despacito", "Danza Kuduro", "Bailando"),
            correctIndex = 1,
            fact = "Fue el primer video en la historia de YouTube en superar 7 mil millones de vistas.",
            badgeEmoji = "🔥"
        ),
        TriviaQuestion(
            id = "mus_14",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué banda lideró el cantante mexicano Saúl Hernández en los 90?",
            options = listOf("Maná", "Café Tacvba", "Caifanes", "Molotov"),
            correctIndex = 2,
            fact = "Caifanes es uno de los pilares del rock en español junto a 'Afuera' y 'La Negra Tomasa'.",
            badgeEmoji = "🤘"
        ),
        TriviaQuestion(
            id = "mus_15",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué instrumento toca principalmente el personaje de jazz Louis Armstrong?",
            options = listOf("Saxofón", "Trompeta", "Clarinete", "Trombón"),
            correctIndex = 1,
            fact = "Además de virtuoso trompetista, su voz ronca hizo inmortal 'What a Wonderful World'.",
            badgeEmoji = "🎺"
        ),
        TriviaQuestion(
            id = "mus_16",
            category = TriviaCategory.MUSICA,
            prompt = "¿Cuál es el famoso álbum de Pink Floyd con un prisma en la portada?",
            options = listOf("The Wall", "Animals", "The Dark Side of the Moon", "Wish You Were Here"),
            correctIndex = 2,
            fact = "Permaneció en la lista Billboard 200 durante más de 900 semanas.",
            badgeEmoji = "🌈"
        ),
        // --- CHER ---
        TriviaQuestion(
            id = "mus_17",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué icónica canción de Cher lanzada en 1998 popularizó el uso creativo del Auto-Tune?",
            options = listOf("Strong Enough", "Believe", "Gypsys, Tramps & Thieves", "Shoop Shoop Song"),
            correctIndex = 1,
            fact = "'Believe' le dio a Cher el número 1 en más de 20 países y un premio Grammy.",
            badgeEmoji = "💎"
        ),
        TriviaQuestion(
            id = "mus_18",
            category = TriviaCategory.MUSICA,
            prompt = "¿Cómo se llamaba el famoso dúo musical que Cher formó con su primer esposo en los años 60?",
            options = listOf("Cher & Bobby", "Sonny & Cher", "Ike & Cher", "The Cher Show"),
            correctIndex = 1,
            fact = "Sonny & Cher alcanzaron la cima de las listas en 1965 con 'I Got You Babe'.",
            badgeEmoji = "🎙️"
        ),
        TriviaQuestion(
            id = "mus_19",
            category = TriviaCategory.MUSICA,
            prompt = "¿En qué escenario fue filmado el legendario video musical de Cher 'If I Could Turn Back Time'?",
            options = listOf("Un estadio de rock", "El acorazado USS Missouri", "La Torre Eiffel", "El desierto de Mojave"),
            correctIndex = 1,
            fact = "El video se grabó en 1989 frente a cientos de marineros en el USS Missouri.",
            badgeEmoji = "⚓"
        ),
        TriviaQuestion(
            id = "mus_20",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué gran éxito de Sonny & Cher se convirtió en un himno eterno del pop romántico?",
            options = listOf("I Got You Babe", "Dancing in the Street", "Dream Lover", "Be My Baby"),
            correctIndex = 0,
            fact = "La canción también es inolvidable por sonar cada mañana en la película 'El día de la marmota'.",
            badgeEmoji = "💞"
        ),
        TriviaQuestion(
            id = "mus_21",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué película protagonizada por Cher en 1987 le hizo ganar el premio Óscar a Mejor Actriz?",
            options = listOf("Burlesque", "Hechizo de luna (Moonstruck)", "Las brujas de Eastwick", "Máscara"),
            correctIndex = 1,
            fact = "Cher es una de las pocas artistas con un Óscar, un Grammy, un Emmy y un Globo de Oro.",
            badgeEmoji = "🏆"
        ),
        TriviaQuestion(
            id = "mus_22",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué grupo musical inspiró el álbum tributo 'Dancing Queen' lanzado por Cher en 2018?",
            options = listOf("Bee Gees", "Fleetwood Mac", "ABBA", "Blondie"),
            correctIndex = 2,
            fact = "Cher grabó el disco tras participar en la película musical 'Mamma Mia! Here We Go Again'.",
            badgeEmoji = "🪩"
        ),
        // --- MADONNA ---
        TriviaQuestion(
            id = "mus_23",
            category = TriviaCategory.MUSICA,
            prompt = "¿En qué icónico éxito de 1990 Madonna canta los nombres de estrellas del cine clásico y dice 'Strike a pose'?",
            options = listOf("Express Yourself", "Vogue", "Music", "Frozen"),
            correctIndex = 1,
            fact = "'Vogue' llevó el baile de la cultura ballroom neoyorquina a las pistas de todo el mundo.",
            badgeEmoji = "💃"
        ),
        TriviaQuestion(
            id = "mus_24",
            category = TriviaCategory.MUSICA,
            prompt = "¿Cuál fue el álbum de 1984 que catapultó a Madonna al estrellato mundial con el tema titular homónimo?",
            options = listOf("True Blue", "Like a Virgin", "Ray of Light", "Confessions"),
            correctIndex = 1,
            fact = "'Like a Virgin' fue su primer número 1 en el Billboard Hot 100 durante 6 semanas seguidas.",
            badgeEmoji = "👰"
        ),
        TriviaQuestion(
            id = "mus_25",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué video de Madonna rinde homenaje al icónico vestido rosa con guantes largos de Marilyn Monroe?",
            options = listOf("Material Girl", "Papa Don't Preach", "Open Your Heart", "Borderline"),
            correctIndex = 0,
            fact = "La coreografía está inspirada en 'Diamonds Are a Girl's Best Friend'.",
            badgeEmoji = "💗"
        ),
        TriviaQuestion(
            id = "mus_26",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué canción de 1987 de Madonna menciona 'San Pedro' y tiene una fuerte influencia latina?",
            options = listOf("Holiday", "La Isla Bonita", "Cherish", "Into the Groove"),
            correctIndex = 1,
            fact = "Es uno de los sencillos más populares y cantados de toda la carrera de Madonna.",
            badgeEmoji = "🌴"
        ),
        TriviaQuestion(
            id = "mus_27",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué famoso sample de ABBA utiliza Madonna al inicio de su éxito disco 'Hung Up' (2005)?",
            options = listOf("Mamma Mia", "Gimme! Gimme! Gimme!", "Fernando", "Waterloo"),
            correctIndex = 1,
            fact = "Madonna escribió una carta personal a los creadores de ABBA para obtener el permiso.",
            badgeEmoji = "✨"
        ),
        TriviaQuestion(
            id = "mus_28",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué coro gospel acompaña a Madonna en su emblemático sencillo de 1989 'Like a Prayer'?",
            options = listOf("Coro Andraé Crouch", "Vienna Boys Choir", "Soweto Choir", "Harlem Gospel"),
            correctIndex = 0,
            fact = "'Like a Prayer' fusiona pop, rock y música gospel en un clásico inolvidable.",
            badgeEmoji = "🌟"
        ),
        // --- CANCIONES DE MICHAEL JACKSON ---
        TriviaQuestion(
            id = "mus_29",
            category = TriviaCategory.MUSICA,
            prompt = "¿Cuál es la famosa canción de Michael Jackson cuyo video de 14 minutos presenta zombis y una icónica chaqueta roja?",
            options = listOf("Bad", "Thriller", "Beat It", "Scream"),
            correctIndex = 1,
            fact = "El álbum 'Thriller' (1982) es el disco más vendido de la historia de la música.",
            badgeEmoji = "🧟"
        ),
        TriviaQuestion(
            id = "mus_30",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué legendario guitarrista de Van Halen tocó el famoso solo de guitarra en 'Beat It' de Michael Jackson?",
            options = listOf("Slash", "Eddie Van Halen", "Jimmy Page", "Brian May"),
            correctIndex = 1,
            fact = "Eddie Van Halen grabó ese solo icónico en apenas unas tomas sin cobrar regalías.",
            badgeEmoji = "🎸"
        ),
        TriviaQuestion(
            id = "mus_31",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué canción de Michael Jackson pregunta repetidamente: 'Annie, are you okay?'?",
            options = listOf("Smooth Criminal", "Remember the Time", "Dirty Diana", "Leave Me Alone"),
            correctIndex = 0,
            fact = "El famoso paso inclinado a 45 grados en el video se volvió leyenda del pop.",
            badgeEmoji = "🎩"
        ),
        TriviaQuestion(
            id = "mus_32",
            category = TriviaCategory.MUSICA,
            prompt = "¿En qué éxito de 1983 canta Michael Jackson: 'The kid is not my son'?",
            options = listOf("Human Nature", "Billie Jean", "P.Y.T.", "Wanna Be Startin' Somethin'"),
            correctIndex = 1,
            fact = "Billie Jean se reconoce al instante por su inconfundible línea de bajo y batería.",
            badgeEmoji = "✨"
        ),
        TriviaQuestion(
            id = "mus_33",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué tema de Michael Jackson de 1988 invita a empezar el cambio por uno mismo frente al espejo?",
            options = listOf("Heal the World", "Man in the Mirror", "Earth Song", "You Are Not Alone"),
            correctIndex = 1,
            fact = "Fue nominada al Grammy y sigue siendo una de sus canciones más emocionantes.",
            badgeEmoji = "🪞"
        ),
        TriviaQuestion(
            id = "mus_34",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué canción de 1991 de Michael Jackson combina pop y rock con el famoso video de rostros que se transforman?",
            options = listOf("Jam", "Black or White", "They Don't Care About Us", "Blood on the Dance Floor"),
            correctIndex = 1,
            fact = "Su estreno mundial en televisión fue visto por más de 500 millones de personas.",
            badgeEmoji = "🌎"
        ),
        TriviaQuestion(
            id = "mus_35",
            category = TriviaCategory.MUSICA,
            prompt = "¿Qué canción del álbum 'Off the Wall' (1979) marcó el primer gran éxito disco de Michael Jackson como solista adulto?",
            options = listOf("Don't Stop 'Til You Get Enough", "Speed Demon", "Liberian Girl", "Dangerous"),
            correctIndex = 0,
            fact = "Este tema le valió a Michael Jackson su primer premio Grammy en solitario.",
            badgeEmoji = "🪩"
        ),
        TriviaQuestion(
            id = "mus_36",
            category = TriviaCategory.MUSICA,
            prompt = "¿En qué famoso videoclip ambientado en el antiguo Egipto Michael Jackson baila frente a un faraón?",
            options = listOf("In the Closet", "Remember the Time", "Who Is It", "Give In to Me"),
            correctIndex = 1,
            fact = "El video contó con las actuaciones de Eddie Murphy, Iman y Magic Johnson.",
            badgeEmoji = "🏺"
        ),

        // ==================== CULTURA GENERAL (16) ====================
        TriviaQuestion(
            id = "cul_01",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuál es el planeta más grande del sistema solar?",
            options = listOf("Saturno", "Neptuno", "Júpiter", "Tierra"),
            correctIndex = 2,
            fact = "Más de 1,300 Tierras podrían caber dentro del volumen de Júpiter.",
            badgeEmoji = "🪐"
        ),
        TriviaQuestion(
            id = "cul_02",
            category = TriviaCategory.CULTURA,
            prompt = "¿En qué país se encuentra la antigua ciudad inca de Machu Picchu?",
            options = listOf("Bolivia", "Perú", "Ecuador", "Chile"),
            correctIndex = 1,
            fact = "Fue construida en el siglo XV a más de 2,400 metros sobre el nivel del mar.",
            badgeEmoji = "🏔️"
        ),
        TriviaQuestion(
            id = "cul_03",
            category = TriviaCategory.CULTURA,
            prompt = "¿Quién pintó la famosa obra 'La noche estrellada'?",
            options = listOf("Claude Monet", "Pablo Picasso", "Vincent van Gogh", "Salvador Dalí"),
            correctIndex = 2,
            fact = "Van Gogh pintó la vista desde su ventana en 1889 en Francia.",
            badgeEmoji = "🎨"
        ),
        TriviaQuestion(
            id = "cul_04",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuál es el océano más extenso de la Tierra?",
            options = listOf("Atlántico", "Índico", "Ártico", "Pacífico"),
            correctIndex = 3,
            fact = "El Pacífico cubre aproximadamente un tercio de toda la superficie terrestre.",
            badgeEmoji = "🌊"
        ),
        TriviaQuestion(
            id = "cul_05",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuál es el símbolo químico del oro en la tabla periódica?",
            options = listOf("Or", "Ag", "Au", "Fe"),
            correctIndex = 2,
            fact = "Viene del latín 'aurum', que significa 'brillo del amanecer'.",
            badgeEmoji = "🥇"
        ),
        TriviaQuestion(
            id = "cul_06",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuántos huesos tiene aproximadamente el cuerpo humano adulto?",
            options = listOf("180", "206", "245", "300"),
            correctIndex = 1,
            fact = "Al nacer tenemos unos 300 huesos, pero varios se fusionan al crecer.",
            badgeEmoji = "🦴"
        ),
        TriviaQuestion(
            id = "cul_07",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuál es la capital de Japón?",
            options = listOf("Kioto", "Osaka", "Tokio", "Seúl"),
            correctIndex = 2,
            fact = "El nombre 'Tokio' significa literalmente 'capital del este'.",
            badgeEmoji = "🗼"
        ),
        TriviaQuestion(
            id = "cul_08",
            category = TriviaCategory.CULTURA,
            prompt = "¿Qué animal terrestre es el más rápido del mundo?",
            options = listOf("León", "Guepardo", "Antílope", "Caballo"),
            correctIndex = 1,
            fact = "El guepardo puede alcanzar hasta 110 km/h en carreras cortas.",
            badgeEmoji = "🐆"
        ),
        TriviaQuestion(
            id = "cul_09",
            category = TriviaCategory.CULTURA,
            prompt = "¿Quién escribió la novela clásica 'Don Quijote de la Mancha'?",
            options = listOf("Lope de Vega", "Miguel de Cervantes", "Gabriel García Márquez", "Francisco de Quevedo"),
            correctIndex = 1,
            fact = "Se publicó en 1605 y es considerada la primera novela moderna.",
            badgeEmoji = "📚"
        ),
        TriviaQuestion(
            id = "cul_10",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuál es el río más largo del mundo según la mayoría de mediciones modernas?",
            options = listOf("Misisipi", "Danubio", "Amazonas", "Yangtsé"),
            correctIndex = 2,
            fact = "El Amazonas atraviesa Sudamérica y contiene cerca del 20% del agua dulce fluvial.",
            badgeEmoji = "🌿"
        ),
        TriviaQuestion(
            id = "cul_11",
            category = TriviaCategory.CULTURA,
            prompt = "¿En qué continente se ubica Egipto?",
            options = listOf("Asia", "Europa", "África", "Oceanía"),
            correctIndex = 2,
            fact = "La Gran Pirámide de Guiza tiene más de 4,500 años de antigüedad.",
            badgeEmoji = "🏜️"
        ),
        TriviaQuestion(
            id = "cul_12",
            category = TriviaCategory.CULTURA,
            prompt = "¿Qué gas absorben las plantas durante la fotosíntesis?",
            options = listOf("Nitrógeno", "Dióxido de carbono", "Oxígeno", "Helio"),
            correctIndex = 1,
            fact = "Gracias a la fotosíntesis, las plantas liberan el oxígeno que respiramos.",
            badgeEmoji = "🌱"
        ),
        TriviaQuestion(
            id = "cul_13",
            category = TriviaCategory.CULTURA,
            prompt = "¿Cuál es el idioma más hablado en el mundo como lengua materna?",
            options = listOf("Inglés", "Español", "Chino mandarín", "Hindi"),
            correctIndex = 2,
            fact = "Más de 900 millones de personas tienen el mandarín como primera lengua.",
            badgeEmoji = "🗣️"
        ),
        TriviaQuestion(
            id = "cul_14",
            category = TriviaCategory.CULTURA,
            prompt = "¿En qué país nacieron los Juegos Olímpicos antiguos?",
            options = listOf("Italia", "Egipto", "Grecia", "Turquía"),
            correctIndex = 2,
            fact = "Los primeros juegos registrados se celebraron en Olimpia en el año 776 a. C.",
            badgeEmoji = "🏅"
        ),
        TriviaQuestion(
            id = "cul_15",
            category = TriviaCategory.CULTURA,
            prompt = "¿Qué órgano del cuerpo humano bombea la sangre?",
            options = listOf("Pulmones", "Hígado", "Corazón", "Cerebro"),
            correctIndex = 2,
            fact = "Tu corazón late alrededor de 100,000 veces en un solo día.",
            badgeEmoji = "❤️"
        ),
        TriviaQuestion(
            id = "cul_16",
            category = TriviaCategory.CULTURA,
            prompt = "¿De qué país es originario el plato tradicional 'tacos al pastor'?",
            options = listOf("España", "Argentina", "México", "Guatemala"),
            correctIndex = 2,
            fact = "Surgió en Puebla en el siglo XX inspirado en el shawarma libanés.",
            badgeEmoji = "🌮"
        ),

        // ==================== CINE (16) ====================
        TriviaQuestion(
            id = "cin_01",
            category = TriviaCategory.CINE,
            prompt = "¿Qué director creó sagas legendarias como 'E.T.' y 'Jurassic Park'?",
            options = listOf("James Cameron", "Steven Spielberg", "George Lucas", "Ridley Scott"),
            correctIndex = 1,
            fact = "Spielberg revolucionó los efectos especiales y el cine de aventuras moderno.",
            badgeEmoji = "🦖"
        ),
        TriviaQuestion(
            id = "cin_02",
            category = TriviaCategory.CINE,
            prompt = "En 'Matrix', ¿de qué color es la píldora que toma Neo para saber la verdad?",
            options = listOf("Azul", "Verde", "Roja", "Amarilla"),
            correctIndex = 2,
            fact = "La frase 'píldora roja o azul' se volvió un ícono de la cultura pop.",
            badgeEmoji = "🕶️"
        ),
        TriviaQuestion(
            id = "cin_03",
            category = TriviaCategory.CINE,
            prompt = "¿Cómo se llama el barco famoso que protagoniza la película de 1997 de James Cameron?",
            options = listOf("Britannic", "Titanic", "Queen Mary", "Poseidón"),
            correctIndex = 1,
            fact = "Titanic ganó 11 premios Óscar, igualando el récord histórico.",
            badgeEmoji = "🚢"
        ),
        TriviaQuestion(
            id = "cin_04",
            category = TriviaCategory.CINE,
            prompt = "¿Qué objeto mágico buscan destruir Frodo y Sam en 'El Señor de los Anillos'?",
            options = listOf("Una espada", "El Anillo Único", "Una corona", "Un cristal"),
            correctIndex = 1,
            fact = "La trilogía se filmó simultáneamente en los paisajes de Nueva Zelanda.",
            badgeEmoji = "💍"
        ),
        TriviaQuestion(
            id = "cin_05",
            category = TriviaCategory.CINE,
            prompt = "En 'Volver al Futuro', ¿en qué auto viajan en el tiempo Marty y Doc?",
            options = listOf("Ford Mustang", "DeLorean DMC-12", "Chevrolet Camaro", "Porsche 911"),
            correctIndex = 1,
            fact = "El auto debía alcanzar las 88 millas por hora para activar el condensador de flujo.",
            badgeEmoji = "⏱️"
        ),
        TriviaQuestion(
            id = "cin_06",
            category = TriviaCategory.CINE,
            prompt = "¿Cuál es el nombre del pequeño robot que limpia la Tierra en Pixar?",
            options = listOf("R2-D2", "WALL·E", "Baymax", "EVE"),
            correctIndex = 1,
            fact = "Los primeros 35 minutos de WALL·E casi no tienen diálogos.",
            badgeEmoji = "🤖"
        ),
        TriviaQuestion(
            id = "cin_07",
            category = TriviaCategory.CINE,
            prompt = "¿En qué película de Pixar las familias celebran el Día de Muertos?",
            options = listOf("Encanto", "Coco", "Soul", "Luca"),
            correctIndex = 1,
            fact = "El tema 'Recuérdame' ganó el Óscar a Mejor Canción Original.",
            badgeEmoji = "🎸"
        ),
        TriviaQuestion(
            id = "cin_08",
            category = TriviaCategory.CINE,
            prompt = "¿Quién dice la frase 'Yo soy tu padre' en 'Star Wars: El Imperio Contraataca'?",
            options = listOf("Obi-Wan Kenobi", "Yoda", "Darth Vader", "Emperador Palpatine"),
            correctIndex = 2,
            fact = "En realidad la línea exacta es 'No, yo soy tu padre'.",
            badgeEmoji = "⚔️"
        ),
        TriviaQuestion(
            id = "cin_09",
            category = TriviaCategory.CINE,
            prompt = "¿Qué película surcoreana ganó el Óscar a Mejor Película en 2020?",
            options = listOf("Oldboy", "Parásitos", "Estación Zombie", "Minari"),
            correctIndex = 1,
            fact = "Fue la primera cinta de habla no inglesa en ganar el premio principal.",
            badgeEmoji = "🏆"
        ),
        TriviaQuestion(
            id = "cin_10",
            category = TriviaCategory.CINE,
            prompt = "¿Cómo se llama el colegio de magia al que asiste Harry Potter?",
            options = listOf("Beauxbatons", "Hogwarts", "Durmstrang", "Narnia"),
            correctIndex = 1,
            fact = "Hogwarts está dividido en cuatro casas: Gryffindor, Slytherin, Ravenclaw y Hufflepuff.",
            badgeEmoji = "🪄"
        ),
        TriviaQuestion(
            id = "cin_11",
            category = TriviaCategory.CINE,
            prompt = "¿Qué ogro verde vive en un pantano junto a su amigo Burro?",
            options = listOf("Sulley", "Hulk", "Shrek", "Mike Wazowski"),
            correctIndex = 2,
            fact = "Shrek fue la primera película en ganar el Óscar a Mejor Película Animada.",
            badgeEmoji = "🧅"
        ),
        TriviaQuestion(
            id = "cin_12",
            category = TriviaCategory.CINE,
            prompt = "¿Qué actor interpreta a Jack Sparrow en 'Piratas del Caribe'?",
            options = listOf("Orlando Bloom", "Johnny Depp", "Brad Pitt", "Robert Downey Jr."),
            correctIndex = 1,
            fact = "Johnny Depp basó parte de la actitud del capitán en el guitarrista Keith Richards.",
            badgeEmoji = "🏴‍☠️"
        ),
        TriviaQuestion(
            id = "cin_13",
            category = TriviaCategory.CINE,
            prompt = "¿Qué actriz interpretó a la guerrera Furiosa en 'Mad Max: Furia en el camino'?",
            options = listOf("Scarlett Johansson", "Charlize Theron", "Margot Robbie", "Emily Blunt"),
            correctIndex = 1,
            fact = "Mad Max: Furia en el camino ganó 6 premios Óscar técnicos.",
            badgeEmoji = "🔥"
        ),
        TriviaQuestion(
            id = "cin_14",
            category = TriviaCategory.CINE,
            prompt = "¿En 'El Rey León', cuál es el nombre del león villano y tío de Simba?",
            options = listOf("Mufasa", "Scar", "Kovu", "Rafiki"),
            correctIndex = 1,
            fact = "La historia clásica está fuertemente inspirada en 'Hamlet' de Shakespeare.",
            badgeEmoji = "🦁"
        ),
        TriviaQuestion(
            id = "cin_15",
            category = TriviaCategory.CINE,
            prompt = "¿Cuál fue la primera película animada completamente por computadora en la historia?",
            options = listOf("Monsters, Inc.", "Buscando a Nemo", "Toy Story", "Bichos"),
            correctIndex = 2,
            fact = "Toy Story se estrenó en 1995 y cambió el cine animado para siempre.",
            badgeEmoji = "🤠"
        ),
        TriviaQuestion(
            id = "cin_16",
            category = TriviaCategory.CINE,
            prompt = "¿Qué director español creó 'Todo sobre mi madre' y 'Volver'?",
            options = listOf("Guillermo del Toro", "Pedro Almodóvar", "Alejandro Amenábar", "Alfonso Cuarón"),
            correctIndex = 1,
            fact = "Almodóvar es uno de los directores más celebrados del cine europeo.",
            badgeEmoji = "🎬"
        ),

        // ==================== CÓMICS Y DIBUJOS ANIMADOS (16) ====================
        TriviaQuestion(
            id = "com_01",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué pregunta siempre hace Bugs Bunny mordiendo su zanahoria?",
            options = listOf("¿Qué hay de nuevo, viejo?", "¿A dónde vas?", "¿Quién anda ahí?", "¿Listo para correr?"),
            correctIndex = 0,
            fact = "Bugs Bunny debutó oficialmente en 1940 y tiene su estrella en Hollywood.",
            badgeEmoji = "🥕"
        ),
        TriviaQuestion(
            id = "com_02",
            category = TriviaCategory.COMICS,
            prompt = "¿Cómo se llama el famoso gato azul que siempre persigue al ratón Jerry?",
            options = listOf("Silvestre", "Garfield", "Tom", "Félix"),
            correctIndex = 2,
            fact = "Tom y Jerry ganaron 7 premios Óscar como mejores cortometrajes animados.",
            badgeEmoji = "🐱"
        ),
        TriviaQuestion(
            id = "com_03",
            category = TriviaCategory.COMICS,
            prompt = "¿En qué pueblo ficticio viven Homero, Marge, Bart, Lisa y Maggie Simpson?",
            options = listOf("Quahog", "Springfield", "South Park", "Piedradura"),
            correctIndex = 1,
            fact = "Los Simpson es la serie animada de horario estelar más longeva de la TV.",
            badgeEmoji = "🍩"
        ),
        TriviaQuestion(
            id = "com_04",
            category = TriviaCategory.COMICS,
            prompt = "¿Dónde trabaja Bob Esponja cocinando Cangreburgers?",
            options = listOf("Balde de Carnada", "Crustáceo Cascarudo", "Fondo de Roca", "Casa de Arenita"),
            correctIndex = 1,
            fact = "Bob Esponja vive en una piña debajo del mar en Fondo de Bikini.",
            badgeEmoji = "🍔"
        ),
        TriviaQuestion(
            id = "com_05",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué grita Pedro Picapiedra cuando sale de trabajar los viernes?",
            options = listOf("¡Bazinga!", "¡Yabba Dabba Doo!", "¡Cowabunga!", "¡Aventura!"),
            correctIndex = 1,
            fact = "Los Picapiedra fue la primera serie animada en horario estelar en EE. UU.",
            badgeEmoji = "🦴"
        ),
        TriviaQuestion(
            id = "com_06",
            category = TriviaCategory.COMICS,
            prompt = "¿Cuántas Esferas del Dragón existen en el planeta Tierra en 'Dragon Ball'?",
            options = listOf("5", "6", "7", "9"),
            correctIndex = 2,
            fact = "Al reunir las 7 esferas se invoca al dragón Shenlong para pedir un deseo.",
            badgeEmoji = "🐉"
        ),
        TriviaQuestion(
            id = "com_07",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué Pokémon eléctrico amarillo es el inseparable compañero de Ash Ketchum?",
            options = listOf("Charmander", "Squirtle", "Pikachu", "Eevee"),
            correctIndex = 2,
            fact = "El nombre Pikachu une las onomatopeyas japonesas 'pika' (chispa) y 'chu' (ratón).",
            badgeEmoji = "⚡"
        ),
        TriviaQuestion(
            id = "com_08",
            category = TriviaCategory.COMICS,
            prompt = "¿Cómo se llama el perro gran danés que resuelve misterios con Shaggy y su pandilla?",
            options = listOf("Pluto", "Scooby-Doo", "Goofy", "Droopy"),
            correctIndex = 1,
            fact = "La camioneta de Mystery Inc. se llama 'La Máquina del Misterio'.",
            badgeEmoji = "🚐"
        ),
        TriviaQuestion(
            id = "com_09",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué superhéroe de Marvel se balancea por Nueva York usando telarañas?",
            options = listOf("Iron Man", "Daredevil", "Spider-Man", "Capitán América"),
            correctIndex = 2,
            fact = "Stan Lee y Steve Ditko crearon a Spider-Man en 1962.",
            badgeEmoji = "🕷️"
        ),
        TriviaQuestion(
            id = "com_10",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué ciudad protege el legendario héroe de cómics Batman?",
            options = listOf("Metrópolis", "Ciudad Gótica", "Star City", "Ciudad Central"),
            correctIndex = 1,
            fact = "Batman debutó en Detective Comics #27 en 1939.",
            badgeEmoji = "🦇"
        ),
        TriviaQuestion(
            id = "com_11",
            category = TriviaCategory.COMICS,
            prompt = "¿Cuál es el famoso alimento que le da fuerza sobrehumana a Popeye?",
            options = listOf("Zanahorias", "Brócoli", "Espinacas", "Manzanas"),
            correctIndex = 2,
            fact = "En los años 30, el consumo de espinacas subió gracias a los dibujos de Popeye.",
            badgeEmoji = "💪"
        ),
        TriviaQuestion(
            id = "com_12",
            category = TriviaCategory.COMICS,
            prompt = "¿Cómo se llama la niña argentina amante de Los Beatles y que odia la sopa?",
            options = listOf("Lulu", "Mafalda", "Betty", "Vilma"),
            correctIndex = 1,
            fact = "Creada por Quino en 1964, Mafalda fue traducida a más de 30 idiomas.",
            badgeEmoji = "🌎"
        ),
        TriviaQuestion(
            id = "com_13",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué célebre cómic chileno termina siempre con un personaje cayéndose y diciendo '¡Plop!'?",
            options = listOf("Memín", "Condorito", "Kalimán", "Chanoc"),
            correctIndex = 1,
            fact = "Condorito nació en 1949 creado por Pepo y es un ícono del humor latino.",
            badgeEmoji = "😂"
        ),
        TriviaQuestion(
            id = "com_14",
            category = TriviaCategory.COMICS,
            prompt = "¿Cuáles son los colores clásicos de Las Chicas Superpoderosas?",
            options = listOf("Rojo, verde y morado", "Rosa, azul y verde", "Amarillo, azul y naranja", "Blanco, rosa y gris"),
            correctIndex = 1,
            fact = "Bombón, Burbuja y Bellota fueron creadas con azúcar, flores y muchos colores.",
            badgeEmoji = "💥"
        ),
        TriviaQuestion(
            id = "com_15",
            category = TriviaCategory.COMICS,
            prompt = "¿Qué ratón clásico protagonizó 'Steamboat Willie' en 1928?",
            options = listOf("Jerry", "Mickey Mouse", "Speedy Gonzales", "Remy"),
            correctIndex = 1,
            fact = "Steamboat Willie fue uno de los primeros cortos animados con sonido sincronizado.",
            badgeEmoji = "🐭"
        ),
        TriviaQuestion(
            id = "com_16",
            category = TriviaCategory.COMICS,
            prompt = "¿Cómo se llama el veloz pájaro de Looney Tunes que grita 'Beep-Beep'?",
            options = listOf("Piolín", "Correcaminos", "Pato Lucas", "Pájaro Loco"),
            correctIndex = 1,
            fact = "El Coyote nunca logró atrapar al Correcaminos a pesar de todos sus inventos ACME.",
            badgeEmoji = "💨"
        ),
    )

    private val byId: Map<String, TriviaQuestion> = allQuestions.associateBy { it.id }

    fun getById(id: String): TriviaQuestion? = byId[id]

    fun countFor(category: TriviaCategory): Int =
        if (category == TriviaCategory.MIX) allQuestions.size
        else allQuestions.count { it.category == category }

    /**
     * Picks truly randomized questions that prioritize unseen items first,
     * persists recent history across app restarts, and strictly avoids starting
     * or ending with the same question as the previous round in that category.
     */
    fun pickQuestionIds(category: TriviaCategory, count: Int): List<String> {
        val catKey = category.name
        val safeCount = count.coerceIn(1, 20)
        val pool = if (category == TriviaCategory.MIX) {
            allQuestions
        } else {
            allQuestions.filter { it.category == category }
        }
        val poolIds = pool.map { it.id }
        val prefs = appPrefs

        val recent = sessionRecentByCat.getOrPut(catKey) {
            val saved = prefs?.getString("recent_$catKey", "") ?: ""
            saved.split(",").filter { it.isNotBlank() }.toMutableList()
        }
        val prevFirst = lastFirstByCat[catKey] ?: prefs?.getString("first_$catKey", null)
        val prevEnd = lastEndByCat[catKey] ?: prefs?.getString("end_$catKey", null)

        val unseen = poolIds.filter { it !in recent }.shuffled(rng)
        val seen = poolIds.filter { it in recent }.shuffled(rng)

        val picked = (unseen + seen).take(safeCount).toMutableList()

        // Reset cycle history when we've cycled through nearly the whole pool
        if (unseen.size <= safeCount) {
            recent.clear()
        }

        // Guarantee first and last questions differ from the previous game when possible
        picked.shuffle(rng)
        if (picked.size >= 2) {
            var attempts = 0
            while ((picked.first() == prevFirst || picked.last() == prevEnd) && attempts < 15) {
                picked.shuffle(rng)
                attempts++
            }
            if (picked.first() == prevFirst) {
                val swapIdx = picked.indexOfFirst { it != prevFirst }
                if (swapIdx > 0) {
                    val tmp = picked[0]
                    picked[0] = picked[swapIdx]
                    picked[swapIdx] = tmp
                }
            }
            if (picked.last() == prevEnd) {
                val swapIdx = picked.indexOfFirst { it != prevEnd && it != picked.first() }
                if (swapIdx >= 0 && swapIdx != picked.lastIndex) {
                    val tmp = picked[picked.lastIndex]
                    picked[picked.lastIndex] = picked[swapIdx]
                    picked[swapIdx] = tmp
                }
            }
        }

        recent.addAll(picked.filter { it !in recent })
        if (recent.size > poolIds.size - 2) {
            val trimCount = (recent.size - (poolIds.size / 2)).coerceAtLeast(0)
            repeat(trimCount) { if (recent.isNotEmpty()) recent.removeAt(0) }
        }
        lastFirstByCat[catKey] = picked.firstOrNull() ?: ""
        lastEndByCat[catKey] = picked.lastOrNull() ?: ""

        prefs?.edit()
            ?.putString("recent_$catKey", recent.joinToString(","))
            ?.putString("first_$catKey", lastFirstByCat[catKey])
            ?.putString("end_$catKey", lastEndByCat[catKey])
            ?.apply()

        return picked
    }
}
