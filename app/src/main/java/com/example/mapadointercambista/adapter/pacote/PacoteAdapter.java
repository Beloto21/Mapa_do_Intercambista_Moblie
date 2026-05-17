package com.example.mapadointercambista.adapter.pacote;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.AgenciaPublicaActivity;
import com.example.mapadointercambista.activity.pacotes.DetalhePacoteActivity;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.PacoteImageUtils;
import com.example.mapadointercambista.util.TransitionHelper;

import java.util.List;
import java.util.Locale;

public class PacoteAdapter extends RecyclerView.Adapter<PacoteAdapter.ViewHolder> {

    private final Context context;
    private final List<PacoteIntercambio> lista;

    public PacoteAdapter(Context context, List<PacoteIntercambio> lista) {
        this.context = context;
        this.lista = lista;
        setHasStableIds(true);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imagemPacote;
        TextView textoTituloPacote;
        TextView textoSubinfoPacote;
        TextView textoAgenciaPacote;
        TextView textoDuracaoPacote;
        TextView textoPrecoPacote;
        TextView textoReviewsPacote;
        RatingBar ratingPacote;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imagemPacote = itemView.findViewById(R.id.imagemPacote);
            textoTituloPacote = itemView.findViewById(R.id.textoTituloPacote);
            textoSubinfoPacote = itemView.findViewById(R.id.textoSubinfoPacote);
            textoAgenciaPacote = itemView.findViewById(R.id.textoAgenciaPacote);
            textoDuracaoPacote = itemView.findViewById(R.id.textoDuracaoPacote);
            textoPrecoPacote = itemView.findViewById(R.id.textoPrecoPacote);
            textoReviewsPacote = itemView.findViewById(R.id.textoReviewsPacote);
            ratingPacote = itemView.findViewById(R.id.ratingPacote);
        }
    }

    @Override
    public long getItemId(int position) {
        if (lista == null || position < 0 || position >= lista.size()) {
            return position;
        }

        String id = lista.get(position).getId();
        return id != null ? id.hashCode() : position;
    }

    @NonNull
    @Override
    public PacoteAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pacote, parent, false);

        AnimationUtils.applyPressAnimation(view);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PacoteAdapter.ViewHolder holder, int position) {
        PacoteIntercambio pacote = lista.get(position);

        holder.textoTituloPacote.setText(textoSeguro(pacote.getTitulo(), "Pacote de intercâmbio"));
        holder.textoSubinfoPacote.setText(montarSubinfo(pacote));
        holder.textoAgenciaPacote.setText("Por: " + textoSeguro(pacote.getAgenciaNome(), "Agência parceira"));
        holder.textoDuracaoPacote.setText(textoSeguro(pacote.getDuracao(), "Duração não informada"));
        holder.textoPrecoPacote.setText(textoSeguro(pacote.getPrecoFormatado(), "Preço sob consulta"));

        holder.ratingPacote.setRating(Math.max(pacote.getNota(), 0f));
        holder.textoReviewsPacote.setText(String.format(
                Locale.getDefault(),
                "%.1f (%d avaliações)",
                Math.max(pacote.getNota(), 0f),
                Math.max(pacote.getAvaliacoes(), 0)
        ));

        PacoteImageUtils.carregarImagemPacote(context, holder.imagemPacote, pacote);

        configurarCliqueDoCard(holder, pacote);
        configurarCliqueDaAgencia(holder, pacote);
    }

    private void configurarCliqueDoCard(@NonNull ViewHolder holder, PacoteIntercambio pacote) {
        holder.itemView.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirDetalhePacote(pacote);
        });
    }

    private void configurarCliqueDaAgencia(@NonNull ViewHolder holder, PacoteIntercambio pacote) {
        String usernameAgencia = textoSeguro(pacote.getAgenciaUsername(), "");

        boolean temAgenciaValida = !usernameAgencia.isEmpty();

        holder.textoAgenciaPacote.setClickable(temAgenciaValida);
        holder.textoAgenciaPacote.setFocusable(temAgenciaValida);
        holder.textoAgenciaPacote.setAlpha(temAgenciaValida ? 1f : 0.75f);
        holder.textoAgenciaPacote.setTypeface(Typeface.DEFAULT, temAgenciaValida ? Typeface.BOLD : Typeface.NORMAL);

        holder.textoAgenciaPacote.setTextColor(ContextCompat.getColor(
                context,
                temAgenciaValida ? R.color.brand_blue : R.color.text_secondary
        ));

        if (!temAgenciaValida) {
            holder.textoAgenciaPacote.setOnClickListener(null);
            return;
        }

        holder.textoAgenciaPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirPerfilPublicoAgencia(pacote);
        });
    }

    private void abrirDetalhePacote(PacoteIntercambio pacote) {
        if (pacote == null) {
            Toast.makeText(context, "Pacote não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(context, DetalhePacoteActivity.class);
        intent.putExtra("pacote", pacote);

        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }

        context.startActivity(intent);

        if (context instanceof Activity) {
            TransitionHelper.slideForward((Activity) context);
        }
    }

    private void abrirPerfilPublicoAgencia(PacoteIntercambio pacote) {
        if (pacote == null) {
            Toast.makeText(context, "Agência não encontrada.", Toast.LENGTH_SHORT).show();
            return;
        }

        String usernameAgencia = textoSeguro(pacote.getAgenciaUsername(), "");

        if (usernameAgencia.isEmpty()) {
            Toast.makeText(context, "Perfil da agência indisponível no momento.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(context, AgenciaPublicaActivity.class);
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_USERNAME, usernameAgencia);
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_NOME, pacote.getAgenciaNome());
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_EMAIL, pacote.getAgenciaEmail());
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_FOTO, pacote.getAgenciaFotoUri());

        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }

        context.startActivity(intent);

        if (context instanceof Activity) {
            TransitionHelper.slideForward((Activity) context);
        }
    }

    private String montarSubinfo(PacoteIntercambio pacote) {
        String cidade = textoSeguro(pacote.getCidade(), "");
        String pais = textoSeguro(pacote.getPais(), "");
        String idioma = textoSeguro(pacote.getIdioma(), "");

        String local = "";

        if (!cidade.isEmpty() && !pais.isEmpty()) {
            local = cidade + ", " + pais;
        } else if (!pais.isEmpty()) {
            local = pais;
        } else if (!cidade.isEmpty()) {
            local = cidade;
        }

        if (!local.isEmpty() && !idioma.isEmpty()) {
            return local + " • " + idioma;
        }

        if (!local.isEmpty()) {
            return local;
        }

        if (!idioma.isEmpty()) {
            return idioma;
        }

        return "Intercâmbio internacional";
    }

    private String textoSeguro(String valor, String fallback) {
        if (valor == null || valor.trim().isEmpty()) {
            return fallback;
        }

        return valor.trim();
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }
}