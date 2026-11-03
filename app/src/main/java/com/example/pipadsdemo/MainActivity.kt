package com.example.pipadsdemo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.ExperimentalApi
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.pip.PictureInPictureAd
import com.google.android.libraries.ads.mobile.sdk.pip.PictureInPictureAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.pip.PictureInPictureAdOptions
import com.google.android.libraries.ads.mobile.sdk.pip.PictureInPictureAdPosition
import com.google.android.libraries.ads.mobile.sdk.pip.PictureInPictureAdPresentationScope
import com.google.android.libraries.ads.mobile.sdk.pip.PictureInPictureAdRequest

private data class Article(
    val id: Int,
    val category: String,
    val title: String,
    val summary: String,
    val minutes: Int,
    val paragraphs: List<String>
)

// Artículos locales de demostración (4 por categoría).
private val articles = listOf(
    Article(
        id = 1,
        category = "Tecnología",
        title = "¿Qué sucede cuando guardas algo en la nube?",
        summary = "Una explicación sencilla de cómo se almacenan tus archivos en internet.",
        minutes = 2,
        paragraphs = listOf(
            "Cuando guardas una fotografía o un documento en la nube, el archivo viaja desde tu dispositivo hacia servidores conectados a internet. Eso permite recuperar la información más adelante desde otro equipo, siempre que tengas permiso para entrar a tu cuenta.",
            "Los servicios de almacenamiento suelen mantener copias de los archivos o distribuirlos entre distintos equipos. Así se reduce el riesgo de perderlos por una falla, aunque ningún sistema está completamente libre de problemas.",
            "También existen controles de acceso que definen quién puede ver o modificar los documentos. Por eso conviene revisar los enlaces compartidos, utilizar contraseñas seguras y activar la verificación en dos pasos.",
            "En una aplicación móvil, la nube puede servir además para sincronizar fotografías, notas o preferencias. El beneficio principal es continuar una actividad sin depender de un solo dispositivo."
        )
    ),
    Article(
        id = 2,
        category = "Ciencia",
        title = "Por qué el cielo cambia de color al atardecer",
        summary = "Descubre qué ocurre con la luz cuando el Sol se acerca al horizonte.",
        minutes = 2,
        paragraphs = listOf(
            "La luz del Sol parece blanca, pero contiene distintos colores. Al atravesar la atmósfera, las moléculas del aire dispersan con mayor facilidad las longitudes de onda cortas, como las correspondientes al azul.",
            "Durante el día vemos el cielo azul en gran parte por esta dispersión. Cerca del atardecer, la luz solar recorre una distancia mayor por la atmósfera antes de llegar a nosotros.",
            "En ese trayecto se dispersa buena parte de la luz azul y destacan los tonos amarillos, naranjas y rojos. Por eso los colores pueden volverse más intensos cuando el Sol está cerca del horizonte.",
            "Las nubes, el polvo y las condiciones atmosféricas cambian la mezcla de colores. Observar dos atardeceres diferentes es una forma sencilla de notar cómo influye la atmósfera en la luz."
        )
    ),
    Article(
        id = 3,
        category = "Creatividad",
        title = "Cómo organizar tus ideas para un proyecto",
        summary = "Un método sencillo para convertir una idea en una actividad concreta.",
        minutes = 2,
        paragraphs = listOf(
            "Todo proyecto puede comenzar con una pregunta: ¿qué quiero resolver o comunicar? Escribir una respuesta breve ayuda a encontrar una meta clara y evita añadir tareas que no aportan al objetivo.",
            "Después conviene dividir la idea en pasos pequeños: investigar, hacer un boceto, desarrollar una primera versión y recibir comentarios. Un paso concreto suele ser más fácil de empezar que una meta enorme.",
            "Una lista de pendientes permite identificar qué falta y qué ya funciona. Puedes organizar las tareas por prioridad, anotar dudas y reservar un espacio para probar distintas soluciones.",
            "La primera versión no tiene que ser perfecta. Registrar los cambios que hiciste y explicar por qué los realizaste permite mejorar el resultado sin perder de vista el propósito original."
        )
    ),
    Article(
        id = 4,
        category = "Tecnología",
        title = "¿Cómo sabe una app qué contenido recomendarte?",
        summary = "Explora por qué algunas plataformas parecen conocer tus intereses.",
        minutes = 3,
        paragraphs = listOf(
            "Cuando usas una aplicación de música, videos o lecturas, puedes dejar señales sobre lo que te interesa. Abrir un tema, terminar una lectura o marcar un favorito son ejemplos de interacciones que una plataforma podría considerar.",
            "Los sistemas de recomendación buscan patrones a partir de esas señales. Algunos comparan contenidos similares; otros identifican gustos compartidos entre grupos de usuarios. No todas las aplicaciones utilizan los mismos métodos.",
            "El objetivo suele ser ordenar las opciones para mostrar primero las que parezcan más relevantes. Sin embargo, una recomendación no es una certeza: a veces el sistema interpreta mal una preferencia o repite demasiado un tipo de contenido.",
            "Por eso es útil contar con controles como cambiar intereses, borrar historial o explorar categorías diferentes. Las recomendaciones pueden facilitar el descubrimiento, pero no deberían limitar la curiosidad."
        )
    ),
    Article(
        id = 5,
        category = "Ciencia",
        title = "¿Cómo se forman las nubes?",
        summary = "El recorrido del agua desde la superficie hasta el cielo.",
        minutes = 2,
        paragraphs = listOf(
            "El Sol calienta océanos, ríos y suelos húmedos. Parte del agua pasa al aire como vapor, aunque este vapor es invisible. Cuando una masa de aire húmedo asciende, suele enfriarse.",
            "Si el aire se enfría lo suficiente, parte del vapor se condensa alrededor de pequeñas partículas suspendidas. Así aparecen diminutas gotas de agua o cristales de hielo que, reunidos, forman una nube.",
            "Las nubes no son todas iguales. Su forma depende de factores como la temperatura, la humedad, el viento y la altura a la que se desarrollan. Algunas son delgadas; otras crecen verticalmente.",
            "Cuando las gotas o los cristales aumentan de tamaño y las condiciones lo permiten, pueden caer en forma de lluvia, nieve u otra precipitación. Es una parte visible del ciclo del agua."
        )
    ),
    Article(
        id = 6,
        category = "Creatividad",
        title = "Tres formas de superar una página en blanco",
        summary = "Pequeñas acciones para comenzar incluso cuando faltan ideas.",
        minutes = 2,
        paragraphs = listOf(
            "Empezar suele ser más difícil que continuar. Una técnica consiste en escribir durante unos minutos sin corregir nada: el objetivo es generar material, no conseguir de inmediato un resultado perfecto.",
            "Otra opción es cambiar el formato. Si necesitas redactar un texto, prueba primero con un esquema, una lista de preguntas o un dibujo. Representar el problema de otra manera puede mostrar conexiones que no habías considerado.",
            "También sirve reducir el alcance de la tarea. En lugar de pensar en un proyecto completo, plantea una pregunta pequeña y responde únicamente esa parte. El avance inicial puede darte claridad para el siguiente paso.",
            "Por último, revisar las ideas con calma permite elegir cuáles merecen desarrollarse. La creatividad no depende solo de la inspiración: también se construye mediante prueba, revisión y práctica."
        )
    ),
    Article(
        id = 7,
        category = "Tecnología",
        title = "¿Por qué las aplicaciones piden permisos?",
        summary = "Entiende qué significa autorizar cámara, ubicación o micrófono.",
        minutes = 2,
        paragraphs = listOf(
            "Algunas funciones de un teléfono requieren acceso a recursos protegidos. Por ejemplo, una aplicación de videollamadas necesita permiso para utilizar el micrófono, y una de fotografía puede necesitar la cámara.",
            "Los sistemas móviles muestran solicitudes de permisos para que decidas si una aplicación puede acceder a cierta información o función. En algunos casos puedes permitir el acceso solo mientras utilizas la app.",
            "Antes de aceptar, conviene preguntarse si el permiso tiene relación con la tarea que deseas realizar. Una aplicación de notas, por ejemplo, no debería necesitar tu ubicación para guardar un texto sencillo.",
            "Los permisos pueden revisarse después desde la configuración del teléfono. Elegirlos con atención ayuda a proteger la privacidad sin renunciar a las funciones que realmente necesitas."
        )
    ),
    Article(
        id = 8,
        category = "Ciencia",
        title = "¿Por qué dormir ayuda a recordar?",
        summary = "Una mirada sencilla a la relación entre sueño y memoria.",
        minutes = 2,
        paragraphs = listOf(
            "Durante el día aprendemos datos, practicamos movimientos y vivimos experiencias. El cerebro necesita organizar parte de esa información, y el sueño participa en distintos procesos relacionados con la memoria.",
            "Los estudios sobre sueño muestran que descansar después de aprender puede favorecer la consolidación de ciertos recuerdos. Eso no significa que todo se memorice automáticamente mientras dormimos.",
            "El aprendizaje también depende de la atención, la práctica y la comprensión. Dormir bien no sustituye estudiar, pero puede complementar una rutina que distribuya el aprendizaje en varias sesiones.",
            "Por eso, al preparar un examen o desarrollar una habilidad, suele ser mejor combinar estudio regular, pausas y descanso suficiente, en lugar de depender de una sola sesión prolongada."
        )
    ),
    Article(
        id = 9,
        category = "Creatividad",
        title = "Del boceto al prototipo: prueba tu idea",
        summary = "Descubre cómo convertir un dibujo en algo que otros puedan evaluar.",
        minutes = 3,
        paragraphs = listOf(
            "Un boceto es una representación rápida de una idea. Puede hacerse en papel y no necesita detalles finales: su propósito es mostrar dónde estarán los elementos importantes y cómo se relacionan.",
            "El siguiente paso es construir un prototipo. En una aplicación, puede ser una serie de pantallas conectadas; en un objeto, una maqueta con materiales sencillos. Lo esencial es que permita probar una decisión.",
            "Pedir a otra persona que utilice el prototipo ayuda a detectar dudas. Observa dónde se detiene, qué entiende sin ayuda y cuáles instrucciones parecen confusas. Esas señales son útiles para mejorar.",
            "Después puedes realizar ajustes pequeños y volver a probar. Un prototipo ahorra esfuerzo porque permite corregir problemas antes de construir una versión más compleja."
        )
    ),
    Article(
        id = 10,
        category = "Tecnología",
        title = "Copias de seguridad: pequeños hábitos útiles",
        summary = "Cómo reducir el riesgo de perder fotografías y documentos.",
        minutes = 2,
        paragraphs = listOf(
            "Una copia de seguridad es una versión adicional de tus archivos que se guarda para recuperarlos si el dispositivo principal falla, se pierde o sufre un daño. No es lo mismo que mover el único archivo a otra carpeta.",
            "Puedes combinar diferentes lugares de almacenamiento, como una unidad externa y un servicio confiable en la nube. Lo importante es que un problema en un lugar no afecte todas las copias.",
            "Conviene elegir qué información tiene más valor para ti: proyectos escolares, fotografías, documentos y configuraciones importantes. Programar respaldos periódicos disminuye el riesgo de olvidar hacerlo.",
            "Una buena copia debe poder restaurarse. Revisar de vez en cuando que los archivos sean accesibles es tan importante como activar la función de respaldo."
        )
    ),
    Article(
        id = 11,
        category = "Ciencia",
        title = "¿Qué hace que cambie el clima?",
        summary = "Temperatura, aire y humedad en un sistema en movimiento.",
        minutes = 3,
        paragraphs = listOf(
            "El estado del tiempo cambia porque la atmósfera es un sistema dinámico. La energía del Sol no calienta todas las regiones por igual, y esas diferencias contribuyen al movimiento del aire.",
            "La temperatura, la presión, la humedad y el viento interactúan entre sí. Cuando masas de aire con características distintas se encuentran, pueden producir cambios en la nubosidad y la precipitación.",
            "Los meteorólogos observan estas variables con estaciones, satélites y modelos matemáticos. Con esa información elaboran pronósticos, que tienen incertidumbre porque las condiciones atmosféricas cambian constantemente.",
            "El tiempo describe condiciones de horas o días; el clima se refiere a patrones observados durante periodos largos. Distinguir ambos conceptos ayuda a comprender por qué un día frío no define por sí solo el clima de una región."
        )
    ),
    Article(
        id = 12,
        category = "Creatividad",
        title = "Un mapa de ideas para conectar conceptos",
        summary = "Organiza visualmente temas y descubre nuevas relaciones.",
        minutes = 2,
        paragraphs = listOf(
            "Cuando tienes muchos conceptos relacionados, un mapa de ideas puede ayudarte a verlos en conjunto. Escribe el tema principal en el centro de una hoja y coloca alrededor palabras o preguntas importantes.",
            "Después traza conexiones entre los elementos. Puedes agrupar ideas similares, separar causas y consecuencias o marcar aquello que necesitas investigar. El dibujo no requiere una estructura perfecta.",
            "Usar frases cortas y algunos colores puede facilitar la lectura, pero lo más importante es que las relaciones tengan sentido. Si una parte se vuelve confusa, reorganízala.",
            "Al terminar, identifica una conexión que te sorprenda o una pregunta que no hayas respondido. Ese hallazgo puede convertirse en el punto de partida de una propuesta, una presentación o un proyecto."
        )
    )
)

@OptIn(ExperimentalApi::class)
class MainActivity : ComponentActivity() {
    companion object {
        private const val APP_ID = "ca-app-pub-3940256099942544~3347511713"
        private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/9657123429"
    }

    private var pipAd: PictureInPictureAd? = null
    private var adVisible by mutableStateOf(false)
    private var readingArticle = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var selectedArticle by remember { mutableStateOf<Article?>(null) }
            var favorites by remember { mutableStateOf(setOf<Int>()) }

            val toggleFavorite: (Int) -> Unit = { id ->
                favorites = if (id in favorites) favorites - id else favorites + id
            }
            val goBack: () -> Unit = {
                readingArticle = false
                pipAd?.hide()
                selectedArticle = null
            }

            BackHandler(enabled = selectedArticle != null) { goBack() }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val current = selectedArticle
                    if (current == null) {
                        HomeScreen(
                            favorites = favorites,
                            onFavorite = toggleFavorite,
                            onOpen = { article ->
                                selectedArticle = article
                                readingArticle = true
                                showPictureInPicture()
                            }
                        )
                    } else {
                        ReaderScreen(
                            article = current,
                            isFavorite = current.id in favorites,
                            adVisible = adVisible,
                            onFavorite = { toggleFavorite(current.id) },
                            onBack = goBack,
                            onHideAd = { pipAd?.hide() }
                        )
                    }
                }
            }
        }

        initializeAds()
    }

    private fun initializeAds() {
        Thread {
            val config = InitializationConfig.Builder(APP_ID).build()
            MobileAds.initialize(this@MainActivity, config) {
                runOnUiThread { loadAd() }
            }
        }.start()
    }

    private fun loadAd() {
        val request = PictureInPictureAdRequest.Builder(AD_UNIT_ID).build()
        PictureInPictureAd.load(
            request,
            object : AdLoadCallback<PictureInPictureAd> {
                override fun onAdLoaded(ad: PictureInPictureAd) {
                    runOnUiThread {
                        pipAd = ad
                        ad.adEventCallback = object : PictureInPictureAdEventCallback {
                            override fun onAdShown() {
                                runOnUiThread { adVisible = true }
                            }
                            override fun onAdHidden() {
                                runOnUiThread { adVisible = false }
                            }
                        }
                        // Si el usuario abrió un artículo antes de terminar la carga.
                        if (readingArticle) showPictureInPicture()
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.w("LecturaPlus", "No se cargó anuncio de prueba: ${adError.message}")
                }
            }
        )
    }

    private fun showPictureInPicture() {
        val ad = pipAd ?: return
        val options = PictureInPictureAdOptions.Builder()
            .setPosition(PictureInPictureAdPosition.DEFAULT)
            .setPresentationScope(PictureInPictureAdPresentationScope.SCREEN)
            .build()
        ad.show(this, options)
    }

    override fun onDestroy() {
        pipAd?.hide()
        pipAd?.destroy()
        pipAd = null
        super.onDestroy()
    }
}

@Composable
private fun HomeScreen(
    favorites: Set<Int>,
    onFavorite: (Int) -> Unit,
    onOpen: (Article) -> Unit
) {
    var filter by remember { mutableStateOf("Todos") }
    val visibleArticles = articles.filter { article ->
        when (filter) {
            "Todos" -> true
            "Guardados" -> article.id in favorites
            else -> article.category == filter
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
        // Encabezado de marca. No necesita imágenes ni librerías adicionales.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF302260), Color(0xFF7854C4))
                    )
                )
                .padding(22.dp)
        ) {
            Column {
                Text(
                    text = "TU ESPACIO PARA DESCUBRIR",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.80f),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Lectura",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        "+",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFD76A)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Historias breves, grandes ideas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.93f)
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = "${articles.size} artículos  ·  3 categorías",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todos", "Tecnología", "Ciencia", "Creatividad", "Guardados").forEach { category ->
                FilterChip(
                    selected = filter == category,
                    onClick = { filter = category },
                    label = { Text(category) }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Explorar artículos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${visibleArticles.size} disponibles",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))

        if (visibleArticles.isEmpty()) {
            Text("Aún no tienes artículos guardados.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(visibleArticles) { article ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                article.category.uppercase(),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(article.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Text(article.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${article.minutes} min de lectura", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { onFavorite(article.id) }) {
                                    Text(if (article.id in favorites) "♥ Guardado" else "♡ Guardar")
                                }
                            }
                            Button(onClick = { onOpen(article) }) { Text("Leer artículo") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderScreen(
    article: Article,
    isFavorite: Boolean,
    adVisible: Boolean,
    onFavorite: () -> Unit,
    onBack: () -> Unit,
    onHideAd: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ Volver") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onFavorite) {
                Text(if (isFavorite) "♥ Guardado" else "♡ Guardar")
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(article.category.uppercase(), color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Text(article.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("Lectura de ${article.minutes} min · Lectura+", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))

        if (adVisible) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Publicidad de prueba", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onHideAd) { Text("Ocultar publicidad") }
            }
        }

        article.paragraphs.forEach { paragraph ->
            Text(paragraph, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(18.dp))
        }
        HorizontalDivider()
        Spacer(Modifier.height(18.dp))
        Text("Fin del artículo", style = MaterialTheme.typography.titleMedium)
        Text("Puedes guardar esta lectura o volver a explorar otros temas.")
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onBack) { Text("Volver a los artículos") }
        Spacer(Modifier.height(30.dp))
    }
}
