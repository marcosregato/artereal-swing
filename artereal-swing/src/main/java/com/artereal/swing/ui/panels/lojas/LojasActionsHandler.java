package com.artereal.swing.ui.panels.lojas;

import com.artereal.swing.application.loja.LojaServiceFacade;
import com.artereal.swing.application.loja.LojaResponse;
import com.artereal.swing.domain.loja.Loja;
import com.artereal.swing.domain.loja.valueobjects.Cnpj;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.List;

/**
 * Handler para ações CRUD e eventos da tela de Lojas - Migrado para Arquitetura Hexagonal
 * Responsável por centralizar toda a lógica de negócio e interação com o usuário
 */
public class LojasActionsHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(LojasActionsHandler.class);
    
    private LojaServiceFacade lojaServiceFacade;
    private LojasFormPanel formPanel;
    private LojasTablePanel tablePanel;
    private Loja lojaAtual;
    
    public LojasActionsHandler(LojaServiceFacade lojaServiceFacade, LojasFormPanel formPanel, LojasTablePanel tablePanel) {
        this.lojaServiceFacade = lojaServiceFacade;
        this.formPanel = formPanel;
        this.tablePanel = tablePanel;
        
        setupTableEvents();
    }
    
    /**
     * Configura eventos da tabela
     */
    private void setupTableEvents() {
        tablePanel.setSelectionListener(new LojasTablePanel.LojaSelectionListener() {
            @Override
            public void onLojaSelected(Loja loja) {
                carregarLojaParaFormulario(loja);
            }
            
            @Override
            public void onLojaDoubleClicked(Loja loja) {
                carregarLojaParaFormulario(loja);
            }
        });
    }
    
    /**
     * Salva loja no banco de dados
     */
    public void salvarLoja() {
        try {
            String nome = formPanel.getNomeField().getText().trim();
            String cnpj = formPanel.getNumeroField().getText().trim();
            String endereco = formPanel.getEnderecoField().getText().trim();
            String cidade = formPanel.getCidadeField().getText().trim();
            String estado = formPanel.getEstadoField().getText().trim();

            LojaResponse response;
            if (lojaAtual == null) {
                response = lojaServiceFacade.criar(nome, cnpj, endereco, cidade, estado);
                showSuccessMessage("Loja cadastrada com sucesso!");
                logger.info("Nova loja cadastrada: {}", nome);
            } else {
                response = lojaServiceFacade.atualizar(
                    lojaAtual.getId(), nome, cnpj, endereco, cidade, estado);
                showSuccessMessage("Loja atualizada com sucesso!");
                logger.info("Loja atualizada: {}", nome);
            }

            lojaAtual = lojaServiceFacade.buscarPorId(response.id()).orElse(null);
            
            limparFormulario();
            tablePanel.refreshData();
            
        } catch (Exception e) {
            logger.error("Erro ao salvar loja", e);
            showErrorMessage("Erro ao salvar loja: " + e.getMessage());
        }
    }
    
    /**
     * Exclui loja selecionada
     */
    public void excluirLoja() {
        Loja selectedLoja = tablePanel.getSelectedLoja();
        
        if (selectedLoja == null) {
            showWarningMessage("Selecione uma loja para excluir.");
            return;
        }
        
        try {
            String nome = selectedLoja.getNome();
            
            if (showConfirmation("Deseja realmente excluir a loja \"" + nome + "\"?")) {
                lojaServiceFacade.deletar(selectedLoja.getId());
                showSuccessMessage("Loja excluída com sucesso!");
                logger.info("Loja excluída: {}", nome);
                
                limparFormulario();
                tablePanel.refreshData();
            }
            
        } catch (Exception e) {
            logger.error("Erro ao excluir loja", e);
            showErrorMessage("Erro ao excluir loja: " + e.getMessage());
        }
    }
    
    /**
     * Carrega loja selecionada da tabela para o formulário
     */
    public void carregarLojaSelecionada() {
        Loja selectedLoja = tablePanel.getSelectedLoja();
        carregarLojaParaFormulario(selectedLoja);
    }
    
    /**
     * Pesquisa lojas por nome
     */
    public void pesquisarLojas(String searchTerm) {
        tablePanel.searchLojas(searchTerm);
    }
    
    /**
     * Limpa formulário
     */
    public void limparFormulario() {
        formPanel.clearForm();
        lojaAtual = null;
        tablePanel.clearSelection();
        logger.debug("Formulário limpo");
    }
    
    /**
     * Atualiza dados da tabela
     */
    public void refreshData() {
        tablePanel.refreshData();
    }
    
    /**
     * Carrega dados da loja para o formulário
     */
    private void carregarLojaParaFormulario(Loja loja) {
        if (loja == null) {
            limparFormulario();
            return;
        }
        
        lojaAtual = loja;
        
        formPanel.getNomeField().setText(loja.getNome() != null ? loja.getNome() : "");
        formPanel.getNumeroField().setText(loja.getCnpjFormatado());
        formPanel.getEnderecoField().setText(loja.getEndereco().rua());
        formPanel.getBairroField().setText(loja.getEndereco().bairro() != null ? loja.getEndereco().bairro() : "");
        formPanel.getCidadeField().setText(loja.getCidade() != null ? loja.getCidade() : "");
        formPanel.getEstadoField().setText(loja.getEstado() != null ? loja.getEstado() : "");
        formPanel.getCepField().setText(loja.getEndereco().cep());
        formPanel.getTelefoneField().setText("");
        formPanel.getEmailField().setText("");
        formPanel.getDataFundacaoField().setText("");
        formPanel.getPresidenteField().setText("");
        formPanel.getSecretarioField().setText("");
        formPanel.getTesoureiroField().setText("");
        formPanel.getObservacoesArea().setText("");
        
        logger.debug("Loja carregada no formulário: {}", loja.getNome());
    }
    
    /**
     * Valida formulário antes de salvar
     */
    public boolean validarFormulario() {
        String nome = formPanel.getNomeField().getText().trim();
        
        if (nome.isEmpty()) {
            showWarningMessage("O campo Nome é obrigatório.");
            formPanel.getNomeField().requestFocus();
            return false;
        }

        String cnpj = formPanel.getNumeroField().getText().trim();
        if (!Cnpj.isValid(cnpj)) {
            showWarningMessage("O campo CNPJ deve conter 14 dígitos.");
            formPanel.getNumeroField().requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Verifica se há alterações não salvas
     */
    public boolean temAlteracoesNaoSalvas() {
        if (lojaAtual == null) {
            // Verificar se formulário está preenchido (nova loja não salva)
            return !formPanel.getNomeField().getText().trim().isEmpty();
        }
        
        // Comparar dados atuais com dados do formulário
        return !formPanel.getNomeField().getText().trim().equals(lojaAtual.getNome()) ||
               !formPanel.getNumeroField().getText().trim().equals(lojaAtual.getCnpj().valor()) ||
               !formPanel.getEnderecoField().getText().trim().equals(lojaAtual.getEndereco().rua()) ||
               !formPanel.getCidadeField().getText().trim().equals(lojaAtual.getCidade()) ||
               !formPanel.getEstadoField().getText().trim().equals(lojaAtual.getEstado());
    }
    
    /**
     * Mostra mensagem de sucesso
     */
    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(formPanel, message, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Mostra mensagem de erro
     */
    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(formPanel, message, "Erro", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Mostra mensagem de aviso
     */
    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(formPanel, message, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
    
    /**
     * Mostra mensagem de confirmação
     */
    private boolean showConfirmation(String message) {
        return JOptionPane.showConfirmDialog(formPanel, message, "Confirmação", 
                                      JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    
    /**
     * Obtém estatísticas das lojas
     */
    public String obterEstatisticas() {
        try {
            List<LojaResponse> lojas = lojaServiceFacade.listarTodas();
            long ativas = lojas.stream()
                .filter(LojaResponse::isAtiva)
                .count();

            return String.format("Total: %d | Ativas: %d", lojas.size(), ativas);
            
        } catch (Exception e) {
            logger.error("Erro ao obter estatísticas", e);
            return "Erro ao carregar estatísticas";
        }
    }
    
    /**
     * Obtém loja atualmente carregada no formulário
     */
    public Loja getLojaAtual() {
        return lojaAtual;
    }
    
    /**
     * Verifica se formulário está em modo de edição
     */
    public boolean isModoEdicao() {
        return lojaAtual != null;
    }
    
    /**
     * Exporta dados da tabela para formato CSV (implementação futura)
     */
    public void exportarParaCSV() {
        // TODO: Implementar exportação CSV
        showWarningMessage("Funcionalidade de exportação ainda não implementada.");
    }
}
