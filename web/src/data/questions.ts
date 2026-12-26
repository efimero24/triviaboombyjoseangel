import type { TriviaCategoryId, TriviaQuestion } from "./types";

export const ALL_QUESTIONS: TriviaQuestion[] = [
  // ==================== MÚSICA (36) — Incluye Cher, Madonna y canciones de Michael Jackson ====================
  {
    id: "mus_01",
    category: "MUSICA",
    prompt: "¿Qué banda británica grabó el icónico álbum 'Abbey Road' en 1969?",
    options: ["The Rolling Stones", "The Beatles", "Pink Floyd", "Queen"],
    correctIndex: 1,
    fact: "La foto del paso peatonal de Abbey Road se tomó en solo 10 minutos.",
    badgeEmoji: "🎸",
  },
  {
    id: "mus_02",
    category: "MUSICA",
    prompt: "¿Quién es conocida mundialmente como la 'Reina del Pop'?",
    options: ["Britney Spears", "Lady Gaga", "Madonna", "Whitney Houston"],
    correctIndex: 2,
    fact: "Madonna ha vendido más de 300 millones de discos en todo el mundo.",
    badgeEmoji: "👑",
  },
  {
    id: "mus_03",
    category: "MUSICA",
    prompt: "¿Qué instrumento tiene 88 teclas entre blancas y negras?",
    options: ["Acordeón", "Órgano de mano", "Piano", "Clave"],
    correctIndex: 2,
    fact: "El piano moderno alcanzó las 88 teclas a finales del siglo XIX.",
    badgeEmoji: "🎹",
  },
  {
    id: "mus_04",
    category: "MUSICA",
    prompt: "¿De qué país es originaria la legendaria cantante Celia Cruz?",
    options: ["Puerto Rico", "Cuba", "Colombia", "República Dominicana"],
    correctIndex: 1,
    fact: "Su famoso grito '¡Azúcar!' nació como una broma en un restaurante de Miami.",
    badgeEmoji: "💃",
  },
  {
    id: "mus_05",
    category: "MUSICA",
    prompt: "¿Qué canción de Queen incluye la frase 'Galileo, Figaro, Magnifico'?",
    options: ["Don't Stop Me Now", "Bohemian Rhapsody", "Radio Ga Ga", "We Are the Champions"],
    correctIndex: 1,
    fact: "Bohemian Rhapsody dura casi 6 minutos y no tiene un estribillo tradicional.",
    badgeEmoji: "👑",
  },
  {
    id: "mus_06",
    category: "MUSICA",
    prompt: "¿Qué artista pop popularizó el paso de baile 'Moonwalk'?",
    options: ["Prince", "Michael Jackson", "Bruno Mars", "Usher"],
    correctIndex: 1,
    fact: "Michael Jackson lo mostró en televisión en 1983 cantando 'Billie Jean'.",
    badgeEmoji: "🕺",
  },
  {
    id: "mus_07",
    category: "MUSICA",
    prompt: "¿Cuántas cuerdas tiene una guitarra acústica clásica estándar?",
    options: ["4", "5", "6", "8"],
    correctIndex: 2,
    fact: "Tradicionalmente se afinan en Mi, La, Re, Sol, Si y Mi.",
    badgeEmoji: "🎶",
  },
  {
    id: "mus_08",
    category: "MUSICA",
    prompt: "¿De qué ciudad argentina surgió la icónica banda Soda Stereo?",
    options: ["Córdoba", "Rosario", "Buenos Aires", "Mendoza"],
    correctIndex: 2,
    fact: "Gustavo Cerati, Zeta Bosio y Charly Alberti formaron el trío en 1982.",
    badgeEmoji: "⚡",
  },
  {
    id: "mus_09",
    category: "MUSICA",
    prompt: "¿Qué compositor sordo escribió la famosa Novena Sinfonía?",
    options: ["Mozart", "Bach", "Beethoven", "Vivaldi"],
    correctIndex: 2,
    fact: "Beethoven ya estaba completamente sordo cuando estrenó la Novena en 1824.",
    badgeEmoji: "🎼",
  },
  {
    id: "mus_10",
    category: "MUSICA",
    prompt: "¿Qué cantante colombiana interpretó 'Waka Waka' en el Mundial de 2010?",
    options: ["Karol G", "Shakira", "Fanny Lu", "Greeicy"],
    correctIndex: 1,
    fact: "El tema está inspirado en una canción militar camerunesa de 1986.",
    badgeEmoji: "⚽",
  },
  {
    id: "mus_11",
    category: "MUSICA",
    prompt: "¿Cuál de estos géneros nació en Jamaica?",
    options: ["Samba", "Reggae", "Flamenco", "Jazz"],
    correctIndex: 1,
    fact: "Bob Marley llevó el reggae desde Kingston a todos los continentes.",
    badgeEmoji: "🎧",
  },
  {
    id: "mus_12",
    category: "MUSICA",
    prompt: "¿Qué grupo sueco triunfó en los 70 con 'Dancing Queen'?",
    options: ["Roxette", "ABBA", "Ace of Base", "Europe"],
    correctIndex: 1,
    fact: "El nombre ABBA forma las iniciales de sus cuatro integrantes.",
    badgeEmoji: "🪩",
  },
  {
    id: "mus_13",
    category: "MUSICA",
    prompt: "¿Qué éxito de Luis Fonsi y Daddy Yankee batió récords en YouTube?",
    options: ["Gasolina", "Despacito", "Danza Kuduro", "Bailando"],
    correctIndex: 1,
    fact: "Fue el primer video en la historia de YouTube en superar 7 mil millones de vistas.",
    badgeEmoji: "🔥",
  },
  {
    id: "mus_14",
    category: "MUSICA",
    prompt: "¿Qué banda lideró el cantante mexicano Saúl Hernández en los 90?",
    options: ["Maná", "Café Tacvba", "Caifanes", "Molotov"],
    correctIndex: 2,
    fact: "Caifanes es uno de los pilares del rock en español junto a 'Afuera' y 'La Negra Tomasa'.",
    badgeEmoji: "🤘",
  },
  {
    id: "mus_15",
    category: "MUSICA",
    prompt: "¿Qué instrumento toca principalmente el personaje de jazz Louis Armstrong?",
    options: ["Saxofón", "Trompeta", "Clarinete", "Trombón"],
    correctIndex: 1,
    fact: "Además de virtuoso trompetista, su voz ronca hizo inmortal 'What a Wonderful World'.",
    badgeEmoji: "🎺",
  },
  {
    id: "mus_16",
    category: "MUSICA",
    prompt: "¿Cuál es el famoso álbum de Pink Floyd con un prisma en la portada?",
    options: ["The Wall", "Animals", "The Dark Side of the Moon", "Wish You Were Here"],
    correctIndex: 2,
    fact: "Permaneció en la lista Billboard 200 durante más de 900 semanas.",
    badgeEmoji: "🌈",
  },
  // CHER
  {
    id: "mus_17",
    category: "MUSICA",
    prompt: "¿Qué icónica canción de Cher lanzada en 1998 popularizó el uso creativo del Auto-Tune?",
    options: ["Strong Enough", "Believe", "Gypsys, Tramps & Thieves", "Shoop Shoop Song"],
    correctIndex: 1,
    fact: "'Believe' le dio a Cher el número 1 en más de 20 países y un premio Grammy.",
    badgeEmoji: "💎",
  },
  {
    id: "mus_18",
    category: "MUSICA",
    prompt: "¿Cómo se llamaba el famoso dúo musical que Cher formó con su primer esposo en los años 60?",
    options: ["Cher & Bobby", "Sonny & Cher", "Ike & Cher", "The Cher Show"],
    correctIndex: 1,
    fact: "Sonny & Cher alcanzaron la cima de las listas en 1965 con 'I Got You Babe'.",
    badgeEmoji: "🎙️",
  },
  {
    id: "mus_19",
    category: "MUSICA",
    prompt: "¿En qué escenario fue filmado el legendario video musical de Cher 'If I Could Turn Back Time'?",
    options: ["Un estadio de rock", "El acorazado USS Missouri", "La Torre Eiffel", "El desierto de Mojave"],
    correctIndex: 1,
    fact: "El video se grabó en 1989 frente a cientos de marineros en el USS Missouri.",
    badgeEmoji: "⚓",
  },
  {
    id: "mus_20",
    category: "MUSICA",
    prompt: "¿Qué gran éxito de Sonny & Cher se convirtió en un himno eterno del pop romántico?",
    options: ["I Got You Babe", "Dancing in the Street", "Dream Lover", "Be My Baby"],
    correctIndex: 0,
    fact: "La canción también es inolvidable por sonar cada mañana en la película 'El día de la marmota'.",
    badgeEmoji: "💞",
  },
  {
    id: "mus_21",
    category: "MUSICA",
    prompt: "¿Qué película protagonizada por Cher en 1987 le hizo ganar el premio Óscar a Mejor Actriz?",
    options: ["Burlesque", "Hechizo de luna (Moonstruck)", "Las brujas de Eastwick", "Máscara"],
    correctIndex: 1,
    fact: "Cher es una de las pocas artistas con un Óscar, un Grammy, un Emmy y un Globo de Oro.",
    badgeEmoji: "🏆",
  },
  {
    id: "mus_22",
    category: "MUSICA",
    prompt: "¿Qué grupo musical inspiró el álbum tributo 'Dancing Queen' lanzado por Cher en 2018?",
    options: ["Bee Gees", "Fleetwood Mac", "ABBA", "Blondie"],
    correctIndex: 2,
    fact: "Cher grabó el disco tras participar en la película musical 'Mamma Mia! Here We Go Again'.",
    badgeEmoji: "🪩",
  },
  // MADONNA
  {
    id: "mus_23",
    category: "MUSICA",
    prompt: "¿En qué icónico éxito de 1990 Madonna canta los nombres de estrellas del cine clásico y dice 'Strike a pose'?",
    options: ["Express Yourself", "Vogue", "Music", "Frozen"],
    correctIndex: 1,
    fact: "'Vogue' llevó el baile de la cultura ballroom neoyorquina a las pistas de todo el mundo.",
    badgeEmoji: "💃",
  },
  {
    id: "mus_24",
    category: "MUSICA",
    prompt: "¿Cuál fue el álbum de 1984 que catapultó a Madonna al estrellato mundial con el tema titular homónimo?",
    options: ["True Blue", "Like a Virgin", "Ray of Light", "Confessions"],
    correctIndex: 1,
    fact: "'Like a Virgin' fue su primer número 1 en el Billboard Hot 100 durante 6 semanas seguidas.",
    badgeEmoji: "👰",
  },
  {
    id: "mus_25",
    category: "MUSICA",
    prompt: "¿Qué video de Madonna rinde homenaje al icónico vestido rosa con guantes largos de Marilyn Monroe?",
    options: ["Material Girl", "Papa Don't Preach", "Open Your Heart", "Borderline"],
    correctIndex: 0,
    fact: "La coreografía está inspirada en 'Diamonds Are a Girl's Best Friend'.",
    badgeEmoji: "💗",
  },
  {
    id: "mus_26",
    category: "MUSICA",
    prompt: "¿Qué canción de 1987 de Madonna menciona 'San Pedro' y tiene una fuerte influencia latina?",
    options: ["Holiday", "La Isla Bonita", "Cherish", "Into the Groove"],
    correctIndex: 1,
    fact: "Es uno de los sencillos más populares y cantados de toda la carrera de Madonna.",
    badgeEmoji: "🌴",
  },
  {
    id: "mus_27",
    category: "MUSICA",
    prompt: "¿Qué famoso sample de ABBA utiliza Madonna al inicio de su éxito disco 'Hung Up' (2005)?",
    options: ["Mamma Mia", "Gimme! Gimme! Gimme!", "Fernando", "Waterloo"],
    correctIndex: 1,
    fact: "Madonna escribió una carta personal a los creadores de ABBA para obtener el permiso.",
    badgeEmoji: "✨",
  },
  {
    id: "mus_28",
    category: "MUSICA",
    prompt: "¿Qué coro gospel acompaña a Madonna en su emblemático sencillo de 1989 'Like a Prayer'?",
    options: ["Coro Andraé Crouch", "Vienna Boys Choir", "Soweto Choir", "Harlem Gospel"],
    correctIndex: 0,
    fact: "'Like a Prayer' fusiona pop, rock y música gospel en un clásico inolvidable.",
    badgeEmoji: "🌟",
  },
  // MICHAEL JACKSON
  {
    id: "mus_29",
    category: "MUSICA",
    prompt: "¿Cuál es la famosa canción de Michael Jackson cuyo video de 14 minutos presenta zombis y una icónica chaqueta roja?",
    options: ["Bad", "Thriller", "Beat It", "Scream"],
    correctIndex: 1,
    fact: "El álbum 'Thriller' (1982) es el disco más vendido de la historia de la música.",
    badgeEmoji: "🧟",
  },
  {
    id: "mus_30",
    category: "MUSICA",
    prompt: "¿Qué legendario guitarrista de Van Halen tocó el famoso solo de guitarra en 'Beat It' de Michael Jackson?",
    options: ["Slash", "Eddie Van Halen", "Jimmy Page", "Brian May"],
    correctIndex: 1,
    fact: "Eddie Van Halen grabó ese solo icónico en apenas unas tomas sin cobrar regalías.",
    badgeEmoji: "🎸",
  },
  {
    id: "mus_31",
    category: "MUSICA",
    prompt: "¿Qué canción de Michael Jackson pregunta repetidamente: 'Annie, are you okay?'?",
    options: ["Smooth Criminal", "Remember the Time", "Dirty Diana", "Leave Me Alone"],
    correctIndex: 0,
    fact: "El famoso paso inclinado a 45 grados en el video se volvió leyenda del pop.",
    badgeEmoji: "🎩",
  },
  {
    id: "mus_32",
    category: "MUSICA",
    prompt: "¿En qué éxito de 1983 canta Michael Jackson: 'The kid is not my son'?",
    options: ["Human Nature", "Billie Jean", "P.Y.T.", "Wanna Be Startin' Somethin'"],
    correctIndex: 1,
    fact: "Billie Jean se reconoce al instante por su inconfundible línea de bajo y batería.",
    badgeEmoji: "✨",
  },
  {
    id: "mus_33",
    category: "MUSICA",
    prompt: "¿Qué tema de Michael Jackson de 1988 invita a empezar el cambio por uno mismo frente al espejo?",
    options: ["Heal the World", "Man in the Mirror", "Earth Song", "You Are Not Alone"],
    correctIndex: 1,
    fact: "Fue nominada al Grammy y sigue siendo una de sus canciones más emocionantes.",
    badgeEmoji: "🪞",
  },
  {
    id: "mus_34",
    category: "MUSICA",
    prompt: "¿Qué canción de 1991 de Michael Jackson combina pop y rock con el famoso video de rostros que se transforman?",
    options: ["Jam", "Black or White", "They Don't Care About Us", "Blood on the Dance Floor"],
    correctIndex: 1,
    fact: "Su estreno mundial en televisión fue visto por más de 500 millones de personas.",
    badgeEmoji: "🌎",
  },
  {
    id: "mus_35",
    category: "MUSICA",
    prompt: "¿Qué canción del álbum 'Off the Wall' (1979) marcó el primer gran éxito disco de Michael Jackson como solista adulto?",
    options: ["Don't Stop 'Til You Get Enough", "Speed Demon", "Liberian Girl", "Dangerous"],
    correctIndex: 0,
    fact: "Este tema le valió a Michael Jackson su primer premio Grammy en solitario.",
    badgeEmoji: "🪩",
  },
  {
    id: "mus_36",
    category: "MUSICA",
    prompt: "¿En qué famoso videoclip ambientado en el antiguo Egipto Michael Jackson baila frente a un faraón?",
    options: ["In the Closet", "Remember the Time", "Who Is It", "Give In to Me"],
    correctIndex: 1,
    fact: "El video contó con las actuaciones de Eddie Murphy, Iman y Magic Johnson.",
    badgeEmoji: "🏺",
  },

  // ==================== CULTURA GENERAL (16) ====================
  {
    id: "cul_01",
    category: "CULTURA",
    prompt: "¿Cuál es el planeta más grande del sistema solar?",
    options: ["Saturno", "Neptuno", "Júpiter", "Tierra"],
    correctIndex: 2,
    fact: "Más de 1,300 Tierras podrían caber dentro del volumen de Júpiter.",
    badgeEmoji: "🪐",
  },
  {
    id: "cul_02",
    category: "CULTURA",
    prompt: "¿En qué país se encuentra la antigua ciudad inca de Machu Picchu?",
    options: ["Bolivia", "Perú", "Ecuador", "Chile"],
    correctIndex: 1,
    fact: "Fue construida en el siglo XV a más de 2,400 metros sobre el nivel del mar.",
    badgeEmoji: "🏔️",
  },
  {
    id: "cul_03",
    category: "CULTURA",
    prompt: "¿Quién pintó la famosa obra 'La noche estrellada'?",
    options: ["Claude Monet", "Pablo Picasso", "Vincent van Gogh", "Salvador Dalí"],
    correctIndex: 2,
    fact: "Van Gogh pintó la vista desde su ventana en 1889 en Francia.",
    badgeEmoji: "🎨",
  },
  {
    id: "cul_04",
    category: "CULTURA",
    prompt: "¿Cuál es el océano más extenso de la Tierra?",
    options: ["Atlántico", "Índico", "Ártico", "Pacífico"],
    correctIndex: 3,
    fact: "El Pacífico cubre aproximadamente un tercio de toda la superficie terrestre.",
    badgeEmoji: "🌊",
  },
  {
    id: "cul_05",
    category: "CULTURA",
    prompt: "¿Cuál es el símbolo químico del oro en la tabla periódica?",
    options: ["Or", "Ag", "Au", "Fe"],
    correctIndex: 2,
    fact: "Viene del latín 'aurum', que significa 'brillo del amanecer'.",
    badgeEmoji: "🥇",
  },
  {
    id: "cul_06",
    category: "CULTURA",
    prompt: "¿Cuántos huesos tiene aproximadamente el cuerpo humano adulto?",
    options: ["180", "206", "245", "300"],
    correctIndex: 1,
    fact: "Al nacer tenemos unos 300 huesos, pero varios se fusionan al crecer.",
    badgeEmoji: "🦴",
  },
  {
    id: "cul_07",
    category: "CULTURA",
    prompt: "¿Cuál es la capital de Japón?",
    options: ["Kioto", "Osaka", "Tokio", "Seúl"],
    correctIndex: 2,
    fact: "El nombre 'Tokio' significa literalmente 'capital del este'.",
    badgeEmoji: "🗼",
  },
  {
    id: "cul_08",
    category: "CULTURA",
    prompt: "¿Qué animal terrestre es el más rápido del mundo?",
    options: ["León", "Guepardo", "Antílope", "Caballo"],
    correctIndex: 1,
    fact: "El guepardo puede alcanzar hasta 110 km/h en carreras cortas.",
    badgeEmoji: "🐆",
  },
  {
    id: "cul_09",
    category: "CULTURA",
    prompt: "¿Quién escribió la novela clásica 'Don Quijote de la Mancha'?",
    options: ["Lope de Vega", "Miguel de Cervantes", "Gabriel García Márquez", "Francisco de Quevedo"],
    correctIndex: 1,
    fact: "Se publicó en 1605 y es considerada la primera novela moderna.",
    badgeEmoji: "📚",
  },
  {
    id: "cul_10",
    category: "CULTURA",
    prompt: "¿Cuál es el río más largo del mundo según la mayoría de mediciones modernas?",
    options: ["Misisipi", "Danubio", "Amazonas", "Yangtsé"],
    correctIndex: 2,
    fact: "El Amazonas atraviesa Sudamérica y contiene cerca del 20% del agua dulce fluvial.",
    badgeEmoji: "🌿",
  },
  {
    id: "cul_11",
    category: "CULTURA",
    prompt: "¿En qué continente se ubica Egipto?",
    options: ["Asia", "Europa", "África", "Oceanía"],
    correctIndex: 2,
    fact: "La Gran Pirámide de Guiza tiene más de 4,500 años de antigüedad.",
    badgeEmoji: "🏜️",
  },
  {
    id: "cul_12",
    category: "CULTURA",
    prompt: "¿Qué gas absorben las plantas durante la fotosíntesis?",
    options: ["Nitrógeno", "Dióxido de carbono", "Oxígeno", "Helio"],
    correctIndex: 1,
    fact: "Gracias a la fotosíntesis, las plantas liberan el oxígeno que respiramos.",
    badgeEmoji: "🌱",
  },
  {
    id: "cul_13",
    category: "CULTURA",
    prompt: "¿Cuál es el idioma más hablado en el mundo como lengua materna?",
    options: ["Inglés", "Español", "Chino mandarín", "Hindi"],
    correctIndex: 2,
    fact: "Más de 900 millones de personas tienen el mandarín como primera lengua.",
    badgeEmoji: "🗣️",
  },
  {
    id: "cul_14",
    category: "CULTURA",
    prompt: "¿En qué país nacieron los Juegos Olímpicos antiguos?",
    options: ["Italia", "Egipto", "Grecia", "Turquía"],
    correctIndex: 2,
    fact: "Los primeros juegos registrados se celebraron en Olimpia en el año 776 a. C.",
    badgeEmoji: "🏅",
  },
  {
    id: "cul_15",
    category: "CULTURA",
    prompt: "¿Qué órgano del cuerpo humano bombea la sangre?",
    options: ["Pulmones", "Hígado", "Corazón", "Cerebro"],
    correctIndex: 2,
    fact: "Tu corazón late alrededor de 100,000 veces en un solo día.",
    badgeEmoji: "❤️",
  },
  {
    id: "cul_16",
    category: "CULTURA",
    prompt: "¿De qué país es originario el plato tradicional 'tacos al pastor'?",
    options: ["España", "Argentina", "México", "Guatemala"],
    correctIndex: 2,
    fact: "Surgió en Puebla en el siglo XX inspirado en el shawarma libanés.",
    badgeEmoji: "🌮",
  },

  // ==================== CINE (16) ====================
  {
    id: "cin_01",
    category: "CINE",
    prompt: "¿Qué director creó sagas legendarias como 'E.T.' y 'Jurassic Park'?",
    options: ["James Cameron", "Steven Spielberg", "George Lucas", "Ridley Scott"],
    correctIndex: 1,
    fact: "Spielberg revolucionó los efectos especiales y el cine de aventuras moderno.",
    badgeEmoji: "🦖",
  },
  {
    id: "cin_02",
    category: "CINE",
    prompt: "En 'Matrix', ¿de qué color es la píldora que toma Neo para saber la verdad?",
    options: ["Azul", "Verde", "Roja", "Amarilla"],
    correctIndex: 2,
    fact: "La frase 'píldora roja o azul' se volvió un ícono de la cultura pop.",
    badgeEmoji: "🕶️",
  },
  {
    id: "cin_03",
    category: "CINE",
    prompt: "¿Cómo se llama el barco famoso que protagoniza la película de 1997 de James Cameron?",
    options: ["Britannic", "Titanic", "Queen Mary", "Poseidón"],
    correctIndex: 1,
    fact: "Titanic ganó 11 premios Óscar, igualando el récord histórico.",
    badgeEmoji: "🚢",
  },
  {
    id: "cin_04",
    category: "CINE",
    prompt: "¿Qué objeto mágico buscan destruir Frodo y Sam en 'El Señor de los Anillos'?",
    options: ["Una espada", "El Anillo Único", "Una corona", "Un cristal"],
    correctIndex: 1,
    fact: "La trilogía se filmó simultáneamente en los paisajes de Nueva Zelanda.",
    badgeEmoji: "💍",
  },
  {
    id: "cin_05",
    category: "CINE",
    prompt: "En 'Volver al Futuro', ¿en qué auto viajan en el tiempo Marty y Doc?",
    options: ["Ford Mustang", "DeLorean DMC-12", "Chevrolet Camaro", "Porsche 911"],
    correctIndex: 1,
    fact: "El auto debía alcanzar las 88 millas por hora para activar el condensador de flujo.",
    badgeEmoji: "⏱️",
  },
  {
    id: "cin_06",
    category: "CINE",
    prompt: "¿Cuál es el nombre del pequeño robot que limpia la Tierra en Pixar?",
    options: ["R2-D2", "WALL·E", "Baymax", "EVE"],
    correctIndex: 1,
    fact: "Los primeros 35 minutos de WALL·E casi no tienen diálogos.",
    badgeEmoji: "🤖",
  },
  {
    id: "cin_07",
    category: "CINE",
    prompt: "¿En qué película de Pixar las familias celebran el Día de Muertos?",
    options: ["Encanto", "Coco", "Soul", "Luca"],
    correctIndex: 1,
    fact: "El tema 'Recuérdame' ganó el Óscar a Mejor Canción Original.",
    badgeEmoji: "🎸",
  },
  {
    id: "cin_08",
    category: "CINE",
    prompt: "¿Quién dice la frase 'Yo soy tu padre' en 'Star Wars: El Imperio Contraataca'?",
    options: ["Obi-Wan Kenobi", "Yoda", "Darth Vader", "Emperador Palpatine"],
    correctIndex: 2,
    fact: "En realidad la línea exacta es 'No, yo soy tu padre'.",
    badgeEmoji: "⚔️",
  },
  {
    id: "cin_09",
    category: "CINE",
    prompt: "¿Qué película surcoreana ganó el Óscar a Mejor Película en 2020?",
    options: ["Oldboy", "Parásitos", "Estación Zombie", "Minari"],
    correctIndex: 1,
    fact: "Fue la primera cinta de habla no inglesa en ganar el premio principal.",
    badgeEmoji: "🏆",
  },
  {
    id: "cin_10",
    category: "CINE",
    prompt: "¿Cómo se llama el colegio de magia al que asiste Harry Potter?",
    options: ["Beauxbatons", "Hogwarts", "Durmstrang", "Narnia"],
    correctIndex: 1,
    fact: "Hogwarts está dividido en cuatro casas: Gryffindor, Slytherin, Ravenclaw y Hufflepuff.",
    badgeEmoji: "🪄",
  },
  {
    id: "cin_11",
    category: "CINE",
    prompt: "¿Qué ogro verde vive en un pantano junto a su amigo Burro?",
    options: ["Sulley", "Hulk", "Shrek", "Mike Wazowski"],
    correctIndex: 2,
    fact: "Shrek fue la primera película en ganar el Óscar a Mejor Película Animada.",
    badgeEmoji: "🧅",
  },
  {
    id: "cin_12",
    category: "CINE",
    prompt: "¿Qué actor interpreta a Jack Sparrow en 'Piratas del Caribe'?",
    options: ["Orlando Bloom", "Johnny Depp", "Brad Pitt", "Robert Downey Jr."],
    correctIndex: 1,
    fact: "Johnny Depp basó parte de la actitud del capitán en el guitarrista Keith Richards.",
    badgeEmoji: "🏴‍☠️",
  },
  {
    id: "cin_13",
    category: "CINE",
    prompt: "¿Qué actriz interpretó a la guerrera Furiosa en 'Mad Max: Furia en el camino'?",
    options: ["Scarlett Johansson", "Charlize Theron", "Margot Robbie", "Emily Blunt"],
    correctIndex: 1,
    fact: "Mad Max: Furia en el camino ganó 6 premios Óscar técnicos.",
    badgeEmoji: "🔥",
  },
  {
    id: "cin_14",
    category: "CINE",
    prompt: "¿En 'El Rey León', cuál es el nombre del león villano y tío de Simba?",
    options: ["Mufasa", "Scar", "Kovu", "Rafiki"],
    correctIndex: 1,
    fact: "La historia clásica está fuertemente inspirada en 'Hamlet' de Shakespeare.",
    badgeEmoji: "🦁",
  },
  {
    id: "cin_15",
    category: "CINE",
    prompt: "¿Cuál fue la primera película animada completamente por computadora en la historia?",
    options: ["Monsters, Inc.", "Buscando a Nemo", "Toy Story", "Bichos"],
    correctIndex: 2,
    fact: "Toy Story se estrenó en 1995 y cambió el cine animado para siempre.",
    badgeEmoji: "🤠",
  },
  {
    id: "cin_16",
    category: "CINE",
    prompt: "¿Qué director español creó 'Todo sobre mi madre' y 'Volver'?",
    options: ["Guillermo del Toro", "Pedro Almodóvar", "Alejandro Amenábar", "Alfonso Cuarón"],
    correctIndex: 1,
    fact: "Almodóvar es uno de los directores más celebrados del cine europeo.",
    badgeEmoji: "🎬",
  },

  // ==================== CÓMICS Y DIBUJOS ANIMADOS (16) ====================
  {
    id: "com_01",
    category: "COMICS",
    prompt: "¿Qué pregunta siempre hace Bugs Bunny mordiendo su zanahoria?",
    options: ["¿Qué hay de nuevo, viejo?", "¿A dónde vas?", "¿Quién anda ahí?", "¿Listo para correr?"],
    correctIndex: 0,
    fact: "Bugs Bunny debutó oficialmente en 1940 y tiene su estrella en Hollywood.",
    badgeEmoji: "🥕",
  },
  {
    id: "com_02",
    category: "COMICS",
    prompt: "¿Cómo se llama el famoso gato azul que siempre persigue al ratón Jerry?",
    options: ["Silvestre", "Garfield", "Tom", "Félix"],
    correctIndex: 2,
    fact: "Tom y Jerry ganaron 7 premios Óscar como mejores cortometrajes animados.",
    badgeEmoji: "🐱",
  },
  {
    id: "com_03",
    category: "COMICS",
    prompt: "¿En qué pueblo ficticio viven Homero, Marge, Bart, Lisa y Maggie Simpson?",
    options: ["Quahog", "Springfield", "South Park", "Piedradura"],
    correctIndex: 1,
    fact: "Los Simpson es la serie animada de horario estelar más longeva de la TV.",
    badgeEmoji: "🍩",
  },
  {
    id: "com_04",
    category: "COMICS",
    prompt: "¿Dónde trabaja Bob Esponja cocinando Cangreburgers?",
    options: ["Balde de Carnada", "Crustáceo Cascarudo", "Fondo de Roca", "Casa de Arenita"],
    correctIndex: 1,
    fact: "Bob Esponja vive en una piña debajo del mar en Fondo de Bikini.",
    badgeEmoji: "🍔",
  },
  {
    id: "com_05",
    category: "COMICS",
    prompt: "¿Qué grita Pedro Picapiedra cuando sale de trabajar los viernes?",
    options: ["¡Bazinga!", "¡Yabba Dabba Doo!", "¡Cowabunga!", "¡Aventura!"],
    correctIndex: 1,
    fact: "Los Picapiedra fue la primera serie animada en horario estelar en EE. UU.",
    badgeEmoji: "🦴",
  },
  {
    id: "com_06",
    category: "COMICS",
    prompt: "¿Cuántas Esferas del Dragón existen en el planeta Tierra en 'Dragon Ball'?",
    options: ["5", "6", "7", "9"],
    correctIndex: 2,
    fact: "Al reunir las 7 esferas se invoca al dragón Shenlong para pedir un deseo.",
    badgeEmoji: "🐉",
  },
  {
    id: "com_07",
    category: "COMICS",
    prompt: "¿Qué Pokémon eléctrico amarillo es el inseparable compañero de Ash Ketchum?",
    options: ["Charmander", "Squirtle", "Pikachu", "Eevee"],
    correctIndex: 2,
    fact: "El nombre Pikachu une las onomatopeyas japonesas 'pika' (chispa) y 'chu' (ratón).",
    badgeEmoji: "⚡",
  },
  {
    id: "com_08",
    category: "COMICS",
    prompt: "¿Cómo se llama el perro gran danés que resuelve misterios con Shaggy y su pandilla?",
    options: ["Pluto", "Scooby-Doo", "Goofy", "Droopy"],
    correctIndex: 1,
    fact: "La camioneta de Mystery Inc. se llama 'La Máquina del Misterio'.",
    badgeEmoji: "🚐",
  },
  {
    id: "com_09",
    category: "COMICS",
    prompt: "¿Qué superhéroe de Marvel se balancea por Nueva York usando telarañas?",
    options: ["Iron Man", "Daredevil", "Spider-Man", "Capitán América"],
    correctIndex: 2,
    fact: "Stan Lee y Steve Ditko crearon a Spider-Man en 1962.",
    badgeEmoji: "🕷️",
  },
  {
    id: "com_10",
    category: "COMICS",
    prompt: "¿Qué ciudad protege el legendario héroe de cómics Batman?",
    options: ["Metrópolis", "Ciudad Gótica", "Star City", "Ciudad Central"],
    correctIndex: 1,
    fact: "Batman debutó en Detective Comics #27 en 1939.",
    badgeEmoji: "🦇",
  },
  {
    id: "com_11",
    category: "COMICS",
    prompt: "¿Cuál es el famoso alimento que le da fuerza sobrehumana a Popeye?",
    options: ["Zanahorias", "Brócoli", "Espinacas", "Manzanas"],
    correctIndex: 2,
    fact: "En los años 30, el consumo de espinacas subió gracias a los dibujos de Popeye.",
    badgeEmoji: "💪",
  },
  {
    id: "com_12",
    category: "COMICS",
    prompt: "¿Cómo se llama la niña argentina amante de Los Beatles y que odia la sopa?",
    options: ["Lulu", "Mafalda", "Betty", "Vilma"],
    correctIndex: 1,
    fact: "Creada por Quino en 1964, Mafalda fue traducida a más de 30 idiomas.",
    badgeEmoji: "🌎",
  },
  {
    id: "com_13",
    category: "COMICS",
    prompt: "¿Qué célebre cómic chileno termina siempre con un personaje cayéndose y diciendo '¡Plop!'?",
    options: ["Memín", "Condorito", "Kalimán", "Chanoc"],
    correctIndex: 1,
    fact: "Condorito nació en 1949 creado por Pepo y es un ícono del humor latino.",
    badgeEmoji: "😂",
  },
  {
    id: "com_14",
    category: "COMICS",
    prompt: "¿Cuáles son los colores clásicos de Las Chicas Superpoderosas?",
    options: ["Rojo, verde y morado", "Rosa, azul y verde", "Amarillo, azul y naranja", "Blanco, rosa y gris"],
    correctIndex: 1,
    fact: "Bombón, Burbuja y Bellota fueron creadas con azúcar, flores y muchos colores.",
    badgeEmoji: "💥",
  },
  {
    id: "com_15",
    category: "COMICS",
    prompt: "¿Qué ratón clásico protagonizó 'Steamboat Willie' en 1928?",
    options: ["Jerry", "Mickey Mouse", "Speedy Gonzales", "Remy"],
    correctIndex: 1,
    fact: "Steamboat Willie fue uno de los primeros cortos animados con sonido sincronizado.",
    badgeEmoji: "🐭",
  },
  {
    id: "com_16",
    category: "COMICS",
    prompt: "¿Cómo se llama el veloz pájaro de Looney Tunes que grita 'Beep-Beep'?",
    options: ["Piolín", "Correcaminos", "Pato Lucas", "Pájaro Loco"],
    correctIndex: 1,
    fact: "El Coyote nunca logró atrapar al Correcaminos a pesar de todos sus inventos ACME.",
    badgeEmoji: "💨",
  },
];

const BY_ID = new Map(ALL_QUESTIONS.map((q) => [q.id, q]));

export function getQuestionById(id: string): TriviaQuestion | undefined {
  return BY_ID.get(id);
}

export function countForCategory(cat: TriviaCategoryId): number {
  if (cat === "MIX") return ALL_QUESTIONS.length;
  return ALL_QUESTIONS.filter((q) => q.category === cat).length;
}

function shuffle<T>(arr: T[]): T[] {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

const HISTORY_PREFIX = "triviaboom_hist_";

/**
 * Picks randomized question IDs prioritizing unseen questions, persisted in localStorage,
 * and guarantees never starting or ending with the exact same question as the previous game.
 */
export function pickQuestionIds(category: TriviaCategoryId, count: number): string[] {
  const safeCount = Math.max(1, Math.min(20, count));
  const pool = category === "MIX"
    ? ALL_QUESTIONS
    : ALL_QUESTIONS.filter((q) => q.category === category);
  const poolIds = pool.map((q) => q.id);

  let recent: string[] = [];
  let prevFirst = "";
  let prevEnd = "";
  try {
    recent = (localStorage.getItem(`${HISTORY_PREFIX}recent_${category}`) || "")
      .split(",")
      .filter(Boolean);
    prevFirst = localStorage.getItem(`${HISTORY_PREFIX}first_${category}`) || "";
    prevEnd = localStorage.getItem(`${HISTORY_PREFIX}end_${category}`) || "";
  } catch {
    // Ignore storage errors in restricted contexts
  }

  const unseen = shuffle(poolIds.filter((id) => !recent.includes(id)));
  const seen = shuffle(poolIds.filter((id) => recent.includes(id)));

  let picked = [...unseen, ...seen].slice(0, safeCount);
  if (unseen.length <= safeCount) {
    recent = [];
  }

  picked = shuffle(picked);
  if (picked.length >= 2) {
    let attempts = 0;
    while ((picked[0] === prevFirst || picked[picked.length - 1] === prevEnd) && attempts < 15) {
      picked = shuffle(picked);
      attempts++;
    }
    if (picked[0] === prevFirst) {
      const idx = picked.findIndex((id) => id !== prevFirst);
      if (idx > 0) [picked[0], picked[idx]] = [picked[idx], picked[0]];
    }
    if (picked[picked.length - 1] === prevEnd) {
      const idx = picked.findIndex((id) => id !== prevEnd && id !== picked[0]);
      if (idx >= 0 && idx !== picked.length - 1) {
        [picked[picked.length - 1], picked[idx]] = [picked[idx], picked[picked.length - 1]];
      }
    }
  }

  const nextRecent = [...recent, ...picked.filter((id) => !recent.includes(id))];
  const trimmed = nextRecent.length > poolIds.length - 2
    ? nextRecent.slice(nextRecent.length - Math.floor(poolIds.length / 2))
    : nextRecent;

  try {
    localStorage.setItem(`${HISTORY_PREFIX}recent_${category}`, trimmed.join(","));
    localStorage.setItem(`${HISTORY_PREFIX}first_${category}`, picked[0] || "");
    localStorage.setItem(`${HISTORY_PREFIX}end_${category}`, picked[picked.length - 1] || "");
  } catch {
    // Ignore storage errors
  }

  return picked;
}
