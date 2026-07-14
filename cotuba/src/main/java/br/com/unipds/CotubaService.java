package br.com.unipds;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class CotubaService {

  private final RenderizadorMarkdown renderizadorMarkdown;

  private final LeitorPropriedadesEbook leitorPropriedadesEbook;

  private final RepositorioMarkdowns repositorioMarkdowns;

  private final Instance<GeradorEbook> geradoresEbook;

  @Inject
  public CotubaService(
      RenderizadorMarkdown renderizadorMarkdown,
      LeitorPropriedadesEbook leitorPropriedadesEbook,
      RepositorioMarkdowns repositorioMarkdowns,
      @Any Instance<GeradorEbook> geradoresEbook) {
    this.renderizadorMarkdown = renderizadorMarkdown;
    this.leitorPropriedadesEbook = leitorPropriedadesEbook;
    this.repositorioMarkdowns = repositorioMarkdowns;
    this.geradoresEbook = geradoresEbook;
  }

  public void executar(ParametrosCotubaDTO parametrosCotubaDTO) {

    List<Capitulo> capitulos = repositorioMarkdowns.buscar(parametrosCotubaDTO.getDiretorioMD());

    renderizadorMarkdown.renderizar(capitulos);

    Ebook ebook = new Ebook();
    leitorPropriedadesEbook.ler(parametrosCotubaDTO.getDiretorioMD(), ebook);

    ebook.setCapitulos(capitulos);
    ebook.setArquivoSaida(parametrosCotubaDTO.getArquivoSaida());
    ebook.setFormato(parametrosCotubaDTO.getFormato());

    GeradorEbook geradorEbook =
        geradoresEbook.select(FormatoEbookFilter.of(ebook.getFormato())).get();
    geradorEbook.gerar(ebook);
  }
}
