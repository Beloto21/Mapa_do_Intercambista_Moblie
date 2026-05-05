package com.example.mapadointercambista.adapter.pacote;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.pacotes.DetalhePacoteActivity;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.ImageUtils;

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
        holder.textoAgenciaPacote.setText(textoSeguro(pacote.getAgenciaNome(), "Agência parceira"));
        holder.textoDuracaoPacote.setText(textoSeguro(pacote.getDuracao(), "Duração não informada"));
        holder.textoPrecoPacote.setText(textoSeguro(pacote.getPrecoFormatado(), "Preço sob consulta"));

        holder.ratingPacote.setRating(pacote.getNota());
        holder.textoReviewsPacote.setText(String.format(
                Locale.getDefault(),
                "%.1f (%d avaliações)",
                pacote.getNota(),
                pacote.getAvaliacoes()
        ));

        int drawableId = ImageUtils.getDrawableId(context, pacote.getImagemNome());
        holder.imagemPacote.setImageResource(drawableId != 0 ? drawableId : R.drawable.ic_world);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetalhePacoteActivity.class);
            intent.putExtra("pacote", pacote);
            context.startActivity(intent);
        });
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