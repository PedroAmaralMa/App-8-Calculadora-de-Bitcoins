package com.example.bitcoinsexo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import java.net.URL
import android.util.Log
import androidx.activity.enableEdgeToEdge
import com.example.bitcoinsexo.databinding.ActivityMainBinding
import java.lang.RuntimeException

import kotlinx.coroutines.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.Main
import org.json.JSONObject
import java.text.NumberFormat
import java.util.*

/*
Nome: Pedro Amaral Machado
RA: 2171392411002

Nome: Rafaela Lima Rodrigues
RA: 2171392411027

Nome: Alan Nogueira da Silva
RA: 2171392321020

Objetivo:
Utilizando o aplicativo da aula:18 – App 8 – Calculadora de Bitcoins; fazer a seguinte alteração:
I. Proponha e faça alterações nos Aplicativos (no mínimo 3 alterações).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val API_URL = "https://www.mercadobitcoin.net/api/BTC/ticker/"

    var cotacaoBitcoin: Double = 0.0



    private val tag = "PedroRafaAlan"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val banco = openOrCreateDatabase("app", MODE_PRIVATE, null)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.v(tag, "log de verbose")
        Log.d(tag, "log de debug")
        Log.i(tag, "log de info")
        Log.w(tag, "log de alerta")
        Log.e(tag, "log de erro", RuntimeException("teste de erro"))

        fun buscarCotacao(){
            banco.execSQL("CREATE table if not exists CotacaoDolar(id Integer PRIMARY KEY autoincrement, valor decimal(10,2))")
            GlobalScope.async(Dispatchers.Default){
                val cursor = banco.rawQuery("select * from CotacaoDolar", null)
                cursor.moveToLast()
                val indiceValor = cursor.getColumnIndex("valor")
                val resposta = try {
                    URL(API_URL).readText()
                } catch (e: Exception) {
                    ""
                }

                if (resposta.isEmpty() || !resposta.contains("ticker")) {
                    cotacaoBitcoin = cursor.getDouble(indiceValor)
                } else {
                    cotacaoBitcoin = JSONObject(resposta).getJSONObject("ticker").getDouble("last")
                }

                banco.execSQL("INSERT INTO CotacaoDolar(valor) values($cotacaoBitcoin)")
                val porcentagem: Double;



                if (cursor.count+1 < 2){
                    porcentagem = 0.0
                } else {
                    val cotacaoBitCoinAnterior = cursor.getDouble(indiceValor)
                    if (cotacaoBitCoinAnterior == cotacaoBitcoin){
                        porcentagem = 0.0
                    } else {
                        porcentagem = ((cotacaoBitcoin - cotacaoBitCoinAnterior) / cotacaoBitCoinAnterior) * 100.0
                    }
                }
                val f = NumberFormat.getCurrencyInstance(Locale("pt",  "br"))
                val cotacaoFormatada = f.format(cotacaoBitcoin)
                val porcentagemFormatada = if (porcentagem < 0)
                    String.format("%.2f%%", porcentagem)
                else
                    String.format("+%.2f%%", porcentagem)

                withContext(Main){
                    Log.i(tag, "Cotação: $cotacaoFormatada  |  Variação: $porcentagemFormatada")
                    val txtCotacao = binding.layoutBlocoCotacao.txtCotacao
                    txtCotacao.text = cotacaoFormatada
                    val txtPorcentagem = binding.layoutBlocoCotacao.txtPorcentagem
                    txtPorcentagem.text = porcentagemFormatada
                }
            }


        }

        fun calcular(){
            val txtQtdBitcoins = binding.layoutBlocoSaida.txtQtdBitcoins
            val txtValor = binding.layoutBlocoEntrada.txtValor
            if (txtValor.text.isEmpty()){
                txtValor.error = "Preencha com um valor"
                return
            }

            // Valor digitado pelo usuário
            val valorDigitado = txtValor.text.toString()
                .replace(",", ".").toDouble()

            // caso não vem valor da API
            val resultado = if (cotacaoBitcoin > 0) valorDigitado / cotacaoBitcoin else 0.0

            // atualizando o textView com o resultado formatado com 8 casas decimais
            txtQtdBitcoins.text = "%.8f".format(resultado)
        }

        buscarCotacao()

        binding.layoutBlocoEntrada.btnCalcular.setOnClickListener {
            calcular()
        }







        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


}