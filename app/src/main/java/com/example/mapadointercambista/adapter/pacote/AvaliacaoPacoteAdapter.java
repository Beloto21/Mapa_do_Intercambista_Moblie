package com.example.mapadointercambista.adapter.pacote;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.pacote.AvaliacaoPacote;
import com.example.mapadointercambista.util.AvatarImageUtils;
import com.example.mapadointercambista.util.AvatarUtils;
import com.example.mapadointercambista.util.PerfilPublicoNavigator;
import com.example.mapadointercambista.util.TimeUtils;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class AvaliacaoPacoteAdapter extends RecyclerView.Adapter<AvaliacaoPacoteAdapter.ViewHolder> {

    private final Context context;
    private final List<AvaliacaoPacote> lista;

    public AvaliacaoPacoteAdapter(Context context, List<AvaliacaoPacote> lista) {
        this.context = context;
        this.lista = lista;
        setHasStableIds(true);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView imagemAutor;
        TextView textoAutor;
        TextView textoTempo;
        TextView textoMensagem;
        RatingBar ratingAvaliacao;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imagemAutor = itemView.findViewById(R.id.imagemAutorAvaliacaoPacote);
            textoAutor = itemView.findViewById(R.id.textoAutorAvaliacaoPacote);
            textoTempo = itemView.findViewById(R.id.textoTempoAvaliacaoPacote);
            textoMensagem = itemView.findViewById(R.id.textoMensagemAvaliacaoPacote);
            ratingAvaliacao = itemView.findViewById(R.id.ratingAvaliacaoPacote);
        }
    }

    @Override
    public long getItemId(int position) {
        AvaliacaoPacote avaliacao = lista.get(position);

        String chave = avaliacao.getAutorEmail() + "_" + avaliacao.getCriadoEm();
        return chave.hashCode();
    }

    @NonNull
    @Override
    public AvaliacaoPacoteAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_avaliacao_pacote, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AvaliacaoPacoteAdapter.ViewHolder holder, int position) {
        AvaliacaoPacote avaliacao = lista.get(position);

        String autor = avaliacao.getAutorNome() != null && !avaliacao.getAutorNome().trim().isEmpty()
                ? avaliacao.getAutorNome()
                : "Intercambista";

        holder.textoAutor.setText(autor);
        holder.textoMensagem.setText(avaliacao.getMensagem());
        holder.ratingAvaliacao.setRating(avaliacao.getNotaEstrelas());
        holder.textoTempo.setText(TimeUtils.formatarTempoRelativo(avaliacao.getCriadoEm()));

        AvatarImageUtils.carregarAvatarOuInicial(
                context,
                holder.imagemAutor,
                avaliacao.getAutorFotoUri(),
                autor,
                80
        );

        View.OnClickListener abrirPerfil = v -> PerfilPublicoNavigator.abrirPerfilIntercambista(
                context,
                avaliacao.getAutorEmail(),
                avaliacao.getAutorNome(),
                avaliacao.getAutorFotoUri()
        );

        holder.imagemAutor.setOnClickListener(abrirPerfil);
        holder.textoAutor.setOnClickListener(abrirPerfil);
        holder.imagemAutor.setClickable(true);
        holder.textoAutor.setClickable(true);
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }
}