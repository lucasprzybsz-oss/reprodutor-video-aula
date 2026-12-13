package com.example.reprodutoraula;

import static com.example.reprodutoraula.audio.AudioContract.*;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.reprodutoraula.audio.AudioService;
import com.example.reprodutoraula.model.Aula;
import com.example.reprodutoraula.util.TimeFormatter;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Componentes visuais

    private LinearLayout layoutSelecao, layoutReproducao;
    private RadioGroup radioGroupAulas;
    private Button btnPlay, btnStop;

    private TextView txtTituloAula, txtTempo;
    private ProgressBar progressBar;

    // Aulas disponíveis

    private Aula aula1;
    private Aula aula2;

    // Recebimento dos Broadcasts

    private final BroadcastReceiver progressReceiver =
            new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {

                    if (!ACTION_PROGRESSO.equals(intent.getAction())) {
                        return;
                    }

                    String titulo = intent.getStringExtra(EXTRA_TITULO);
                    int posicao = intent.getIntExtra(EXTRA_POSICAO, 0);
                    int duracao = intent.getIntExtra(EXTRA_DURACAO, 0);
                    boolean reproduzindo = intent.getBooleanExtra(
                            EXTRA_REPRODUZINDO, false
                    );

                    atualizarInterface(
                            titulo,
                            posicao,
                            duracao,
                            reproduzindo
                    );
                }
            };

    // Inicialização da Activity

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        inicializarComponentes();

        inicializarAulas();

        configurarEventos();
    }

    private void inicializarComponentes() {

        layoutSelecao = findViewById(R.id.layoutSelecao);
        layoutReproducao = findViewById(R.id.layoutReproducao);

        radioGroupAulas = findViewById(R.id.radioGroupAulas);

        btnPlay = findViewById(R.id.btnPlay);
        btnStop = findViewById(R.id.btnStop);

        txtTituloAula = findViewById(R.id.txtTituloAula);
        txtTempo = findViewById(R.id.txtTempo);

        progressBar = findViewById(R.id.progressBar);
    }

    private void inicializarAulas() {

        aula1 = new Aula("Aula Service", R.raw.aula_service);

        aula2 = new Aula("Aula Broadcast", R.raw.aula_broadcast);
    }

    private void configurarEventos() {

        btnPlay.setOnClickListener(
                v -> iniciarReproducao()
        );

        btnStop.setOnClickListener(
                v -> pararReproducao()
        );
    }

    // Seleção da aula

    private Aula getAulaSelecionada() {

        int id = radioGroupAulas.getCheckedRadioButtonId();

        if (id == R.id.radioAula1) {
            return aula1;
        }

        if (id == R.id.radioAula2) {
            return aula2;
        }

        return null;
    }

    // Envio de comandos ao AudioService

    private void iniciarReproducao() {

        Aula aula = getAulaSelecionada();

        if (aula == null) {

            Toast.makeText(
                    this,
                    "Selecione uma aula",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(this, AudioService.class);

        intent.setAction(ACTION_PLAY);

        intent.putExtra(EXTRA_AUDIO_ID, aula.getAudioId());

        intent.putExtra(EXTRA_TITULO, aula.getTitulo());

        ContextCompat.startForegroundService(this, intent);
    }

    private void pararReproducao() {

        Intent intent = new Intent(this, AudioService.class);

        intent.setAction(ACTION_STOP);

        startService(intent);
    }

    private void solicitarEstado() {

        Intent intent = new Intent(this, AudioService.class);

        intent.setAction(ACTION_GET_ESTADO);

        startService(intent);
    }

    // Atualização da interface

    private void atualizarInterface(
            String titulo,
            int posicao,
            int duracao,
            boolean reproduzindo
    ) {

        if (reproduzindo) {

            layoutSelecao.setVisibility(View.GONE);
            layoutReproducao.setVisibility(View.VISIBLE);

            txtTituloAula.setText(titulo);

            progressBar.setMax(duracao);
            progressBar.setProgress(posicao);

            txtTempo.setText(
                    TimeFormatter.formatar(posicao)
                            + " / "
                            + TimeFormatter.formatar(duracao)
            );

        } else {
            layoutSelecao.setVisibility(View.VISIBLE);
            layoutReproducao.setVisibility(View.GONE);
            progressBar.setProgress(0);
        }
    }

    // Ciclo de vida da Activity

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ACTION_PROGRESSO);
        ContextCompat.registerReceiver(
                this,
                progressReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
        solicitarEstado();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(progressReceiver);
        super.onStop();
    }
}