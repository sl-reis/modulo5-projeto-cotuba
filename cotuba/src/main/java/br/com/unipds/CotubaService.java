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

    List<Markdown> markdowns = repositorioMarkdowns.buscar(parametrosCotubaDTO.diretorioMD());

    List<Capitulo> capitulos = renderizadorMarkdown.renderizar(markdowns);

    PropriedadesEbook propriedadesEbook =
        leitorPropriedadesEbook.ler(parametrosCotubaDTO.diretorioMD());

    Ebook ebook =
        EbookBuilder.builder()
            .titulo(propriedadesEbook.titulo())
            .autor(propriedadesEbook.autor())
            .capitulos(capitulos)
            .arquivoSaida(parametrosCotubaDTO.arquivoSaida())
            .formato(parametrosCotubaDTO.formato())
            .build();

    FormatoEbook formato = ebook.formato();
    GeradorEbook geradorEbook = geradoresEbook.select(FormatoEbookFilter.of(formato)).get();
    geradorEbook.gerar(ebook);
  }
}
