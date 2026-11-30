package com.example.myapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

/**
 * Tela única que calcula o IMC (Índice de Massa Corporal)
 * e mostra o valor, a classificação e uma imagem correspondente.
 */
public class MainActivity extends AppCompatActivity {

    // Componentes da tela
    private EditText edPeso;
    private EditText edAltura;
    private TextView tvIMC;
    private TextView tvClassificacao;
    private ImageView imgClassificacao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Evita que o conteúdo fique embaixo das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Liga as variáveis aos componentes do layout
        edPeso = findViewById(R.id.edPeso);
        edAltura = findViewById(R.id.edAltura);
        tvIMC = findViewById(R.id.tvIMC);
        tvClassificacao = findViewById(R.id.tvClassificacao);
        imgClassificacao = findViewById(R.id.imgClassificacao);
        Button btnCalcular = findViewById(R.id.btnCalcular);

        btnCalcular.setOnClickListener(view -> calcularIMC());
    }

    /**
     * Lê os campos, valida os valores, calcula o IMC e atualiza a tela.
     */
    private void calcularIMC() {
        Double peso = lerNumero(edPeso);
        Double altura = lerNumero(edAltura);

        // Se algum campo for inválido, lerNumero já mostrou o erro
        if (peso == null || altura == null) {
            return;
        }

        // Evita que o usuário digite a altura em centímetros (ex: 175)
        if (altura > 3) {
            edAltura.setError("Informe a altura em metros (ex: 1.75)");
            edAltura.requestFocus();
            return;
        }

        // Fórmula: IMC = peso / altura²
        double imc = peso / (altura * altura);

        exibirResultado(imc);
    }

    /**
     * Lê o número de um EditText.
     * Aceita vírgula ou ponto como separador decimal.
     * Retorna null (e mostra um erro no campo) se o valor for vazio ou inválido.
     */
    private Double lerNumero(EditText campo) {
        String texto = campo.getText().toString().trim().replace(",", ".");

        if (texto.isEmpty()) {
            campo.setError("Preencha este campo");
            campo.requestFocus();
            return null;
        }

        try {
            double valor = Double.parseDouble(texto);
            if (valor <= 0) {
                campo.setError("Informe um valor maior que zero");
                campo.requestFocus();
                return null;
            }
            return valor;
        } catch (NumberFormatException e) {
            campo.setError("Valor inválido");
            campo.requestFocus();
            return null;
        }
    }

    /**
     * Mostra o IMC, a classificação e a imagem correspondente.
     * Os limites usam "<" para não deixar buracos entre as faixas
     * (por exemplo, entre 24,9 e 25).
     */
    private void exibirResultado(double imc) {
        String classificacao;
        int imagem;

        if (imc < 18.5) {
            classificacao = "Abaixo do peso";
            imagem = R.drawable.abaixopeso;
        } else if (imc < 25) {
            classificacao = "Peso normal";
            imagem = R.drawable.normal;
        } else if (imc < 30) {
            classificacao = "Sobrepeso";
            imagem = R.drawable.sobrepeso;
        } else if (imc < 35) {
            classificacao = "Obesidade grau 1";
            imagem = R.drawable.obesidade1;
        } else if (imc < 40) {
            classificacao = "Obesidade grau 2";
            imagem = R.drawable.obesidade2;
        } else {
            classificacao = "Obesidade grau 3";
            imagem = R.drawable.obesidade3;
        }

        tvIMC.setText(String.format(Locale.getDefault(), "IMC: %.2f", imc));
        tvClassificacao.setText(classificacao);
        imgClassificacao.setImageResource(imagem);
    }
}
