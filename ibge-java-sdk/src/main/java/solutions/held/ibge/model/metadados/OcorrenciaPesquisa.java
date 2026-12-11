package solutions.held.ibge.model.metadados;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.LocalDate;
import java.util.List;

/**
 * Ocorrência de uma pesquisa num período: o detalhamento metodológico completo da operação estatística,
 * como publicado na base de metadados do IBGE.
 *
 * <p>É a parte mais rica dos metadados: histórico, objetivo, metodologia, população-alvo, variáveis,
 * níveis de divulgação, instituições responsáveis, períodos de referência, técnicas e instrumentos de
 * coleta, além de informações de qualidade, acesso e disseminação. Quase todo campo de texto vem em par
 * bilíngue (português e o sufixo {@code Ingles}, frequentemente nulo), e muitos campos são nulos ou
 * vazios conforme o preenchimento de cada pesquisa. As datas usam {@link LocalDate} ({@code null} quando
 * ausentes).</p>
 *
 * @param sigla a sigla da ocorrência
 * @param dataInicioColeta a data de início da coleta; {@code null} quando ausente
 * @param dataFimColeta a data de fim da coleta; {@code null} quando ausente
 * @param dataPrevisaoDivulgacao a data prevista de divulgação; {@code null} quando ausente
 * @param historico o histórico da pesquisa
 * @param historicoIngles o histórico, em inglês; frequentemente nulo
 * @param objetivo o objetivo da pesquisa
 * @param objetivoIngles o objetivo, em inglês; frequentemente nulo
 * @param populacaoAlvo a população-alvo
 * @param populacaoAlvoIngles a população-alvo, em inglês; frequentemente nula
 * @param metodologia a metodologia
 * @param metodologiaIngles a metodologia, em inglês; frequentemente nula
 * @param notasOcorrencia notas da ocorrência
 * @param notasOcorrenciaIngles notas da ocorrência, em inglês; frequentemente nulas
 * @param indDivulgacao indicador de divulgação
 * @param principaisVariaveis as principais variáveis
 * @param principaisVariaveisIngles as principais variáveis, em inglês; frequentemente nulas
 * @param niveisDivulgacao os níveis de divulgação
 * @param niveisDivulgacaoIngles os níveis de divulgação, em inglês; frequentemente nulos
 * @param nivelGeograficoAbrangencia o nível geográfico de abrangência
 * @param nivelGeograficoAbrangenciaIngles o nível geográfico de abrangência, em inglês
 * @param nivelGeograficoDesagregacao o nível geográfico de desagregação
 * @param nivelGeograficoDesagregacaoIngles o nível geográfico de desagregação, em inglês
 * @param instituicoesResponsaveis as instituições responsáveis; nunca nula
 * @param periodosReferencia os períodos de referência; nunca nula
 * @param tiposDados os tipos de dados; nunca nula
 * @param unidadesInformante as unidades informantes; nunca nula
 * @param unidadesInvestigacao as unidades de investigação; nunca nula
 * @param unidadesAnalise as unidades de análise; nunca nula
 * @param tecnicasColeta as técnicas de coleta; nunca nula
 * @param formasDisseminacao as formas de disseminação; nunca nula
 * @param nivelDesagregacao o nível de desagregação
 * @param nivelDesagregacaoIngles o nível de desagregação, em inglês
 * @param instrumentosColeta os instrumentos de coleta (com link, quando há); nunca nula
 * @param palavrasChave as palavras-chave
 * @param palavrasChaveIngles as palavras-chave, em inglês; frequentemente nulas
 * @param definicaoFatoresExpansao a definição dos fatores de expansão
 * @param definicaoFatoresExpansaoIngles a definição dos fatores de expansão, em inglês
 * @param notasColetaDados notas da coleta de dados
 * @param notasColetaDadosIngles notas da coleta de dados, em inglês
 * @param supervisao a supervisão
 * @param supervisaoIngles a supervisão, em inglês
 * @param criticaImputacao a crítica e imputação
 * @param criticaImputacaoIngles a crítica e imputação, em inglês
 * @param outrasInfoProcessamento outras informações de processamento
 * @param outrasInfoProcessamentoIngles outras informações de processamento, em inglês
 * @param calculoErroAmostral o cálculo do erro amostral
 * @param calculoErroAmostralIngles o cálculo do erro amostral, em inglês
 * @param outrasInfoQualidade outras informações de qualidade
 * @param outrasInfoQualidadeIngles outras informações de qualidade, em inglês
 * @param autoridadeAcesso a autoridade de acesso
 * @param autoridadeAcessoIngles a autoridade de acesso, em inglês
 * @param confidencialidade a confidencialidade
 * @param confidencialidadeIngles a confidencialidade, em inglês
 * @param condicoesAcesso as condições de acesso
 * @param condicoesAcessoIngles as condições de acesso, em inglês
 * @param referenciaCitacaoFonte a referência de citação da fonte
 * @param referenciaCitacaoFonteIngles a referência de citação da fonte, em inglês
 * @param baseLegal a base legal
 * @param baseLegalIngles a base legal, em inglês
 * @param direitosAutorais os direitos autorais
 * @param direitosAutoraisIngles os direitos autorais, em inglês
 * @param contato o contato
 * @param contatoIngles o contato, em inglês
 * @param procedimentoAmostragem o procedimento de amostragem
 * @param procedimentoAmostragemIngles o procedimento de amostragem, em inglês
 * @param ocorrenciasVariavel as ocorrências de variável; nunca nula (estrutura não observada nas amostras
 *     da v2, sempre vazia — modelada como {@link ItemMetadado} por melhor esforço)
 * @param qualidade a informação de qualidade
 * @param observacoesSidra as observações do SIDRA
 * @param observacoesSidraIngles as observações do SIDRA, em inglês
 * @param recomendacoesInternacionaisReferenciasMetodologicas as recomendações internacionais e referências
 *     metodológicas
 * @param recomendacoesInternacionaisReferenciasMetodologicasIngles as recomendações internacionais e
 *     referências metodológicas, em inglês
 * @param ano o ano do período
 * @param mes o mês do período (1 a 12 nas conjunturais; {@code 0} nas anuais)
 * @param ordemPeriodo a ordem de publicação no período ({@code 0} é a mais recente)
 * @param nomeOcorrencia o nome da ocorrência
 * @param nomeOcorrenciaIngles o nome da ocorrência, em inglês; frequentemente nulo
 * @author Guilherme A. Held
 * @since 11/12/2026
 */
public record OcorrenciaPesquisa(
        String sigla,

        @JsonProperty("data_inicio_coleta") @JsonDeserialize(using = DataBrDeserializer.class)
        LocalDate dataInicioColeta,

        @JsonProperty("data_fim_coleta") @JsonDeserialize(using = DataBrDeserializer.class)
        LocalDate dataFimColeta,

        @JsonProperty("data_previsao_divulgacao") @JsonDeserialize(using = DataBrDeserializer.class)
        LocalDate dataPrevisaoDivulgacao,

        String historico,
        @JsonProperty("historico_ingles") String historicoIngles,
        String objetivo,
        @JsonProperty("objetivo_ingles") String objetivoIngles,
        @JsonProperty("populacao_alvo") String populacaoAlvo,
        @JsonProperty("populacao_alvo_ingles") String populacaoAlvoIngles,
        String metodologia,
        @JsonProperty("metodologia_ingles") String metodologiaIngles,
        @JsonProperty("notas_ocorrencia") String notasOcorrencia,
        @JsonProperty("notas_ocorrencia_ingles") String notasOcorrenciaIngles,
        @JsonProperty("ind_divulgacao") String indDivulgacao,
        @JsonProperty("principais_variaveis") String principaisVariaveis,
        @JsonProperty("principais_variaveis_ingles") String principaisVariaveisIngles,
        @JsonProperty("niveis_divulgacao") String niveisDivulgacao,
        @JsonProperty("niveis_divulgacao_ingles") String niveisDivulgacaoIngles,
        @JsonProperty("nivel_geografico_abrangencia") String nivelGeograficoAbrangencia,
        @JsonProperty("nivel_geografico_abrangencia_ingles") String nivelGeograficoAbrangenciaIngles,
        @JsonProperty("nivel_geografico_desagregacao") String nivelGeograficoDesagregacao,

        @JsonProperty("nivel_geografico_desagregacao_ingles")
        String nivelGeograficoDesagregacaoIngles,

        @JsonProperty("instituicoes_responsaveis") List<ItemMetadado> instituicoesResponsaveis,
        @JsonProperty("periodos_referencia") List<ItemMetadado> periodosReferencia,
        @JsonProperty("tipos_dados") List<ItemMetadado> tiposDados,
        @JsonProperty("unidades_informante") List<ItemMetadado> unidadesInformante,
        @JsonProperty("unidades_investigacao") List<ItemMetadado> unidadesInvestigacao,
        @JsonProperty("unidades_analise") List<ItemMetadado> unidadesAnalise,
        @JsonProperty("tecnicas_coleta") List<ItemMetadado> tecnicasColeta,
        @JsonProperty("formas_disseminacao") List<ItemMetadado> formasDisseminacao,
        @JsonProperty("nivel_desagregacao") String nivelDesagregacao,
        @JsonProperty("nivel_desagregacao_ingles") String nivelDesagregacaoIngles,
        @JsonProperty("instrumentos_coleta") List<InstrumentoColeta> instrumentosColeta,
        @JsonProperty("palavras_chave") String palavrasChave,
        @JsonProperty("palavras_chave_ingles") String palavrasChaveIngles,
        @JsonProperty("definicao_fatores_expansao") String definicaoFatoresExpansao,
        @JsonProperty("definicao_fatores_expansao_ingles") String definicaoFatoresExpansaoIngles,
        @JsonProperty("notas_coleta_dados") String notasColetaDados,
        @JsonProperty("notas_coleta_dados_ingles") String notasColetaDadosIngles,
        String supervisao,
        @JsonProperty("supervisao_ingles") String supervisaoIngles,
        @JsonProperty("critica_imputacao") String criticaImputacao,
        @JsonProperty("critica_imputacao_ingles") String criticaImputacaoIngles,
        @JsonProperty("outras_info_processamento") String outrasInfoProcessamento,
        @JsonProperty("outras_info_processamento_ingles") String outrasInfoProcessamentoIngles,
        @JsonProperty("calculo_erro_amostral") String calculoErroAmostral,
        @JsonProperty("calculo_erro_amostral_ingles") String calculoErroAmostralIngles,
        @JsonProperty("outras_info_qualidade") String outrasInfoQualidade,
        @JsonProperty("outras_info_qualidade_ingles") String outrasInfoQualidadeIngles,
        @JsonProperty("autoridade_acesso") String autoridadeAcesso,
        @JsonProperty("autoridade_acesso_ingles") String autoridadeAcessoIngles,
        String confidencialidade,
        @JsonProperty("confidencialidade_ingles") String confidencialidadeIngles,
        @JsonProperty("condicoes_acesso") String condicoesAcesso,
        @JsonProperty("condicoes_acesso_ingles") String condicoesAcessoIngles,
        @JsonProperty("referencia_citacao_fonte") String referenciaCitacaoFonte,
        @JsonProperty("referencia_citacao_fonte_ingles") String referenciaCitacaoFonteIngles,
        @JsonProperty("base_legal") String baseLegal,
        @JsonProperty("base_legal_ingles") String baseLegalIngles,
        @JsonProperty("direitos_autorais") String direitosAutorais,
        @JsonProperty("direitos_autorais_ingles") String direitosAutoraisIngles,
        String contato,
        @JsonProperty("contato_ingles") String contatoIngles,
        @JsonProperty("procedimento_amostragem") String procedimentoAmostragem,
        @JsonProperty("procedimento_amostragem_ingles") String procedimentoAmostragemIngles,
        @JsonProperty("ocorrencias_variavel") List<ItemMetadado> ocorrenciasVariavel,
        String qualidade,
        @JsonProperty("observacoes_sidra") String observacoesSidra,
        @JsonProperty("observacoes_sidra_ingles") String observacoesSidraIngles,

        @JsonProperty("recomendacoes_internacionais_referencias_metodologicas")
        String recomendacoesInternacionaisReferenciasMetodologicas,

        @JsonProperty("recomendacoes_internacionais_referencias_metodologicas_ingles")
        String recomendacoesInternacionaisReferenciasMetodologicasIngles,

        int ano,
        int mes,
        @JsonProperty("ordem_periodo") int ordemPeriodo,
        @JsonProperty("nome_ocorrencia") String nomeOcorrencia,
        @JsonProperty("nome_ocorrencia_ingles") String nomeOcorrenciaIngles) {

    /**
     * Protege as listas: cópias imutáveis, tratando {@code null} como listas vazias.
     */
    public OcorrenciaPesquisa {
        instituicoesResponsaveis = imutavel(instituicoesResponsaveis);
        periodosReferencia = imutavel(periodosReferencia);
        tiposDados = imutavel(tiposDados);
        unidadesInformante = imutavel(unidadesInformante);
        unidadesInvestigacao = imutavel(unidadesInvestigacao);
        unidadesAnalise = imutavel(unidadesAnalise);
        tecnicasColeta = imutavel(tecnicasColeta);
        formasDisseminacao = imutavel(formasDisseminacao);
        instrumentosColeta = instrumentosColeta == null ? List.of() : List.copyOf(instrumentosColeta);
        ocorrenciasVariavel = imutavel(ocorrenciasVariavel);
    }

    private static List<ItemMetadado> imutavel(List<ItemMetadado> lista) {
        return lista == null ? List.of() : List.copyOf(lista);
    }
}
