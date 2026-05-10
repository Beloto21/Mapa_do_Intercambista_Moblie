package com.example.mapadointercambista.adapter.pacote;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.PacoteImageUtils;

import java.util.List;

public class PacoteAgenciaAdapter extends RecyclerView.Adapter<PacoteAgenciaAdapter.ViewHolder> {

    public interface OnPacoteAgenciaClickListener {
        void onAbrirDetalhe(PacoteIntercambio pacote);

        void onEditar(PacoteIntercambio pacote);

        void onAlterarStatus(PacoteIntercambio pacote);

        void onExcluir(PacoteIntercambio pacote);
    }

    private final Context context;
    private final List<PacoteIntercambio> lista;
    private final OnPacoteAgenciaClickListener listener;

    public PacoteAgenciaAdapter(Context context,
                                List<PacoteIntercambio> lista,
                                OnPacoteAgenciaClickListener listener) {
        this.context = context;
        this.lista = lista;
        this.listener = listener;
        setHasStableIds(true);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imagemPacoteAgencia;
        ImageView botaoMenuPacoteAgencia;
        TextView textoTituloPacoteAgencia;
        TextView textoDuracaoPacoteAgencia;
        TextView textoLocalPacoteAgencia;
        TextView textoPrecoPacoteAgencia;
        TextView textoStatusPacoteAgencia;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imagemPacoteAgencia = itemView.findViewById(R.id.imagemPacoteAgencia);
            botaoMenuPacoteAgencia = itemView.findViewById(R.id.botaoMenuPacoteAgencia);
            textoTituloPacoteAgencia = itemView.findViewById(R.id.textoTituloPacoteAgencia);
            textoDuracaoPacoteAgencia = itemView.findViewById(R.id.textoDuracaoPacoteAgencia);
            textoLocalPacoteAgencia = itemView.findViewById(R.id.textoLocalPacoteAgencia);
            textoPrecoPacoteAgencia = itemView.findViewById(R.id.textoPrecoPacoteAgencia);
            textoStatusPacoteAgencia = itemView.findViewById(R.id.textoStatusPacoteAgencia);
        }
    }

    @Override
    public long getItemId(int position) {
        if (lista == null || position < 0 || position >= lista.size()) {
            return RecyclerView.NO_ID;
        }

        PacoteIntercambio pacote = lista.get(position);

        if (pacote == null) {
            return RecyclerView.NO_ID;
        }

        String id = pacote.getId();
        return id != null && !id.trim().isEmpty() ? id.hashCode() : position;
    }

    @NonNull
    @Override
    public PacoteAgenciaAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pacote_agencia, parent, false);
        AnimationUtils.applyPressAnimation(view);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PacoteAgenciaAdapter.ViewHolder holder, int position) {
        if (lista == null || position < 0 || position >= lista.size()) {
            return;
        }

        PacoteIntercambio pacote = lista.get(position);

        if (pacote == null) {
            configurarCardIndisponivel(holder);
            return;
        }

        holder.textoTituloPacoteAgencia.setText(textoSeguro(pacote.getTitulo(), "Pacote"));
        holder.textoDuracaoPacoteAgencia.setText(textoSeguro(pacote.getDuracao(), "Duração não informada"));
        holder.textoLocalPacoteAgencia.setText(montarLocal(pacote));
        holder.textoPrecoPacoteAgencia.setText(textoSeguro(pacote.getPrecoFormatado(), "Preço sob consulta"));

        boolean ativo = pacote.isAtivo();

        holder.textoStatusPacoteAgencia.setText(ativo ? "Ativo" : "Inativo");
        holder.textoStatusPacoteAgencia.setAlpha(ativo ? 1f : 0.75f);
        holder.itemView.setAlpha(ativo ? 1f : 0.82f);

        PacoteImageUtils.carregarImagemPacote(context, holder.imagemPacoteAgencia, pacote);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAbrirDetalhe(pacote);
            }
        });

        holder.botaoMenuPacoteAgencia.setOnClickListener(v -> abrirMenu(holder, pacote));
    }

    private void configurarCardIndisponivel(@NonNull ViewHolder holder) {
        holder.textoTituloPacoteAgencia.setText("Pacote indisponível");
        holder.textoDuracaoPacoteAgencia.setText("Duração não informada");
        holder.textoLocalPacoteAgencia.setText("Destino internacional");
        holder.textoPrecoPacoteAgencia.setText("Preço sob consulta");
        holder.textoStatusPacoteAgencia.setText("Erro");
        holder.itemView.setAlpha(0.65f);
        holder.imagemPacoteAgencia.setImageResource(R.drawable.ic_world);
        holder.itemView.setOnClickListener(null);
        holder.botaoMenuPacoteAgencia.setOnClickListener(null);
    }

    private void abrirMenu(@NonNull ViewHolder holder, PacoteIntercambio pacote) {
        if (pacote == null) {
            return;
        }

        PopupMenu popupMenu = new PopupMenu(context, holder.botaoMenuPacoteAgencia);
        MenuInflater inflater = popupMenu.getMenuInflater();
        inflater.inflate(R.menu.menu_pacote_agencia, popupMenu.getMenu());

        popupMenu.getMenu().findItem(R.id.menuAlterarStatusPacote)
                .setTitle(pacote.isAtivo() ? "Desativar pacote" : "Ativar pacote");

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (listener == null) {
                return false;
            }

            if (id == R.id.menuEditarPacote) {
                listener.onEditar(pacote);
                return true;
            }

            if (id == R.id.menuAlterarStatusPacote) {
                listener.onAlterarStatus(pacote);
                return true;
            }

            if (id == R.id.menuExcluirPacote) {
                listener.onExcluir(pacote);
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    private String montarLocal(PacoteIntercambio pacote) {
        if (pacote == null) {
            return "Destino internacional";
        }

        String cidade = textoSeguro(pacote.getCidade(), "");
        String pais = textoSeguro(pacote.getPais(), "");

        if (!cidade.isEmpty() && !pais.isEmpty()) {
            return cidade + ", " + pais;
        }

        if (!pais.isEmpty()) {
            return pais;
        }

        if (!cidade.isEmpty()) {
            return cidade;
        }

        return "Destino internacional";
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