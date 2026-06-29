package com.example.task5memorycard

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.Animation
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    private lateinit var botonPrincipal: Button
    private lateinit var puntosTextView: TextView
    private val imageListaCompo: MutableList<ImageView> = mutableListOf()
    private val cartaComunTapa = R.drawable.portada
    private var juegoActivo: Boolean = false
    private var esperarCarta: Boolean = true
    private var contadorCratas: Int = 0
    private var contadorPuntos: Int = 0
    private var contadorIntentos: Int = 0
    private var primeraImagPuls: Int = 0
    private var imagenesOcultas = listOf(
        R.drawable.arceus, R.drawable.charizard, R.drawable.kyurem, R.drawable.lunala,
        R.drawable.newtwo, R.drawable.suicune, R.drawable.rayquaza, R.drawable.solgaleo,
        R.drawable.arceus, R.drawable.charizard, R.drawable.kyurem, R.drawable.lunala,
        R.drawable.newtwo, R.drawable.suicune, R.drawable.rayquaza, R.drawable.solgaleo
    )
    private var listaMarcadas = arrayOfNulls<Boolean>(imagenesOcultas.size)
    private val mensgInicio: String = "Iniciando juego nuevo"
    private val mensgVictotia: String = "Enhorabuena!! Victoria!!! Has ganado"

    private fun rellenarComponentes() {
        botonPrincipal = findViewById(R.id.botoninicio)
        puntosTextView = findViewById(R.id.textoContador)
        val listaFotos = listOf(
            R.id.foto1, R.id.foto2, R.id.foto3, R.id.foto4, R.id.foto5, R.id.foto6,
            R.id.foto7, R.id.foto8, R.id.foto9, R.id.foto10, R.id.foto11, R.id.foto12,
            R.id.foto13, R.id.foto14, R.id.foto15, R.id.foto16
        )
        for (foto in listaFotos) {
            imageListaCompo.add(findViewById(foto))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        rellenarComponentes()
        contadorPuntos()
        botonPrincipal.setOnClickListener {
            iniciarJuego()
        }
        for (i in imageListaCompo.indices) {
            imageListaCompo[i].setOnClickListener {
                if (juegoActivo) controlTurno(i)
            }
        }
    }

    private fun iniciarJuego() {
        mensagePantalla(mensgInicio)
        contadorCratas = 0
        contadorPuntos = 0
        contadorIntentos = 0
        contadorPuntos()
        juegoActivo = true
        esperarCarta = true
        for (i in listaMarcadas.indices) listaMarcadas[i] = true
        imagenesOcultas = imagenesOcultas.shuffled() // Barajar las imágenes ocultas
        for (i in imageListaCompo.indices) {
            girarCarta(imageListaCompo[i], imagenesOcultas[i])
        }
        // Esperar 2 segundos antes de girar las cartas
        Handler(Looper.getMainLooper()).postDelayed({
            for (i in imageListaCompo.indices) {
                girarCarta(imageListaCompo[i], cartaComunTapa)
            }
        }, 2000)
    }

    private fun controlTurno(indice: Int) {
        if (listaMarcadas[indice] ?: false) {
            if (esperarCarta && contadorCratas == 0) {
                girarCarta(imageListaCompo[indice], imagenesOcultas[indice])
                primeraImagPuls = indice
                esperarCarta = false
                contadorCratas = 1
            } else if (indice != primeraImagPuls && contadorCratas == 1) {
                contadorCratas = 2
                girarCarta(imageListaCompo[indice], imagenesOcultas[indice])
                if (imagenesOcultas[primeraImagPuls] == imagenesOcultas[indice]) {
                    listaMarcadas[indice] = false
                    listaMarcadas[primeraImagPuls] = false
                    esperarCarta = true
                    contadorPuntos += contadorCratas
                    contadorCratas = 0

                } else {
                    Handler(Looper.getMainLooper()).postDelayed({
                        girarCarta(imageListaCompo[indice], cartaComunTapa)
                        girarCarta(imageListaCompo[primeraImagPuls], cartaComunTapa)
                        esperarCarta = true
                        contadorCratas = 0
                    }, 1000)
                }
                contadorIntentos++
            }
        }
        contadorPuntos()
    }

    private fun contadorPuntos() {
        puntosTextView.text = "Puntos: $contadorPuntos Intentos: $contadorIntentos"
        if (contadorPuntos >= imagenesOcultas.size) {
            mensagePantalla(mensgVictotia)
        }
    }

    private fun mensagePantalla(textoSalida: String) {
        Toast.makeText(this@MainActivity, textoSalida, Toast.LENGTH_SHORT).show()
    }

    private fun girarCarta(imagen: ImageView, suFoto: Int) {
        // Cargar la animación en cada carta
        val scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_card)
        // Establecer un AnimationListener para cada carta
        scaleAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation) {}
            override fun onAnimationRepeat(animation: Animation?) {}
            override fun onAnimationEnd(animation: Animation) {
                // Cambiar la imagen de la carta al girar
                imagen.setImageResource(suFoto)
            }
        })
        imagen.startAnimation(scaleAnimation)// Iniciar la animación en la carta
    }
}